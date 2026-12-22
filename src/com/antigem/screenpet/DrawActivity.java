package com.antigem.screenpet;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;

public class DrawActivity extends Activity {
    private DrawingView drawingView;
    private int selectedColor = Color.parseColor("#4AA8F0");
    private final int[] colors = new int[] {
        Color.parseColor("#2C3A4A"), // dark
        Color.parseColor("#4AA8F0"), // blue
        Color.parseColor("#FF8FB1"), // pink
        Color.parseColor("#FFB74D"), // orange
        Color.parseColor("#7ED957"), // green
        Color.parseColor("#A78BFA"), // purple
        Color.parseColor("#FF6B6B"), // red
        Color.parseColor("#4DD0C8"), // teal
        Color.parseColor("#8D6E63"), // brown
        Color.parseColor("#FFFFFF")  // white
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_draw);

        drawingView = (DrawingView) findViewById(R.id.drawingView);
        LinearLayout colorRow = (LinearLayout) findViewById(R.id.colorRow);
        SeekBar brushSeek = (SeekBar) findViewById(R.id.brushSeek);
        Button btnSave = (Button) findViewById(R.id.btnSave);
        Button btnClear = (Button) findViewById(R.id.btnClear);
        Button btnUndo = (Button) findViewById(R.id.btnUndo);
        final Button btnEraser = (Button) findViewById(R.id.btnEraser);

        drawingView.setBrushColor(selectedColor);
        drawingView.setBrushSize(dp(10));

        for (int i = 0; i < colors.length; i++) {
            final int c = colors[i];
            View swatch = makeSwatch(c, c == selectedColor);
            final int index = i;
            swatch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selectedColor = c;
                    drawingView.setBrushColor(c);
                    btnEraser.setBackgroundResource(R.drawable.btn_secondary);
                    refreshSwatches(colorRow);
                }
            });
            colorRow.addView(swatch);
        }

        brushSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float size = dp(Math.max(2, progress));
                drawingView.setBrushSize(size);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnEraser.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean now = !drawingView.isEraser();
                drawingView.setEraser(now);
                btnEraser.setBackgroundResource(now ? R.drawable.chip_selected : R.drawable.btn_secondary);
            }
        });
        btnUndo.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { drawingView.undo(); }
        });
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { drawingView.clear(); }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveDrawing(); }
        });
    }

    private void refreshSwatches(LinearLayout row) {
        row.removeAllViews();
        for (int i = 0; i < colors.length; i++) {
            final int c = colors[i];
            View swatch = makeSwatch(c, c == selectedColor);
            swatch.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    selectedColor = c;
                    drawingView.setBrushColor(c);
                    refreshSwatches((LinearLayout) v.getParent());
                }
            });
            row.addView(swatch);
        }
    }

    private View makeSwatch(int color, boolean selected) {
        View v = new View(this);
        int size = dp(34);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginEnd(dp(8));
        v.setLayoutParams(lp);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(dp(selected ? 3 : 1), selected ? Color.parseColor("#5B8DEF") : Color.parseColor("#CCD8E6"));
        v.setBackground(d);
        return v;
    }

    private void saveDrawing() {
        if (drawingView.isEmpty()) {
            Toast.makeText(this, "Draw something first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Bitmap bmp = drawingView.exportBitmap(512);
            File dir = new File(getFilesDir(), "pets");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "custom_pet.png");
            FileOutputStream fos = new FileOutputStream(out);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            bmp.recycle();

            Prefs prefs = new Prefs(this);
            prefs.setCustomPath(out.getAbsolutePath());
            prefs.setPetType("custom");

            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save drawing", Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
