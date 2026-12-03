package news.androidtv.launchonboot;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;

/**
 * Settings for the "wait for internet before launching" feature. Built in code so it works with
 * a TV remote (every row is a focusable button / switch).
 */
public class InternetSettingsActivity extends Activity {
    private SettingsManager sm;
    private LinearLayout root;
    private Switch swWait;
    private Switch swToast;
    private Button btTimeout;
    private Button btFail;
    private Button btInterval;
    private Button btCount;
    private Button btFinal;
    private Button btDelay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sm = new SettingsManager(this);
        setTitle(R.string.button_internet_settings);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(getResources().getColor(R.color.darker));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(32);
        root.setPadding(pad, dp(24), pad, dp(24));
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);

        swWait = addSwitch(R.string.switch_wait_internet, SettingsManagerConstants.WAIT_INTERNET, true);
        btTimeout = addButton();
        btTimeout.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pickSeconds(R.string.internet_timeout, SettingsManagerConstants.INTERNET_TIMEOUT_S,
                        60, 1, 3600, new int[]{10, 30, 60, 120});
            }
        });
        btFail = addButton();
        btFail.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String[] values = {SettingsManagerConstants.FAIL_LAUNCH,
                        SettingsManagerConstants.FAIL_SKIP, SettingsManagerConstants.FAIL_RETRY};
                pickChoice(R.string.internet_fail_action, SettingsManagerConstants.INTERNET_FAIL_ACTION,
                        values, new int[]{R.string.fail_launch, R.string.fail_skip, R.string.fail_retry});
            }
        });
        btInterval = addButton();
        btInterval.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pickSeconds(R.string.internet_retry_interval,
                        SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, 1, 3600,
                        new int[]{10, 30, 60, 120});
            }
        });
        btCount = addButton();
        btCount.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pickSeconds(R.string.internet_retry_count, SettingsManagerConstants.INTERNET_RETRY_COUNT,
                        3, 0, 20, new int[]{1, 2, 3, 5, 10});
            }
        });
        btFinal = addButton();
        btFinal.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String[] values = {SettingsManagerConstants.FAIL_LAUNCH,
                        SettingsManagerConstants.FAIL_SKIP};
                pickChoice(R.string.internet_retry_final, SettingsManagerConstants.INTERNET_RETRY_FINAL_ACTION,
                        values, new int[]{R.string.fail_launch, R.string.fail_skip});
            }
        });
        btDelay = addButton();
        btDelay.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                pickSeconds(R.string.start_delay, SettingsManagerConstants.START_DELAY_S,
                        0, 0, 600, new int[]{0, 5, 10, 30, 60});
            }
        });
        swToast = addSwitch(R.string.switch_internet_toast, SettingsManagerConstants.SHOW_INTERNET_TOAST, false);
        refresh();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private Switch addSwitch(int label, final String key, boolean def) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextColor(Color.WHITE);
        s.setChecked(sm.getBoolean(key, def));
        s.setPadding(0, dp(8), 0, dp(8));
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                sm.setBoolean(key, checked);
                refresh();
            }
        });
        root.addView(s);
        return s;
    }

    private Button addButton() {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        b.setBackgroundResource(R.color.colorPrimaryDark);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        root.addView(b, lp);
        return b;
    }

    private int num(String key, int def, int min, int max) {
        return LaunchCoordinator.readInt(sm, key, def, min, max);
    }

    private String failLabel(String v) {
        if (SettingsManagerConstants.FAIL_SKIP.equals(v)) return getString(R.string.fail_skip);
        if (SettingsManagerConstants.FAIL_RETRY.equals(v)) return getString(R.string.fail_retry);
        return getString(R.string.fail_launch);
    }

    private void refresh() {
        boolean on = swWait.isChecked();
        String fail = sm.getString(SettingsManagerConstants.INTERNET_FAIL_ACTION,
                SettingsManagerConstants.FAIL_LAUNCH);
        boolean retry = SettingsManagerConstants.FAIL_RETRY.equals(fail);
        String fin = sm.getString(SettingsManagerConstants.INTERNET_RETRY_FINAL_ACTION,
                SettingsManagerConstants.FAIL_LAUNCH);
        btTimeout.setText(getString(R.string.internet_timeout) + ": "
                + num(SettingsManagerConstants.INTERNET_TIMEOUT_S, 60, 1, 3600) + " s");
        btFail.setText(getString(R.string.internet_fail_action) + ": " + failLabel(fail));
        btInterval.setText(getString(R.string.internet_retry_interval) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, 1, 3600) + " s");
        btCount.setText(getString(R.string.internet_retry_count) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_COUNT, 3, 0, 20));
        btFinal.setText(getString(R.string.internet_retry_final) + ": "
                + failLabel(SettingsManagerConstants.FAIL_SKIP.equals(fin) ? fin : SettingsManagerConstants.FAIL_LAUNCH));
        btDelay.setText(getString(R.string.start_delay) + ": "
                + num(SettingsManagerConstants.START_DELAY_S, 0, 0, 600) + " s");
        btTimeout.setEnabled(on);
        btFail.setEnabled(on);
        btInterval.setEnabled(on && retry);
        btCount.setEnabled(on && retry);
        btFinal.setEnabled(on && retry);
        btDelay.setEnabled(true);
    }

    private void pickChoice(int title, final String key, final String[] values, int[] labels) {
        CharSequence[] items = new CharSequence[labels.length];
        for (int i = 0; i < labels.length; i++) items[i] = getString(labels[i]);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(title)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        sm.setString(key, values[which]);
                        refresh();
                    }
                }).show();
    }

    private void pickSeconds(int title, final String key, final int def, final int min,
                             final int max, final int[] presets) {
        final CharSequence[] items = new CharSequence[presets.length + 1];
        for (int i = 0; i < presets.length; i++) items[i] = String.valueOf(presets[i]);
        items[presets.length] = getString(R.string.custom_value);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(title)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which < presets.length) {
                            sm.setString(key, String.valueOf(presets[which]));
                            refresh();
                        } else {
                            askCustom(key, def, min, max);
                        }
                    }
                }).show();
    }

    private void askCustom(final String key, int def, final int min, final int max) {
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setText(String.valueOf(num(key, def, min, max)));
        et.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(getString(R.string.custom_value) + " (" + min + "–" + max + ")")
                .setView(et)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        int v;
                        try {
                            v = Integer.parseInt(et.getText().toString().trim());
                        } catch (NumberFormatException e) {
                            return;
                        }
                        sm.setString(key, String.valueOf(LaunchCoordinator.clamp(v, min, max)));
                        refresh();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
