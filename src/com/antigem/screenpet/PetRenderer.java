package com.antigem.screenpet;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.File;

public class PetRenderer {

    public static Bitmap render(Context ctx, String type, String customPath, int sizePx, long frame) {
        if ("custom".equals(type)) {
            Bitmap b = loadCustom(customPath, sizePx);
            if (b != null) return b;
        }
        if ("builtin:cat".equals(type)) return drawCat(sizePx, frame);
        if ("builtin:ghost".equals(type)) return drawGhost(sizePx, frame);
        if ("builtin:bunny".equals(type)) return drawBunny(sizePx, frame);
        if ("builtin:penguin".equals(type)) return drawPenguin(sizePx, frame);
        return drawBlob(sizePx, frame);
    }

    public static Bitmap loadCustom(String path, int sizePx) {
        if (path == null || path.length() == 0) return null;
        File f = new File(path);
        if (!f.exists()) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, opts);
        int sample = 1;
        while (opts.outWidth / sample > sizePx * 2 || opts.outHeight / sample > sizePx * 2) sample *= 2;
        BitmapFactory.Options opts2 = new BitmapFactory.Options();
        opts2.inSampleSize = sample;
        Bitmap src = BitmapFactory.decodeFile(path, opts2);
        if (src == null) return null;
        Bitmap scaled = Bitmap.createScaledBitmap(src, sizePx, sizePx, true);
        if (scaled != src) src.recycle();
        return scaled;
    }

    private static float bob(long frame, float amp) {
        return (float) Math.sin(frame * 0.12) * amp;
    }

    private static float squish(long frame) {
        return (float) Math.sin(frame * 0.12) * 0.03f;
    }

    public static Bitmap drawBlob(int size, long frame) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = size;
        float pad = s * 0.08f;
        float by = bob(frame, s * 0.03f);
        float sq = squish(frame);

        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setShader(new LinearGradient(0, pad, 0, s - pad, Color.parseColor("#7ED7FF"), Color.parseColor("#4AA8F0"), Shader.TileMode.CLAMP));
        RectF bodyR = new RectF(pad + s * sq, pad + s * 0.18f + by - s * sq, s - pad - s * sq, s - pad * 0.6f + by + s * sq);
        c.drawRoundRect(bodyR, s * 0.32f, s * 0.32f, body);

        // shine
        Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
        shine.setColor(Color.argb(90, 255, 255, 255));
        c.drawOval(new RectF(s * 0.25f, s * 0.28f + by, s * 0.45f, s * 0.42f + by), shine);

        drawEyes(c, s * 0.35f, s * 0.48f + by, s * 0.65f, s * 0.48f + by, s * 0.055f, frame);
        drawMouth(c, s * 0.5f, s * 0.60f + by, s * 0.08f);

        // blush
        Paint blush = new Paint(Paint.ANTI_ALIAS_FLAG);
        blush.setColor(Color.argb(70, 255, 120, 140));
        c.drawOval(new RectF(s * 0.18f, s * 0.54f + by, s * 0.30f, s * 0.62f + by), blush);
        c.drawOval(new RectF(s * 0.70f, s * 0.54f + by, s * 0.82f, s * 0.62f + by), blush);

        // feet
        Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
        foot.setColor(Color.parseColor("#3C93D8"));
        float fy = s - pad * 0.9f + by;
        c.drawOval(new RectF(s * 0.26f, fy - s * 0.06f, s * 0.42f, fy + s * 0.05f), foot);
        c.drawOval(new RectF(s * 0.58f, fy - s * 0.06f, s * 0.74f, fy + s * 0.05f), foot);
        return b;
    }

    public static Bitmap drawCat(int size, long frame) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = size;
        float by = bob(frame, s * 0.03f);
        float pad = s * 0.12f;

        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setColor(Color.parseColor("#FFCC80"));
        // ears
        Path earL = new Path();
        earL.moveTo(s * 0.22f, s * 0.38f + by);
        earL.lineTo(s * 0.30f, s * 0.10f + by);
        earL.lineTo(s * 0.45f, s * 0.28f + by);
        earL.close();
        c.drawPath(earL, body);
        Path earR = new Path();
        earR.moveTo(s * 0.78f, s * 0.38f + by);
        earR.lineTo(s * 0.70f, s * 0.10f + by);
        earR.lineTo(s * 0.55f, s * 0.28f + by);
        earR.close();
        c.drawPath(earR, body);

        Paint innerEar = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerEar.setColor(Color.parseColor("#FFB0A0"));
        Path ieL = new Path();
        ieL.moveTo(s * 0.27f, s * 0.35f + by); ieL.lineTo(s * 0.32f, s * 0.18f + by); ieL.lineTo(s * 0.40f, s * 0.30f + by); ieL.close();
        c.drawPath(ieL, innerEar);
        Path ieR = new Path();
        ieR.moveTo(s * 0.73f, s * 0.35f + by); ieR.lineTo(s * 0.68f, s * 0.18f + by); ieR.lineTo(s * 0.60f, s * 0.30f + by); ieR.close();
        c.drawPath(ieR, innerEar);

        // head/body
        c.drawOval(new RectF(pad, s * 0.22f + by, s - pad, s * 0.86f + by), body);

        // white belly
        Paint belly = new Paint(Paint.ANTI_ALIAS_FLAG);
        belly.setColor(Color.parseColor("#FFF6E6"));
        c.drawOval(new RectF(s * 0.30f, s * 0.50f + by, s * 0.70f, s * 0.82f + by), belly);

        drawEyes(c, s * 0.37f, s * 0.48f + by, s * 0.63f, s * 0.48f + by, s * 0.05f, frame);
        // nose
        Paint nose = new Paint(Paint.ANTI_ALIAS_FLAG);
        nose.setColor(Color.parseColor("#FF9AA2"));
        Path n = new Path();
        n.moveTo(s * 0.5f, s * 0.56f + by);
        n.lineTo(s * 0.46f, s * 0.61f + by);
        n.lineTo(s * 0.54f, s * 0.61f + by);
        n.close();
        c.drawPath(n, nose);
        // whiskers
        Paint w = new Paint(Paint.ANTI_ALIAS_FLAG);
        w.setColor(Color.parseColor("#B08860"));
        w.setStrokeWidth(s * 0.012f);
        w.setStyle(Paint.Style.STROKE);
        c.drawLine(s * 0.22f, s * 0.56f + by, s * 0.40f, s * 0.59f + by, w);
        c.drawLine(s * 0.22f, s * 0.63f + by, s * 0.40f, s * 0.63f + by, w);
        c.drawLine(s * 0.78f, s * 0.56f + by, s * 0.60f, s * 0.59f + by, w);
        c.drawLine(s * 0.78f, s * 0.63f + by, s * 0.60f, s * 0.63f + by, w);
        return b;
    }

    public static Bitmap drawGhost(int size, long frame) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = size;
        float by = bob(frame, s * 0.04f);
        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setColor(Color.parseColor("#F3F6FF"));
        body.setShadowLayer(s * 0.03f, 0, s * 0.01f, Color.argb(60, 80, 100, 160));

        Path p = new Path();
        float left = s * 0.16f, right = s * 0.84f, top = s * 0.18f + by, bot = s * 0.82f + by;
        p.moveTo(left, bot);
        p.lineTo(left, s * 0.42f + by);
        p.cubicTo(left, top - s * 0.05f, right, top - s * 0.05f, right, s * 0.42f + by);
        p.lineTo(right, bot);
        // wavy bottom
        float wave = s * 0.085f;
        for (int i = 0; i < 4; i++) {
            float x1 = right - (i * (right - left) / 4f);
            float x2 = right - ((i + 0.5f) * (right - left) / 4f);
            float x3 = right - ((i + 1) * (right - left) / 4f);
            p.quadTo(x2, bot + (i % 2 == 0 ? wave : -wave * 0.2f), x3, bot);
        }
        p.close();
        c.drawPath(p, body);

        // blush
        Paint blush = new Paint(Paint.ANTI_ALIAS_FLAG);
        blush.setColor(Color.argb(70, 255, 150, 170));
        c.drawOval(new RectF(s * 0.24f, s * 0.52f + by, s * 0.36f, s * 0.60f + by), blush);
        c.drawOval(new RectF(s * 0.64f, s * 0.52f + by, s * 0.76f, s * 0.60f + by), blush);

        drawEyes(c, s * 0.38f, s * 0.45f + by, s * 0.62f, s * 0.45f + by, s * 0.055f, frame);
        // o mouth
        Paint mouth = new Paint(Paint.ANTI_ALIAS_FLAG);
        mouth.setColor(Color.parseColor("#5A6A8A"));
        c.drawOval(new RectF(s * 0.46f, s * 0.56f + by, s * 0.54f, s * 0.64f + by), mouth);
        return b;
    }

    public static Bitmap drawBunny(int size, long frame) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = size;
        float by = bob(frame, s * 0.03f);

        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setColor(Color.parseColor("#FFF0F3"));
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(s * 0.015f);
        stroke.setColor(Color.parseColor("#F2D6DD"));

        // ears
        RectF earL = new RectF(s * 0.28f, s * 0.04f + by, s * 0.42f, s * 0.42f + by);
        RectF earR = new RectF(s * 0.58f, s * 0.04f + by, s * 0.72f, s * 0.42f + by);
        c.drawRoundRect(earL, s * 0.08f, s * 0.08f, body);
        c.drawRoundRect(earR, s * 0.08f, s * 0.08f, body);
        c.drawRoundRect(earL, s * 0.08f, s * 0.08f, stroke);
        c.drawRoundRect(earR, s * 0.08f, s * 0.08f, stroke);
        Paint inner = new Paint(Paint.ANTI_ALIAS_FLAG);
        inner.setColor(Color.parseColor("#FFD6E0"));
        c.drawRoundRect(new RectF(s * 0.32f, s * 0.12f + by, s * 0.38f, s * 0.36f + by), s * 0.04f, s * 0.04f, inner);
        c.drawRoundRect(new RectF(s * 0.62f, s * 0.12f + by, s * 0.68f, s * 0.36f + by), s * 0.04f, s * 0.04f, inner);

        // face
        c.drawOval(new RectF(s * 0.16f, s * 0.28f + by, s * 0.84f, s * 0.88f + by), body);
        c.drawOval(new RectF(s * 0.16f, s * 0.28f + by, s * 0.84f, s * 0.88f + by), stroke);

        drawEyes(c, s * 0.36f, s * 0.52f + by, s * 0.64f, s * 0.52f + by, s * 0.048f, frame);
        Paint nose = new Paint(Paint.ANTI_ALIAS_FLAG);
        nose.setColor(Color.parseColor("#FF9EB0"));
        c.drawOval(new RectF(s * 0.46f, s * 0.58f + by, s * 0.54f, s * 0.64f + by), nose);
        // mouth
        Paint m = new Paint(Paint.ANTI_ALIAS_FLAG);
        m.setColor(Color.parseColor("#C09098"));
        m.setStyle(Paint.Style.STROKE);
        m.setStrokeWidth(s * 0.012f);
        m.setStrokeCap(Paint.Cap.ROUND);
        Path mp = new Path();
        mp.moveTo(s * 0.5f, s * 0.63f + by);
        mp.quadTo(s * 0.45f, s * 0.69f + by, s * 0.42f, s * 0.66f + by);
        mp.moveTo(s * 0.5f, s * 0.63f + by);
        mp.quadTo(s * 0.55f, s * 0.69f + by, s * 0.58f, s * 0.66f + by);
        c.drawPath(mp, m);
        return b;
    }

    public static Bitmap drawPenguin(int size, long frame) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = size;
        float by = bob(frame, s * 0.025f);

        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setColor(Color.parseColor("#3A4A5E"));
        c.drawOval(new RectF(s * 0.16f, s * 0.14f + by, s * 0.84f, s * 0.90f + by), body);

        Paint belly = new Paint(Paint.ANTI_ALIAS_FLAG);
        belly.setColor(Color.parseColor("#F5F7FA"));
        c.drawOval(new RectF(s * 0.28f, s * 0.34f + by, s * 0.72f, s * 0.86f + by), belly);

        // feet
        Paint feet = new Paint(Paint.ANTI_ALIAS_FLAG);
        feet.setColor(Color.parseColor("#FFB74D"));
        c.drawOval(new RectF(s * 0.24f, s * 0.82f + by, s * 0.44f, s * 0.93f + by), feet);
        c.drawOval(new RectF(s * 0.56f, s * 0.82f + by, s * 0.76f, s * 0.93f + by), feet);

        // beak
        Paint beak = new Paint(Paint.ANTI_ALIAS_FLAG);
        beak.setColor(Color.parseColor("#FFB74D"));
        Path bp = new Path();
        bp.moveTo(s * 0.44f, s * 0.54f + by);
        bp.lineTo(s * 0.56f, s * 0.54f + by);
        bp.lineTo(s * 0.50f, s * 0.62f + by);
        bp.close();
        c.drawPath(bp, beak);

        drawEyes(c, s * 0.38f, s * 0.42f + by, s * 0.62f, s * 0.42f + by, s * 0.05f, frame);

        // wings
        Paint wing = new Paint(Paint.ANTI_ALIAS_FLAG);
        wing.setColor(Color.parseColor("#2E3D50"));
        float wingFlap = (float) Math.sin(frame * 0.12) * s * 0.03f;
        c.drawOval(new RectF(s * 0.08f, s * 0.45f + by + wingFlap, s * 0.24f, s * 0.72f + by + wingFlap), wing);
        c.drawOval(new RectF(s * 0.76f, s * 0.45f + by - wingFlap, s * 0.92f, s * 0.72f + by - wingFlap), wing);
        return b;
    }

    private static void drawEyes(Canvas c, float lx, float ly, float rx, float ry, float r, long frame) {
        Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
        white.setColor(Color.WHITE);
        Paint pupil = new Paint(Paint.ANTI_ALIAS_FLAG);
        pupil.setColor(Color.parseColor("#2C3A4A"));

        boolean blink = (frame % 60) < 4;
        if (blink) {
            Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
            line.setColor(Color.parseColor("#2C3A4A"));
            line.setStrokeWidth(r * 0.35f);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(lx - r, ly, lx + r, ly, line);
            c.drawLine(rx - r, ry, rx + r, ry, line);
            return;
        }
        c.drawCircle(lx, ly, r * 1.4f, white);
        c.drawCircle(rx, ry, r * 1.4f, white);
        float shift = (float) Math.sin(frame * 0.05) * r * 0.25f;
        c.drawCircle(lx + shift, ly + r * 0.1f, r * 0.75f, pupil);
        c.drawCircle(rx + shift, ry + r * 0.1f, r * 0.75f, pupil);
        Paint glint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glint.setColor(Color.WHITE);
        c.drawCircle(lx + shift - r * 0.25f, ly - r * 0.1f, r * 0.25f, glint);
        c.drawCircle(rx + shift - r * 0.25f, ry - r * 0.1f, r * 0.25f, glint);
    }

    private static void drawMouth(Canvas c, float cx, float cy, float r) {
        Paint m = new Paint(Paint.ANTI_ALIAS_FLAG);
        m.setColor(Color.parseColor("#2C3A4A"));
        m.setStyle(Paint.Style.STROKE);
        m.setStrokeWidth(r * 0.25f);
        m.setStrokeCap(Paint.Cap.ROUND);
        Path p = new Path();
        p.moveTo(cx - r, cy - r * 0.2f);
        p.quadTo(cx, cy + r, cx + r, cy - r * 0.2f);
        c.drawPath(p, m);
    }
}
