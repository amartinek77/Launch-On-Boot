package news.androidtv.launchonboot;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Settings for the "wait for internet before launching" feature.
 * Built for a TV remote: every row is a focusable button or switch with a
 * high-contrast focused state (background + stroke, no scale). Numeric values
 * are edited in a custom dialog: left/right change the value, up/down
 * move focus between OK and Cancel.
 */
public class InternetSettingsActivity extends Activity {
    private static final int TIMEOUT_MIN = 5;
    private static final int TIMEOUT_MAX = 600;
    private static final int TIMEOUT_STEP = 5;
    private static final int RETRY_AFTER_MIN = 5;
    private static final int RETRY_AFTER_MAX = 600;
    private static final int RETRY_AFTER_STEP = 5;
    private static final int RETRY_COUNT_MIN = 1;
    private static final int RETRY_COUNT_MAX = 20;
    private static final int RETRY_COUNT_STEP = 1;
    private static final int DELAY_MIN = 0;
    private static final int DELAY_MAX = 300;
    private static final int DELAY_STEP = 5;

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
        sv.setClipToPadding(false);
        sv.setClipChildren(false);
        sv.setPadding(dp(32), dp(32), dp(32), dp(32));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClipToPadding(false);
        root.setClipChildren(false);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));
        sv.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        if (sv.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) sv.getParent();
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
        }

        TextView heading = new TextView(this);
        heading.setText(R.string.button_internet_settings);
        heading.setTextColor(getResources().getColor(R.color.button_text));
        heading.setTextSize(22);
        heading.setFocusable(false);
        heading.setPadding(0, 0, 0, dp(16));
        root.addView(heading);

        swWait = addSwitch(R.string.switch_wait_internet, SettingsManagerConstants.WAIT_INTERNET, true);
        btTimeout = addRow();
        btTimeout.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.internet_timeout, SettingsManagerConstants.INTERNET_TIMEOUT_S,
                        60, TIMEOUT_MIN, TIMEOUT_MAX, TIMEOUT_STEP, true);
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
                        SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30,
                        RETRY_AFTER_MIN, RETRY_AFTER_MAX, RETRY_AFTER_STEP, true);
            }
        });
        btCount = addRow();
        btCount.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                editNumber(R.string.internet_retry_count, SettingsManagerConstants.INTERNET_RETRY_COUNT,
                        3, RETRY_COUNT_MIN, RETRY_COUNT_MAX, RETRY_COUNT_STEP, false);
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
                        0, DELAY_MIN, DELAY_MAX, DELAY_STEP, true);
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
        lp.bottomMargin = dp(4);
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
        s.setPadding(dp(12), dp(12), dp(12), dp(12));
        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                sm.setBoolean(key, checked);
                refresh();
            }
        });
        root.addView(s, rowLp());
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
        if (!SettingsManagerConstants.FAIL_SKIP.equals(fin)
                && !SettingsManagerConstants.FAIL_LAUNCH.equals(fin)) {
            fin = SettingsManagerConstants.FAIL_LAUNCH;
        }
        btTimeout.setText(getString(R.string.internet_timeout) + ": "
                + num(SettingsManagerConstants.INTERNET_TIMEOUT_S, 60, TIMEOUT_MIN, TIMEOUT_MAX) + " s");
        btFail.setText(getString(R.string.internet_fail_action) + ": " + failLabel(fail));
        btInterval.setText(getString(R.string.internet_retry_interval) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_INTERVAL_S, 30, RETRY_AFTER_MIN, RETRY_AFTER_MAX) + " s");
        btCount.setText(getString(R.string.internet_retry_count) + ": "
                + num(SettingsManagerConstants.INTERNET_RETRY_COUNT, 3, RETRY_COUNT_MIN, RETRY_COUNT_MAX));
        btFinal.setText(getString(R.string.internet_retry_final) + ": " + failLabel(fin));
        btDelay.setText(getString(R.string.start_delay) + ": "
                + num(SettingsManagerConstants.START_DELAY_S, 0, DELAY_MIN, DELAY_MAX) + " s");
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
        // Custom buttons so D-pad focus uses the same yellow fill + white stroke.
        final Dialog dialog = new Dialog(this, R.style.TvDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(getResources().getColor(R.color.darker));
        box.setClipToPadding(false);
        box.setClipChildren(false);
        box.setPadding(dp(32), dp(24), dp(32), dp(24));
        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextColor(getResources().getColor(R.color.button_text));
        heading.setTextSize(20);
        heading.setFocusable(false);
        heading.setPadding(0, 0, 0, dp(12));
        box.addView(heading);
        final Button[] optionButtons = new Button[items.length];
        for (int i = 0; i < items.length; i++) {
            final int index = i;
            Button opt = new Button(this, null, 0, R.style.TvRowButton);
            opt.setAllCaps(false);
            opt.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            opt.setBackgroundResource(R.drawable.bg_row);
            opt.setTextColor(getResources().getColorStateList(R.color.text_row));
            opt.setFocusable(true);
            opt.setClickable(true);
            opt.setMinHeight(dp(52));
            opt.setPadding(dp(16), dp(12), dp(16), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(8);
            box.addView(opt, lp);
            optionButtons[i] = opt;
            opt.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selected[0] = index;
                    refreshChoiceMarks(optionButtons, items, selected[0]);
                }
            });
        }
        refreshChoiceMarks(optionButtons, items, selected[0]);
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setClipToPadding(false);
        actions.setClipChildren(false);
        actions.setPadding(0, dp(16), 0, 0);
        Button cancel = styledDialogButton(getString(R.string.button_cancel));
        Button ok = styledDialogButton(getString(R.string.button_confirm));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(dp(8), 0, 0, 0);
        actions.addView(ok, blp);
        actions.addView(cancel, blp);
        box.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sm.setString(key, values[selected[0]]);
                refresh();
                dialog.dismiss();
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.setContentView(box);
        dialog.setCancelable(true);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            View decor = dialog.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                ((ViewGroup) decor).setClipChildren(false);
                ((ViewGroup) decor).setClipToPadding(false);
            }
        }
        optionButtons[selected[0]].requestFocus();
    }

    private void refreshChoiceMarks(Button[] buttons, CharSequence[] items, int selected) {
        for (int i = 0; i < buttons.length; i++) {
            String mark = (i == selected) ? "●  " : "○  ";
            buttons[i].setText(mark + items[i]);
        }
    }

    private void editNumber(final int titleRes, final String key, final int def,
                            final int min, final int max, final int step,
                            final boolean secondsUnit) {
        final int[] value = {num(key, def, min, max)};
        final Dialog dialog = new Dialog(this, R.style.TvDialog) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                int code = event.getKeyCode();
                if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT) {
                    // Left/right always change the value, even when OK or Cancel is focused.
                    if (event.getAction() == KeyEvent.ACTION_DOWN) {
                        int delta = (code == KeyEvent.KEYCODE_DPAD_RIGHT) ? step : -step;
                        value[0] = LaunchCoordinator.clamp(value[0] + delta, min, max);
                        // updateLabels is assigned after the dialog is constructed; invoked via tag.
                        Runnable u = (Runnable) getWindow().getDecorView().getTag();
                        if (u != null) {
                            u.run();
                        }
                    }
                    return true;
                }
                if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                        View ok = findViewById(R.id.edit_number_ok);
                        View cancel = findViewById(R.id.edit_number_cancel);
                        if (ok != null && cancel != null) {
                            if (ok.hasFocus()) {
                                cancel.requestFocus();
                            } else {
                                ok.requestFocus();
                            }
                        }
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_edit_number);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        final TextView title = dialog.findViewById(R.id.edit_number_title);
        final TextView number = dialog.findViewById(R.id.edit_number_value);
        final TextView hint = dialog.findViewById(R.id.edit_number_hint);
        final Button ok = dialog.findViewById(R.id.edit_number_ok);
        final Button cancel = dialog.findViewById(R.id.edit_number_cancel);

        title.setFocusable(false);
        title.setClickable(false);
        number.setFocusable(false);
        number.setClickable(false);
        hint.setFocusable(false);
        hint.setClickable(false);
        ok.setNextFocusUpId(R.id.edit_number_cancel);
        ok.setNextFocusDownId(R.id.edit_number_cancel);
        ok.setNextFocusLeftId(R.id.edit_number_ok);
        ok.setNextFocusRightId(R.id.edit_number_ok);
        cancel.setNextFocusUpId(R.id.edit_number_ok);
        cancel.setNextFocusDownId(R.id.edit_number_ok);
        cancel.setNextFocusLeftId(R.id.edit_number_cancel);
        cancel.setNextFocusRightId(R.id.edit_number_cancel);

        final Runnable update = new Runnable() {
            @Override
            public void run() {
                value[0] = LaunchCoordinator.clamp(value[0], min, max);
                String shown = secondsUnit
                        ? (value[0] + " " + getString(R.string.unit_seconds))
                        : String.valueOf(value[0]);
                number.setText(shown);
                title.setText(getString(R.string.editing_value, getString(titleRes), shown));
            }
        };
        dialog.getWindow().getDecorView().setTag(update);

        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sm.setString(key, String.valueOf(LaunchCoordinator.clamp(value[0], min, max)));
                refresh();
                dialog.dismiss();
            }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
            }
        });
        update.run();

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            View decor = dialog.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                ((ViewGroup) decor).setClipChildren(false);
                ((ViewGroup) decor).setClipToPadding(false);
            }
        }
        ok.post(new Runnable() {
            @Override public void run() {
                ok.requestFocus();
            }
        });
    }

    private Button styledDialogButton(String label) {
        Button b = new Button(this, null, 0, R.style.TvButton);
        b.setText(label);
        b.setAllCaps(false);
        b.setBackgroundResource(R.drawable.bg_button);
        b.setTextColor(getResources().getColorStateList(R.color.text_button));
        b.setFocusable(true);
        b.setClickable(true);
        b.setMinHeight(dp(52));
        b.setMinWidth(dp(72));
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        return b;
    }
}
