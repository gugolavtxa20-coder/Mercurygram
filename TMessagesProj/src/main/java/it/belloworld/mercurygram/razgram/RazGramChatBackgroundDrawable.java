package it.belloworld.mercurygram.razgram;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;

/**
 * Lightweight custom chat wallpaper renderer in the RazGram cockatiel palette:
 * warm sand/cream gradient (or warm charcoal-slate in dark mode) with a subtle
 * repeating pixel-art plane pattern. Zero heavy allocations per frame.
 */
public final class RazGramChatBackgroundDrawable {

    private static final Paint bgPaint = new Paint();
    private static final Paint planePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static Bitmap scaledPlane;
    private static int cachedW = -1;
    private static int cachedH = -1;
    private static boolean cachedDark = false;

    private RazGramChatBackgroundDrawable() {
    }

    public static void draw(Context context, Canvas canvas, int width, int height) {
        if (context == null || canvas == null || width <= 0 || height <= 0) {
            return;
        }
        final boolean dark = Theme.isCurrentThemeDark();
        if (width != cachedW || height != cachedH || dark != cachedDark) {
            cachedW = width;
            cachedH = height;
            cachedDark = dark;
            int c0 = dark ? 0xFF1F1B17 : RazGramPrefs.COLOR_CREAM_BG;
            int c1 = dark ? 0xFF2B241D : RazGramPrefs.COLOR_SAND_LIGHT;
            int c2 = dark ? 0xFF231D16 : 0xFFEBD39A;
            bgPaint.setShader(new LinearGradient(0, 0, width, height,
                    new int[]{c0, c1, c2},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0, 0, width, height, bgPaint);

        if (scaledPlane == null || scaledPlane.isRecycled()) {
            try {
                Bitmap raw = BitmapFactory.decodeResource(context.getResources(), R.drawable.razgram_logo);
                if (raw != null) {
                    int sz = Math.max(24, AndroidUtilities.dp(44));
                    scaledPlane = Bitmap.createScaledBitmap(raw, sz, sz, true);
                    if (scaledPlane != raw) {
                        raw.recycle();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (scaledPlane != null && !scaledPlane.isRecycled()) {
            planePaint.setAlpha(dark ? 22 : 34);
            int stepX = AndroidUtilities.dp(98);
            int stepY = AndroidUtilities.dp(98);
            int rowIdx = 0;
            for (int y = -stepY / 2; y < height + stepY; y += stepY) {
                int offsetX = (rowIdx % 2 == 0) ? 0 : stepX / 2;
                for (int x = -stepX / 2 + offsetX; x < width + stepX; x += stepX) {
                    canvas.drawBitmap(scaledPlane, x, y, planePaint);
                }
                rowIdx++;
            }
        }
    }
}
