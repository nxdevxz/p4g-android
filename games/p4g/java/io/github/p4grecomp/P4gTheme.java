package io.github.p4grecomp;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.Shape;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shared launcher palette; does not change the game's renderer or touch overlay. */
final class P4gTheme {
    static final int BACKGROUND = 0xff151410;
    static final int PANEL = 0xff292823;
    static final int YELLOW = 0xffffdb00;
    static final int ORANGE = 0xffff8732, PINK = 0xffff719a, AQUA = 0xff58d9cf;
    static final int INK = Color.rgb(20, 20, 20);
    static final int TEXT = Color.rgb(236, 238, 242);
    static final int MUTED = 0xffd0cbb9;

    private P4gTheme() {}

    static int dp(android.content.Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static void apply(Activity activity) {
        activity.getWindow().setStatusBarColor(BACKGROUND);
        activity.getWindow().setNavigationBarColor(BACKGROUND);
    }

    // Draw the diagonal TV stripes at a fixed density so they stay crisp in either orientation.
    static ShapeDrawable band(android.content.Context context, int base, int accent, boolean spectrum) {
        float unit = context.getResources().getDisplayMetrics().density;
        return new ShapeDrawable(new Shape() {
            final Path path = new Path();
            final int[] stripes = spectrum ? new int[] {ORANGE, PINK, AQUA, INK} : new int[] {accent};
            @Override public void draw(Canvas canvas, Paint paint) {
                paint.setColor(base);
                canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
                float width = getWidth(), height = getHeight(), stripe = 7 * unit;
                float x = width - stripes.length * stripe - 10 * unit;
                for (int color : stripes) {
                    paint.setColor(color);
                    path.reset();
                    path.moveTo(x + 10 * unit, 0);
                    path.lineTo(x + stripe + 10 * unit, 0);
                    path.lineTo(x + stripe, height);
                    path.lineTo(x, height);
                    path.close();
                    canvas.drawPath(path, paint);
                    x += stripe;
                }
            }
        });
    }

    static void headline(TextView view) {
        view.setBackground(band(view.getContext(), YELLOW, INK, true));
        view.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        view.setTextColor(INK);
        view.setPadding(dp(view.getContext(), 14), dp(view.getContext(), 6),
                dp(view.getContext(), 44), dp(view.getContext(), 6));
    }

    static void menuHeader(Button button, String key, boolean open) {
        int accent = "display".equals(key) ? ORANGE : "controls".equals(key) ? AQUA :
                "content".equals(key) ? PINK : YELLOW;
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888),
                band(button.getContext(), open ? accent : 0xff333129, open ? INK : accent, false), null));
        button.setTextColor(open ? INK : TEXT);
        button.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        button.setPadding(dp(button.getContext(), 14), dp(button.getContext(), 8),
                dp(button.getContext(), 22), dp(button.getContext(), 8));
    }

    static void button(Button button, boolean primary) {
        button.setAllCaps(false);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextSize(14);
        button.setStateListAnimator(null);
        button.setMinHeight(dp(button.getContext(), 48));
        button.setPadding(dp(button.getContext(), 14), dp(button.getContext(), 10),
                dp(button.getContext(), 14), dp(button.getContext(), 10));
        button.setBackgroundTintList(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xff37352d);
        shape.setCornerRadius(dp(button.getContext(), 4));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888),
                primary ? band(button.getContext(), YELLOW, INK, false) : shape, null));
        if (primary) button.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC));
        button.setTextColor(new ColorStateList(
                new int[][] {new int[] {-android.R.attr.state_enabled}, new int[] {}},
                new int[] {MUTED, primary ? INK : TEXT}));
    }

    static void section(LinearLayout root, String text) {
        TextView heading = new TextView(root.getContext());
        heading.setText(text);
        heading.setTextColor(YELLOW);
        heading.setTextSize(12);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setLetterSpacing(0.08f);
        heading.setPadding(0, dp(root.getContext(), 14), 0, dp(root.getContext(), 6));
        root.addView(heading);
    }
}
