package news.androidtv.launchonboot;

/**
 * Created by Nick on 10/23/2016.
 */

public class SettingsManagerConstants {
    public static final String BOOT_APP_ENABLED = "BOOT_APP_ENABLED";
    public static final String LAUNCH_LIVE_CHANNELS = "LAUNCH_LIVE_CHANNELS";
    public static final String LAUNCH_ACTIVITY = "LAUNCH_ACTIVITY";
    public static final String ON_WAKEUP = "ON_WAKEUP";
    public static final String ONBOARDING = "ONBOARDING";
    public static final String WAIT_INTERNET = "WAIT_INTERNET";
    public static final String INTERNET_TIMEOUT_S = "INTERNET_TIMEOUT_S";
    /** One of FAIL_LAUNCH, FAIL_SKIP, FAIL_RETRY. */
    public static final String INTERNET_FAIL_ACTION = "INTERNET_FAIL_ACTION";
    public static final String INTERNET_RETRY_INTERVAL_S = "INTERNET_RETRY_INTERVAL_S";
    public static final String INTERNET_RETRY_COUNT = "INTERNET_RETRY_COUNT";
    /** After all retries failed: FAIL_LAUNCH or FAIL_SKIP. */
    public static final String INTERNET_RETRY_FINAL_ACTION = "INTERNET_RETRY_FINAL_ACTION";
    public static final String START_DELAY_S = "START_DELAY_S";
    public static final String SHOW_INTERNET_TOAST = "SHOW_INTERNET_TOAST";
    public static final String FAIL_LAUNCH = "launch";
    public static final String FAIL_SKIP = "skip";
    public static final String FAIL_RETRY = "retry";
}
