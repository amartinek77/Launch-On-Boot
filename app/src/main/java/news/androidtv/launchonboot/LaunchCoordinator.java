package news.androidtv.launchonboot;

import android.app.ActivityOptions;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

/**
 * Decides when the target app is launched: immediately (old behaviour), or after waiting for a
 * validated internet connection and/or an optional start delay.
 *
 * Everything runs on the main thread. The wait is held by the process, which is kept alive by the
 * foreground service {@link DreamListenerService} (started on boot); a partial wake lock keeps the
 * CPU running during the wait. At most one wait session exists at a time, and launch requests that
 * arrive shortly after a launch (boot + quickboot + wake broadcasts) are ignored.
 */
final class LaunchCoordinator {
    private static final String TAG = "LaunchCoordinator";
    /** Requests within this window after a launch are treated as duplicates. */
    private static final long DUPLICATE_WINDOW_MS = 8000;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static Session sSession;
    private static long sLastLaunchAt = -DUPLICATE_WINDOW_MS;

    private LaunchCoordinator() {}

    static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    static int readInt(SettingsManager sm, String key, int def, int min, int max) {
        try {
            return clamp(Integer.parseInt(sm.getString(key, String.valueOf(def)).trim()), min, max);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** Entry point; may be called from any thread, work is posted to the main thread. */
    static void request(final Context context, final Intent intent, final boolean boot) {
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            requestOnMain(app, intent, boot);
        } else {
            HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    requestOnMain(app, intent, boot);
                }
            });
        }
    }

    private static void requestOnMain(Context app, Intent intent, boolean boot) {
        if (sSession != null) {
            Log.d(TAG, "A wait is already in progress, ignoring request");
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - sLastLaunchAt < DUPLICATE_WINDOW_MS) {
            Log.d(TAG, "Launched moments ago, ignoring duplicate request");
            return;
        }
        SettingsManager sm = new SettingsManager(app);
        boolean wait = sm.getBoolean(SettingsManagerConstants.WAIT_INTERNET, true);
        int delay = readInt(sm, SettingsManagerConstants.START_DELAY_S, 0, 0, 600);

        if (!wait && delay == 0) {
            launchNow(app, intent, boot, false);
            return;
        }
        if (wait && delay == 0 && isOnline(app)) {
            toast(app, sm, R.string.toast_internet_ok);
            launchNow(app, intent, boot, false);
            return;
        }
        Session s = new Session(app, sm, intent, boot, wait, delay);
        sSession = s;
        s.start();
    }

    private static void launchNow(Context app, Intent intent, boolean boot, boolean delayed) {
        sLastLaunchAt = SystemClock.elapsedRealtime();
        if (!delayed) {
            // Exactly the pre-1.4.2 behaviour.
            BootReceiver.launchTarget(app, new Intent(intent), boot);
            return;
        }
        // Long after BOOT_COMPLETED the broadcast background-start exemption is gone, so send the
        // launch through a PendingIntent that opts in to background activity starts.
        Intent i = new Intent(intent);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 34) {
                ActivityOptions o = ActivityOptions.makeBasic();
                o.setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
                o.setPendingIntentCreatorBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
                PendingIntent pi = PendingIntent.getActivity(app, 1, i, flags, o.toBundle());
                pi.send(app, 0, null, null, null, null, o.toBundle());
            } else {
                PendingIntent.getActivity(app, 1, i, flags).send();
            }
            return;
        } catch (Exception e) {
            Log.w(TAG, "PendingIntent launch failed, falling back to startActivity", e);
        }
        BootReceiver.launchTarget(app, i, false);
    }

    static void toast(Context app, SettingsManager sm, int resId) {
        if (sm.getBoolean(SettingsManagerConstants.SHOW_INTERNET_TOAST, false)) {
            try {
                Toast.makeText(app, resId, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Log.w(TAG, "Toast failed", e);
            }
        }
    }

    /** True when the default network has validated internet access. */
    static boolean isOnline(Context app) {
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return true; // cannot tell: do not block the launch
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network n = cm.getActiveNetwork();
                if (n == null) {
                    return false;
                }
                NetworkCapabilities c = cm.getNetworkCapabilities(n);
                return c != null
                        && c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            }
            android.net.NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        } catch (Exception e) {
            Log.w(TAG, "Connectivity check failed, assuming online", e);
            return true;
        }
    }

    private static final class Session {
        final Context app;
        final SettingsManager sm;
        final Intent intent;
        final boolean boot;
        final boolean wait;
        final int delayS;
        final int timeoutS;
        final String failAction;
        final int retryIntervalS;
        final int retryCount;
        final String finalAction;

        int attempt = 0;
        boolean done = false;
        ConnectivityManager cm;
        ConnectivityManager.NetworkCallback callback;
        PowerManager.WakeLock wakeLock;
        Runnable timeoutRunnable;
        Runnable nextAttemptRunnable;
        Runnable delayRunnable;

        Session(Context app, SettingsManager sm, Intent intent, boolean boot, boolean wait, int delayS) {
            this.app = app;
            this.sm = sm;
            this.intent = new Intent(intent);
            this.boot = boot;
            this.wait = wait;
            this.delayS = delayS;
            timeoutS = readInt(sm, SettingsManagerConstants.INTERNET_TIMEOUT_S, 60, 1, 3600);
            String fa = sm.getString(SettingsManagerConstants.INTERNET_FAIL_ACTION,
                    SettingsManagerConstants.FAIL_LAUNCH);
            failAction = (SettingsManagerConstants.FAIL_SKIP.equals(fa)
                    || SettingsManagerConstants.FAIL_RETRY.equals(fa))
                    ? fa : SettingsManagerConstants.FAIL_LAUNCH;
            retryIntervalS = readInt(sm, SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, 1, 3600);
            retryCount = readInt(sm, SettingsManagerConstants.INTERNET_RETRY_COUNT, 3, 0, 20);
            String ff = sm.getString(SettingsManagerConstants.INTERNET_RETRY_FINAL_ACTION,
                    SettingsManagerConstants.FAIL_LAUNCH);
            finalAction = SettingsManagerConstants.FAIL_SKIP.equals(ff)
                    ? ff : SettingsManagerConstants.FAIL_LAUNCH;
        }

        void start() {
            // Keep the CPU awake for the longest possible wait (+ margin).
            long maxMs = 0;
            if (wait) {
                int attempts = SettingsManagerConstants.FAIL_RETRY.equals(failAction) ? retryCount + 1 : 1;
                maxMs = (long) attempts * timeoutS * 1000L
                        + (long) (attempts - 1) * retryIntervalS * 1000L;
            }
            maxMs += delayS * 1000L + 15000L;
            try {
                PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "launchonboot:wait");
                    wakeLock.setReferenceCounted(false);
                    wakeLock.acquire(maxMs);
                }
            } catch (Exception e) {
                Log.w(TAG, "Wake lock unavailable", e);
            }
            // Make sure the process is kept alive while waiting (no-op if it is already running).
            try {
                Intent svc = new Intent(app, DreamListenerService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    app.startForegroundService(svc);
                } else {
                    app.startService(svc);
                }
            } catch (Exception e) {
                Log.w(TAG, "Could not start keep-alive service", e);
            }
            if (wait) {
                beginAttempt();
            } else {
                scheduleDelayedLaunch();
            }
        }

        void beginAttempt() {
            if (done) return;
            if (isOnline(app)) {
                onInternetOk();
                return;
            }
            try {
                cm = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkRequest.Builder b = new NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    b.addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                }
                callback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        recheck();
                    }

                    @Override
                    public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                        recheck();
                    }
                };
                // Handler overload (API 26+) delivers on main thread; older: callback on a binder-ish
                // thread, so always bounce to the main thread in recheck().
                cm.registerNetworkCallback(b.build(), callback);
            } catch (Exception e) {
                Log.w(TAG, "Could not register network callback; polling instead", e);
                callback = null;
            }
            timeoutRunnable = new Runnable() {
                @Override
                public void run() {
                    onAttemptTimeout();
                }
            };
            HANDLER.postDelayed(timeoutRunnable, timeoutS * 1000L);
            if (callback == null) {
                poll();
            }
        }

        void poll() {
            if (done || timeoutRunnable == null) return;
            HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (done || timeoutRunnable == null) return;
                    if (isOnline(app)) {
                        onInternetOk();
                    } else {
                        poll();
                    }
                }
            }, 2000);
        }

        void recheck() {
            HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    if (!done && timeoutRunnable != null && isOnline(app)) {
                        onInternetOk();
                    }
                }
            });
        }

        void stopAttempt() {
            if (timeoutRunnable != null) {
                HANDLER.removeCallbacks(timeoutRunnable);
                timeoutRunnable = null;
            }
            if (callback != null && cm != null) {
                try {
                    cm.unregisterNetworkCallback(callback);
                } catch (Exception ignored) {
                }
            }
            callback = null;
        }

        void onInternetOk() {
            if (done) return;
            stopAttempt();
            toast(app, sm, R.string.toast_internet_ok);
            scheduleDelayedLaunch();
        }

        void onAttemptTimeout() {
            if (done) return;
            stopAttempt();
            if (SettingsManagerConstants.FAIL_RETRY.equals(failAction)) {
                if (attempt < retryCount) {
                    attempt++;
                    nextAttemptRunnable = new Runnable() {
                        @Override
                        public void run() {
                            nextAttemptRunnable = null;
                            beginAttempt();
                        }
                    };
                    HANDLER.postDelayed(nextAttemptRunnable, retryIntervalS * 1000L);
                    return;
                }
                finishFailed(SettingsManagerConstants.FAIL_SKIP.equals(finalAction));
            } else {
                finishFailed(SettingsManagerConstants.FAIL_SKIP.equals(failAction));
            }
        }

        void finishFailed(boolean skip) {
            if (skip) {
                toast(app, sm, R.string.toast_internet_skip);
                finish();
            } else {
                toast(app, sm, R.string.toast_internet_launch_anyway);
                scheduleDelayedLaunch();
            }
        }

        void scheduleDelayedLaunch() {
            if (done) return;
            if (delayS <= 0) {
                launch();
                return;
            }
            delayRunnable = new Runnable() {
                @Override
                public void run() {
                    launch();
                }
            };
            HANDLER.postDelayed(delayRunnable, delayS * 1000L);
        }

        void launch() {
            if (done) return;
            launchNow(app, intent, boot, true);
            finish();
        }

        void finish() {
            done = true;
            stopAttempt();
            if (nextAttemptRunnable != null) HANDLER.removeCallbacks(nextAttemptRunnable);
            if (delayRunnable != null) HANDLER.removeCallbacks(delayRunnable);
            try {
                if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
            } catch (Exception ignored) {
            }
            if (sSession == this) sSession = null;
        }
    }
}
