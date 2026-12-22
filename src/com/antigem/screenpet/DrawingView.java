package com.antigem.screenpet;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {
    private static class Stroke {
        Path path = new Path();
        Paint paint;
        Stroke(Paint p) { paint = p; }
    }

    private final List<Stroke> strokes = new ArrayList<Stroke>();
    private Stroke current;
    private int brushColor = Color.parseColor("#4AA8F0");
    private float brushSize = 18f;
    private boolean eraser = false;
    private Bitmap backing;
    private Canvas backingCanvas;

    public DrawingView(Context context) { super(context); init(); }
    public DrawingView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setBackgroundColor(Color.TRANSPARENT);
    }

    public void setBrushColor(int color) { this.brushColor = color; eraser = false; }
    public void setBrushSize(float size) { this.brushSize = size; }
    public void setEraser(boolean e) { this.eraser = e; }
    public boolean isEraser() { return eraser; }

    public void clear() {
        strokes.clear();
        current = null;
        if (backing != null) backing.eraseColor(Color.TRANSPARENT);
        invalidate();
    }

    public void undo() {
        if (!strokes.isEmpty()) {
            strokes.remove(strokes.size() - 1);
            invalidate();
        }
    }

    private Paint makePaint() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(brushSize);
        if (eraser) {
            p.setColor(Color.TRANSPARENT);
            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        } else {
            p.setColor(brushColor);
        }
        return p;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            backing = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            backingCanvas = new Canvas(backing);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (backing == null) return;
        backing.eraseColor(Color.TRANSPARENT);
        for (Stroke s : strokes) {
            backingCanvas.drawPath(s.path, s.paint);
        }
        if (current != null) {
            backingCanvas.drawPath(current.path, current.paint);
        }
        canvas.drawBitmap(backing, 0, 0, null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                current = new Stroke(makePaint());
                current.path.moveTo(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (current != null) {
                    current.path.lineTo(x, y);
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (current != null) {
                    current.path.lineTo(x, y);
                    strokes.add(current);
                    current = null;
                    invalidate();
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    public Bitmap exportBitmap(int size) {
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(Color.TRANSPARENT);
        if (backing != null) {
            // scale drawing to output
            float scale = Math.min((float) size / getWidth(), (float) size / getHeight());
            float dx = (size - getWidth() * scale) / 2f;
            float dy = (size - getHeight() * scale) / 2f;
            c.save();
            c.translate(dx, dy);
            c.scale(scale, scale);
            // redraw strokes at original coordinates
            for (Stroke s : strokes) {
                c.drawPath(s.path, s.paint);
            }
            c.restore();
        }
        return out;
    }

    public boolean isEmpty() {
        return strokes.isEmpty();
    }
}
