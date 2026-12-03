package news.androidtv.launchonboot;

import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;

/**
 * Makes D-pad focus obvious on a TV remote: a slight scale on top of the
 * {@code state_focused} background drawables (bright fill + thick stroke).
 */
final class TvFocus {
    private static final float SCALE = 1.06f;

    private TvFocus() {}

    static void apply(View view) {
        if (view == null) {
            return;
        }
        view.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.animate()
                        .scaleX(hasFocus ? SCALE : 1f)
                        .scaleY(hasFocus ? SCALE : 1f)
                        .setDuration(80)
                        .start();
            }
        });
    }

    static void applyTree(View root) {
        if (root == null) {
            return;
        }
        if (root instanceof Button || root instanceof Switch) {
            apply(root);
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                applyTree(g.getChildAt(i));
            }
        }
    }
}
