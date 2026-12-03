package news.androidtv.launchonboot;

import android.app.ActivityOptions;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.tv.TvContract;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

/**
 * Created by Nick on 10/23/2016.
 */

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = BootReceiver.class.getSimpleName();
    private static final boolean DEBUG = true;
    private static final String ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON";
    private static final long BOOT_RETRY_DELAY_MS = 1000 * 5;

    private Context mContext;

    @Override
    public void onReceive(Context context, Intent intent) {
        mContext = context;
        if (isBootAction(intent != null ? intent.getAction() : null)) {
            startForegroundService();
        }
        processEvent(context, intent);
    }

    public static void processEvent(Context context, Intent intent) {
        if (DEBUG) {
            Log.d(TAG, "Received intent");
            Log.d(TAG, intent != null ? intent.toString() : "null");
        }

        SettingsManager settingsManager = new SettingsManager(context);
        if (!settingsManager.getBoolean(SettingsManagerConstants.BOOT_APP_ENABLED)) {
            return;
        }
        String action = intent != null ? intent.getAction() : null;
        if (Intent.ACTION_USER_PRESENT.equals(action) &&
                !settingsManager.getBoolean(SettingsManagerConstants.ON_WAKEUP)) {
            return;
        }
        if (Intent.ACTION_SCREEN_ON.equals(action) &&
                !settingsManager.getBoolean(SettingsManagerConstants.ON_WAKEUP)) {
            return;
        }
        if (Intent.ACTION_DREAMING_STOPPED.equals(action) &&
                !settingsManager.getBoolean(SettingsManagerConstants.ON_WAKEUP)) {
            return;
        }
        if (settingsManager.getBoolean(SettingsManagerConstants.LAUNCH_LIVE_CHANNELS) &&
                context.getResources().getBoolean(R.bool.TIF_SUPPORT) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Intent i = new Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI);
            launchTarget(context, i, isBootAction(action));
        } else if (!settingsManager.getString(SettingsManagerConstants.LAUNCH_ACTIVITY).isEmpty()) {
            Intent i = context.getPackageManager().getLeanbackLaunchIntentForPackage(
                        settingsManager.getString(SettingsManagerConstants.LAUNCH_ACTIVITY));
            if (i == null) {
                i = context.getPackageManager().getLaunchIntentForPackage(
                        settingsManager.getString(SettingsManagerConstants.LAUNCH_ACTIVITY));
            }

            if (i == null) {
                Toast.makeText(context, R.string.null_intent, Toast.LENGTH_SHORT).show();
                return;
            }
            launchTarget(context, i, isBootAction(action));
        }
    }

    /**
     * Launch the target immediately (BOOT_COMPLETED, a running foreground service,
     * and SYSTEM_ALERT_WINDOW are typical background-activity exemptions on API 34).
     * After boot, also schedule a short retry because TV launchers often reclaim focus.
     */
    static void launchTarget(Context context, Intent intent, boolean retryAfterBoot) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        boolean started = false;
        try {
            context.startActivity(intent);
            started = true;
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.null_intent, Toast.LENGTH_SHORT).show();
            return;
        } catch (Exception e) {
            Log.w(TAG, "Immediate startActivity was blocked; will retry via alarm if possible", e);
        }

        if (!retryAfterBoot && started) {
            return;
        }

        try {
            PendingIntent restartIntent = createLaunchPendingIntent(context, intent);
            AlarmManager mgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (mgr == null) {
                return;
            }
            long triggerAt = System.currentTimeMillis() + BOOT_RETRY_DELAY_MS;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !mgr.canScheduleExactAlarms()) {
                mgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, restartIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mgr.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, restartIntent);
            } else {
                mgr.set(AlarmManager.RTC_WAKEUP, triggerAt, restartIntent);
            }
        } catch (Exception e) {
            Log.w(TAG, "Alarm retry was not scheduled", e);
            if (!started) {
                Toast.makeText(context, R.string.null_intent, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static PendingIntent createLaunchPendingIntent(Context context, Intent intent) {
        int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 34) {
            ActivityOptions options = ActivityOptions.makeBasic();
            options.setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
            return PendingIntent.getActivity(context, 0, intent, flags, options.toBundle());
        }
        return PendingIntent.getActivity(context, 0, intent, flags);
    }

    private static boolean isBootAction(String action) {
        return Intent.ACTION_BOOT_COMPLETED.equals(action)
                || ACTION_QUICKBOOT_POWERON.equals(action);
    }

    private void startForegroundService() {
        Intent i = new Intent(mContext, DreamListenerService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mContext.startForegroundService(i);
        } else {
            mContext.startService(i);
        }
    }
}
