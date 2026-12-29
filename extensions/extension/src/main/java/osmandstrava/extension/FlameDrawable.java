package osmandstrava.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** The "whatshot" flame of Google's Material icons (Apache License 2.0), on a 24 x 24 grid. */
final class FlameDrawable extends Drawable {

    private static final float GRID = 24f;

    private final Path path = new Path();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size;

    FlameDrawable(int sizePx) {
        size = sizePx;
        paint.setColor(Color.WHITE);
        path.setFillType(Path.FillType.EVEN_ODD);
        path.moveTo(13.5f, 0.67f);
        path.cubicTo(13.5f, 0.67f, 14.24f, 3.32f, 14.24f, 5.47f);
        path.cubicTo(14.24f, 7.53f, 12.89f, 9.2f, 10.83f, 9.2f);
        path.cubicTo(8.76f, 9.2f, 7.2f, 7.53f, 7.2f, 5.47f);
        path.lineTo(7.23f, 5.11f);
        path.cubicTo(5.21f, 7.51f, 4f, 10.62f, 4f, 14f);
        path.cubicTo(4f, 18.42f, 7.58f, 22f, 12f, 22f);
        path.cubicTo(16.42f, 22f, 20f, 18.42f, 20f, 14f);
        path.cubicTo(20f, 8.61f, 17.41f, 3.8f, 13.5f, 0.67f);
        path.close();
        path.moveTo(11.71f, 19f);
        path.cubicTo(9.93f, 19f, 8.49f, 17.6f, 8.49f, 15.86f);
        path.cubicTo(8.49f, 14.24f, 9.54f, 13.1f, 11.3f, 12.74f);
        path.cubicTo(13.07f, 12.38f, 14.9f, 11.53f, 15.92f, 10.16f);
        path.cubicTo(16.31f, 11.45f, 16.51f, 12.81f, 16.51f, 14.2f);
        path.cubicTo(16.51f, 16.85f, 14.36f, 19f, 11.71f, 19f);
        path.close();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.scale(bounds.width() / GRID, bounds.height() / GRID);
        canvas.drawPath(path, paint);
        canvas.restoreToCount(save);
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
