package it.belloworld.mercurygram.razgram;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.lang.ref.WeakReference;

/**
 * Cold-start animated splash overlay for RazGram:
 * a crooked warm sand circle gets straightened by the pixel-art cockatiel plane
 * flying in smoothly from the right along a curved Bezier arc (uniform scale,
 * zero distortion), then fades out into the app or onboarding.
 */
public final class RazGramSplashOverlay {

    private static boolean shownThisProcess = false;
    private static WeakReference<FrameLayout> activeOverlayRef;
    private static WeakReference<ValueAnimator> activeAnimatorRef;

    private RazGramSplashOverlay() {
    }

    public static void showIfNeeded(Context context, FrameLayout root) {
        if (shownThisProcess || context == null || root == null) {
            return;
        }
        shownThisProcess = true;

        try {
            final boolean isNight = (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
                    || Theme.isCurrentThemeDark();

            final FrameLayout overlay = new FrameLayout(context);
            overlay.setClickable(true);
            overlay.setFocusable(true);
            overlay.setBackgroundColor(isNight ? 0xFF1F1B17 : RazGramPrefs.COLOR_CREAM_BG);

            // Crooked warm cockatiel circle badge
            GradientDrawable circleBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{
                            RazGramPrefs.COLOR_CREAM_BG,
                            RazGramPrefs.COLOR_SAND_LIGHT,
                            RazGramPrefs.COLOR_SAND_WARM
                    }
            );
            circleBg.setShape(GradientDrawable.OVAL);
            circleBg.setStroke(AndroidUtilities.dp(3),
                    Theme.multAlpha(RazGramPrefs.COLOR_CHEEK_ORANGE, 0.48f));

            final View circleView = new View(context);
            circleView.setBackground(circleBg);
            final float crookedX = -AndroidUtilities.dp(20);
            final float crookedY = AndroidUtilities.dp(14);
            final float crookedRot = -15f;
            circleView.setTranslationX(crookedX);
            circleView.setTranslationY(crookedY);
            circleView.setRotation(crookedRot);
            circleView.setScaleX(0.90f);
            circleView.setScaleY(0.90f);
            overlay.addView(circleView, LayoutHelper.createFrame(144, 144, Gravity.CENTER, 0, 0, 0, 24));

            // Pixel-art cockatiel plane (strictly uniform scaleX == scaleY)
            final ImageView planeView = new ImageView(context);
            planeView.setImageResource(R.drawable.razgram_logo);
            planeView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            final float startX = AndroidUtilities.dp(240);
            final float startY = -AndroidUtilities.dp(72);
            final float ctrlX = AndroidUtilities.dp(95);
            final float ctrlY = -AndroidUtilities.dp(130);
            planeView.setTranslationX(startX);
            planeView.setTranslationY(startY);
            planeView.setRotation(-22f);
            planeView.setScaleX(0.72f);
            planeView.setScaleY(0.72f);
            planeView.setAlpha(0f);
            overlay.addView(planeView, LayoutHelper.createFrame(106, 106, Gravity.CENTER, 0, 0, 0, 24));

            // Brand wordmark fading in once circle is straightened
            final TextView titleView = new TextView(context);
            titleView.setText("RazGram");
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setTextColor(isNight ? Color.WHITE : RazGramPrefs.COLOR_CHARCOAL_OUTLINE);
            titleView.setAlpha(0f);
            titleView.setTranslationY(AndroidUtilities.dp(12));
            overlay.addView(titleView, LayoutHelper.createFrame(
                    LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                    Gravity.CENTER, 0, 96, 0, 0));

            root.addView(overlay, LayoutHelper.createFrame(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            activeOverlayRef = new WeakReference<>(overlay);

            final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(1250);
            animator.setStartDelay(80);
            activeAnimatorRef = new WeakReference<>(animator);

            final DecelerateInterpolator decel = new DecelerateInterpolator(2.0f);
            final OvershootInterpolator overshoot = new OvershootInterpolator(2.2f);

            animator.addUpdateListener(anim -> {
                float t = (float) anim.getAnimatedValue();

                // 1) Plane swoops in along curved quadratic Bezier arc from right (0.0 -> 0.50)
                float pf = Math.max(0f, Math.min(1f, t / 0.50f));
                float pe = decel.getInterpolation(pf);
                float inv = 1f - pe;
                float px = inv * inv * startX + 2f * inv * pe * ctrlX;
                float py = inv * inv * startY + 2f * inv * pe * ctrlY;
                planeView.setTranslationX(px);
                planeView.setTranslationY(py);
                planeView.setRotation(-22f * inv);
                float ps = 0.72f + 0.28f * pe;
                planeView.setScaleX(ps);
                planeView.setScaleY(ps);
                planeView.setAlpha(Math.min(1f, pf * 2.6f));

                // 2) Circle snaps straight & centered as plane settles (0.40 -> 0.72)
                float cf = Math.max(0f, Math.min(1f, (t - 0.40f) / 0.32f));
                float ce = overshoot.getInterpolation(cf);
                circleView.setTranslationX(crookedX * (1f - ce));
                circleView.setTranslationY(crookedY * (1f - ce));
                circleView.setRotation(crookedRot * (1f - ce));
                float cs = 0.90f + 0.10f * ce;
                circleView.setScaleX(cs);
                circleView.setScaleY(cs);

                // Subtle uniform spring bounce on plane upon landing
                if (t >= 0.50f && t <= 0.72f) {
                    float nf = (t - 0.50f) / 0.22f;
                    float bounce = (float) Math.sin(nf * Math.PI) * 0.06f;
                    planeView.setScaleX(1f + bounce);
                    planeView.setScaleY(1f + bounce);
                } else if (t > 0.72f) {
                    planeView.setScaleX(1f);
                    planeView.setScaleY(1f);
                }

                // 3) Title fades in (0.55 -> 0.78)
                float tf = Math.max(0f, Math.min(1f, (t - 0.55f) / 0.23f));
                float te = decel.getInterpolation(tf);
                titleView.setAlpha(te);
                titleView.setTranslationY(AndroidUtilities.dp(12) * (1f - te));

                // 4) Smoothly fade out overlay to reveal app / onboarding (0.80 -> 1.00)
                if (t >= 0.80f) {
                    overlay.setClickable(false);
                    overlay.setFocusable(false);
                    float ff = (t - 0.80f) / 0.20f;
                    overlay.setAlpha(1f - ff);
                }
            });

            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    removeOverlay();
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    removeOverlay();
                }
            });

            overlay.post(animator::start);
        } catch (Throwable ignored) {
            removeOverlay();
        }
    }

    public static void cleanup() {
        if (activeAnimatorRef != null) {
            ValueAnimator anim = activeAnimatorRef.get();
            activeAnimatorRef = null;
            if (anim != null && anim.isRunning()) {
                anim.cancel();
            }
        }
        removeOverlay();
    }

    private static void removeOverlay() {
        if (activeOverlayRef == null) {
            return;
        }
        FrameLayout overlay = activeOverlayRef.get();
        activeOverlayRef = null;
        if (overlay != null) {
            ViewGroup parent = (ViewGroup) overlay.getParent();
            if (parent != null) {
                parent.removeView(overlay);
            }
        }
    }
}
