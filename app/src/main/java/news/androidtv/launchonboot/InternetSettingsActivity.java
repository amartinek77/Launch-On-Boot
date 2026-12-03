package news.androidtv.launchonboot;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Settings for the "wait for internet before launching" feature.
 * Built for a TV remote: every row is a focusable button or switch with a
 * high-contrast focused state, and numeric values are edited with +/- and
 * the D-pad rather than a software keyboard.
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
        sv.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(32);
        root.setPadding(pad, dp(24), pad, dp(24));
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);

        TextView heading = new TextView(this);
        heading.setText(R.string.button_internet_settings);
        heading.setTextColor(getResources().getColor(R.color.button_text));
        heading.setTextSize(22);
        heading.setPadding(0, 0, 0, dp(16));
        root.addView(heading);

        swWait = addSwitch(R.string.switch_wait_internet, SettingsManagerConstants.WAIT_INTERNET, true);
        btTimeout = addRow();
        btTimeout.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.internet_timeout, SettingsManagerConstants.INTERNET_TIMEOUT_S,
                        60, 1, 3600, 5, new int[]{10, 30, 60, 120});
            }
        });
        btFail = addRow();
        btFail.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String[] values = {SettingsManagerConstants.FAIL_LAUNCH,
                        SettingsManagerConstants.FAIL_SKIP, SettingsManagerConstants.FAIL_RETRY};
                pickChoice(R.string.internet_fail_action, SettingsManagerConstants.INTERNET_FAIL_ACTION,
                        values, new int[]{R.string.fail_launch, R.string.fail_skip, R.string.fail_retry},
                        SettingsManagerConstants.FAIL_LAUNCH);
            }
        });
        btInterval = addRow();
        btInterval.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.internet_retry_interval,
                        SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, 1, 3600, 5,
                        new int[]{10, 30, 60, 120});
            }
        });
        btCount = addRow();
        btCount.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.internet_retry_count, SettingsManagerConstants.INTERNET_RETRY_COUNT,
                        3, 0, 20, 1, new int[]{1, 2, 3, 5, 10});
            }
        });
        btFinal = addRow();
        btFinal.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                final String[] values = {SettingsManagerConstants.FAIL_LAUNCH,
                        SettingsManagerConstants.FAIL_SKIP};
                pickChoice(R.string.internet_retry_final, SettingsManagerConstants.INTERNET_RETRY_FINAL_ACTION,
                        values, new int[]{R.string.fail_launch, R.string.fail_skip},
                        SettingsManagerConstants.FAIL_LAUNCH);
            }
        });
        btDelay = addRow();
        btDelay.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.start_delay, SettingsManagerConstants.START_DELAY_S,
                        0, 0, 600, 1, new int[]{0, 5, 10, 30, 60});
            }
        });
        swToast = addSwitch(R.string.switch_internet_toast, SettingsManagerConstants.SHOW_INTERNET_TOAST, false);
        refresh();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        return lp;
    }

    private Switch addSwitch(int label, final String key, boolean def) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextColor(getResources().getColor(R.color.button_text));
        s.setChecked(sm.getBoolean(key, def));
        s.setBackgroundResource(R.drawable.bg_focus_frame);
        s.setFocusable(true);
        s.setClickable(true);
        s.setPadding(dp(8), dp(10), dp(8), dp(10));
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                sm.setBoolean(key, checked);
                refresh();
            }
        });
        root.addView(s, rowLp());
        TvFocus.apply(s);
        return s;
    }

    private Button addRow() {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setBackgroundResource(R.drawable.bg_row);
        b.setTextColor(getResources().getColorStateList(R.color.text_row));
        b.setFocusable(true);
        b.setClickable(true);
        b.setMinHeight(dp(52));
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.addView(b, rowLp());
        TvFocus.apply(b);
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
        if (SettingsManagerConstants.FAIL_SKIP.equals(fin) == false
                && SettingsManagerConstants.FAIL_LAUNCH.equals(fin) == false) {
            fin = SettingsManagerConstants.FAIL_LAUNCH;
        }
        btTimeout.setText(getString(R.string.internet_timeout) + ": "
                + num(SettingsManagerConstants.INTERNET_TIMEOUT_S, 60, 1, 3600) + " s");
        btFail.setText(getString(R.string.internet_fail_action) + ": " + failLabel(fail));
        btInterval.setText(getString(R.string.internet_retry_interval) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, 1, 3600) + " s");
        btCount.setText(getString(R.string.internet_retry_count) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_COUNT, 3, 0, 20));
        btFinal.setText(getString(R.string.internet_retry_final) + ": " + failLabel(fin));
        btDelay.setText(getString(R.string.start_delay) + ": "
                + num(SettingsManagerConstants.START_DELAY_S, 0, 0, 600) + " s");
        btTimeout.setEnabled(on);
        btFail.setEnabled(on);
        btInterval.setEnabled(on && retry);
        btCount.setEnabled(on && retry);
        btFinal.setEnabled(on && retry);
        btDelay.setEnabled(true);
    }

    private void pickChoice(int title, final String key, final String[] values, int[] labels,
                            String def) {
        CharSequence[] items = new CharSequence[labels.length];
        for (int i = 0; i < labels.length; i++) {
            items[i] = getString(labels[i]);
        }
        String current = sm.getString(key, def);
        int checked = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) {
                checked = i;
                break;
            }
        }
        final int[] selected = {checked};
        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(title)
                .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        selected[0] = which;
                    }
                })
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        sm.setString(key, values[selected[0]]);
                        refresh();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.show();
        styleDialogButtons(dialog);
    }

    private void editNumber(final int titleRes, final String key, final int def,
                            final int min, final int max, final int step, final int[] presets) {
        final int initial = num(key, def, min, max);
        final int[] value = {initial};

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        box.setPadding(pad, dp(16), pad, dp(8));

        final TextView editing = new TextView(this);
        editing.setTextColor(getResources().getColor(R.color.button_text));
        editing.setTextSize(20);
        editing.setPadding(0, 0, 0, dp(16));
        box.addView(editing);

        LinearLayout stepper = new LinearLayout(this);
        stepper.setOrientation(LinearLayout.HORIZONTAL);
        stepper.setGravity(Gravity.CENTER);
        final Button minus = styledButton("−");
        final TextView number = new TextView(this);
        number.setTextColor(getResources().getColor(R.color.focus_fill));
        number.setTextSize(36);
        number.setGravity(Gravity.CENTER);
        number.setMinWidth(dp(96));
        number.setPadding(dp(16), dp(8), dp(16), dp(8));
        number.setBackgroundResource(R.drawable.bg_focus_frame);
        number.setFocusable(true);
        number.setClickable(true);
        final Button plus = styledButton("+");
        stepper.addView(minus);
        stepper.addView(number);
        stepper.addView(plus);
        box.addView(stepper);

        LinearLayout presetsRow = new LinearLayout(this);
        presetsRow.setOrientation(LinearLayout.HORIZONTAL);
        presetsRow.setGravity(Gravity.CENTER);
        presetsRow.setPadding(0, dp(16), 0, 0);
        box.addView(presetsRow);

        final Runnable update = new Runnable() {
            @Override
            public void run() {
                value[0] = LaunchCoordinator.clamp(value[0], min, max);
                String shown = String.valueOf(value[0]);
                number.setText(shown);
                editing.setText(getString(R.string.editing_value, getString(titleRes), shown));
                minus.setEnabled(value[0] > min);
                plus.setEnabled(value[0] < max);
            }
        };
        minus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                value[0] -= step;
                update.run();
            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                value[0] += step;
                update.run();
            }
        });
        for (final int preset : presets) {
            Button pb = styledButton(String.valueOf(preset));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), 0, dp(4), 0);
            presetsRow.addView(pb, lp);
            pb.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    value[0] = preset;
                    update.run();
                }
            });
        }
        update.run();

        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setView(box)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        sm.setString(key, String.valueOf(LaunchCoordinator.clamp(value[0], min, max)));
                        refresh();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        // When the value itself is focused, left/right/up/down adjust it.
        // Focus can still move to +/−, presets, OK and Cancel.
        number.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) {
                    return false;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_DOWN
                        || keyCode == KeyEvent.KEYCODE_MINUS) {
                    value[0] -= step;
                    update.run();
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_UP
                        || keyCode == KeyEvent.KEYCODE_PLUS) {
                    value[0] += step;
                    update.run();
                    return true;
                }
                return false;
            }
        });
        dialog.show();
        styleDialogButtons(dialog);
        number.requestFocus();
    }

    private Button styledButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setBackgroundResource(R.drawable.bg_button);
        b.setTextColor(getResources().getColorStateList(R.color.text_button));
        b.setFocusable(true);
        b.setClickable(true);
        b.setMinHeight(dp(52));
        b.setMinWidth(dp(64));
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        TvFocus.apply(b);
        return b;
    }

    private void styleDialogButtons(AlertDialog dialog) {
        int[] ids = {android.R.id.button1, android.R.id.button2, android.R.id.button3};
        for (int id : ids) {
            Button b = dialog.getButton(id);
            if (b == null) continue;
            b.setBackgroundResource(R.drawable.bg_button);
            b.setTextColor(getResources().getColorStateList(R.color.text_button));
            b.setFocusable(true);
            b.setAllCaps(false);
            b.setPadding(dp(16), dp(8), dp(16), dp(8));
            TvFocus.apply(b);
        }
    }
}
