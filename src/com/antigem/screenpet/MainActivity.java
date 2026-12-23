package com.antigem.screenpet;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import java.io.File;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.InputStream;
import android.widget.Toast;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;
    private static final int REQ_PICK_IMAGE = 1002;

    private Prefs prefs;
    private ImageView previewImage;
    private TextView previewName;
    private TextView statusText;
    private EditText nameInput;
    private SeekBar sizeSeek;
    private SeekBar speedSeek;
    private CheckBox checkWander;
    private CheckBox checkMessages;
    private LinearLayout petChoices;
    private final String[] builtinTypes = new String[] {"builtin:blob", "builtin:cat", "builtin:ghost", "builtin:bunny", "builtin:penguin"};
    private final String[] builtinNames = new String[] {"Blob", "Cat", "Ghost", "Bunny", "Penguin"};
    private HackerModeHandler hackerHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        prefs = new Prefs(this);

        previewImage = (ImageView) findViewById(R.id.previewImage);
        previewName = (TextView) findViewById(R.id.previewName);
        statusText = (TextView) findViewById(R.id.statusText);
        nameInput = (EditText) findViewById(R.id.nameInput);
        sizeSeek = (SeekBar) findViewById(R.id.sizeSeek);
        speedSeek = (SeekBar) findViewById(R.id.speedSeek);
        checkWander = (CheckBox) findViewById(R.id.checkWander);
        checkMessages = (CheckBox) findViewById(R.id.checkMessages);
        petChoices = (LinearLayout) findViewById(R.id.petChoices);

        nameInput.setText(prefs.getPetName());
        sizeSeek.setProgress(prefs.getSize());
        speedSeek.setProgress(prefs.getSpeed());
        checkWander.setChecked(prefs.getWander());
        checkMessages.setChecked(prefs.getMessages());

        Button btnStart = (Button) findViewById(R.id.btnStart);
        Button btnStop = (Button) findViewById(R.id.btnStop);
        Button btnUpload = (Button) findViewById(R.id.btnUpload);
        Button btnDraw = (Button) findViewById(R.id.btnDraw);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startPet(); }
        });
        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { stopPet(); }
        });
        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pickImage(); }
        });
        btnDraw.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, DrawActivity.class));
            }
        });

        nameInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) saveName();
            }
        });

        sizeSeek.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                prefs.setSize(progress);
                refreshPreview();
                notifyServiceRefresh();
            }
        });
        speedSeek.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                prefs.setSpeed(progress);
                notifyServiceRefresh();
            }
        });
        checkWander.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.setWander(isChecked);
                notifyServiceRefresh();
            }
        });
        checkMessages.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.setMessages(isChecked);
                notifyServiceRefresh();
            }
        });

        buildPetChoices();
        refreshPreview();
        updateStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveName();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPreview();
        buildPetChoices();
        updateStatus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hackerHandler != null) {
            hackerHandler = null;
        }
    }

    private void saveName() {
        String n = nameInput.getText().toString().trim();
        if (n.length() == 0) n = "Mochi";
        prefs.setPetName(n);
        previewName.setText(n);
        notifyServiceRefresh();
    }

    private void saveNameSilently() {
        String n = nameInput.getText().toString().trim();
        if (n.length() > 0) prefs.setPetName(n);
    }

    private void buildPetChoices() {
        petChoices.removeAllViews();
        for (int i = 0; i < builtinTypes.length; i++) {
            final String type = builtinTypes[i];
            final String label = builtinNames[i];
            petChoices.addView(makePetChoice(type, label, null));
        }
        String custom = prefs.getCustomPath();
        if (custom != null && custom.length() > 0 && new File(custom).exists()) {
            Bitmap bmp = PetRenderer.loadCustom(custom, dp(96));
            petChoices.addView(makePetChoice("custom", "My pet", bmp));
        }
    }

    private void refreshPreview() {
        saveNameSilently();
        int size = dp(120);
        Bitmap bmp = PetRenderer.render(this, prefs.getPetType(), prefs.getCustomPath(), size, 6);
        previewImage.setImageBitmap(bmp);
        previewName.setText(prefs.getPetName());
    }

    private void updateStatus() {
        if (prefs.isRunning()) {
            statusText.setText(R.string.status_on);
            statusText.setTextColor(Color.parseColor("#2E9B6A"));
        } else {
            statusText.setText(R.string.status_off);
            statusText.setTextColor(Color.parseColor("#6C7A8E"));
        }
    }

    private LinearLayout makePetChoice(String type, String label, Bitmap bmp) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER);
        int pad = dp(10);
        wrap.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(10));
        wrap.setLayoutParams(lp);

        boolean selected = type.equals(prefs.getPetType());
        wrap.setBackgroundResource(selected ? R.drawable.chip_selected : R.drawable.chip_bg);

        ImageView img = new ImageView(this);
        Bitmap b = bmp != null ? bmp : PetRenderer.render(this, type, null, dp(72), 0);
        img.setImageBitmap(b);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(64), dp(64));
        ilp.gravity = Gravity.CENTER;
        wrap.addView(img, ilp);

        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Color.parseColor("#24324A"));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(4);
        wrap.addView(t, tlp);

        wrap.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.setPetType(type);
                refreshPreview();
                buildPetChoices();
                notifyServiceRefresh();
            }
        });
        return wrap;
    }

    private void startPet() {
        saveName();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, R.string.overlay_permission_needed, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
            return;
        }
        Intent svc = new Intent(this, PetOverlayService.class);
        svc.setAction(PetOverlayService.ACTION_START);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(svc);
        } else {
            startService(svc);
        }
        prefs.setRunning(true);
        updateStatus();
        Toast.makeText(this, R.string.pet_running, Toast.LENGTH_SHORT).show();
    }

    private void stopPet() {
        Intent svc = new Intent(this, PetOverlayService.class);
        svc.setAction(PetOverlayService.ACTION_STOP);
        startService(svc);
        prefs.setRunning(false);
        updateStatus();
    }

    private void notifyServiceRefresh() {
        if (!prefs.isRunning()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) return;
        Intent svc = new Intent(this, PetOverlayService.class);
        svc.setAction(PetOverlayService.ACTION_REFRESH);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(svc);
        } else {
            startService(svc);
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OVERLAY) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                startPet();
            } else {
                Toast.makeText(this, R.string.overlay_permission_needed, Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (requestCode == REQ_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                InputStream in = getContentResolver().openInputStream(uri);
                Bitmap bmp = BitmapFactory.decodeStream(in);
                if (in != null) in.close();
                if (bmp == null) {
                    Toast.makeText(this, "Could not read image", Toast.LENGTH_SHORT).show();
                    return;
                }
                int s = Math.min(bmp.getWidth(), bmp.getHeight());
                int x = (bmp.getWidth() - s) / 2;
                int y = (bmp.getHeight() - s) / 2;
                Bitmap square = Bitmap.createBitmap(bmp, x, y, s, s);
                Bitmap scaled = Bitmap.createScaledBitmap(square, 512, 512, true);
                if (square != bmp) square.recycle();
                if (scaled != bmp) bmp.recycle();

                File dir = new File(getFilesDir(), "pets");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "custom_pet.png");
                FileOutputStream fos = new FileOutputStream(out);
                scaled.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
                fos.close();
                scaled.recycle();

                prefs.setCustomPath(out.getAbsolutePath());
                prefs.setPetType("custom");
                refreshPreview();
                buildPetChoices();
                notifyServiceRefresh();
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to import image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ===== Hacker mode section =====
    public void openHackerDialog() {
        if (prefs.isRunning()) {
            new HackerModeDialog(this, new HackerModeDialog.OnCommandSentListener() {
                @Override public void onCommandSent(String command) {
                    Toast.makeText(MainActivity.this, "Message: " + command, Toast.LENGTH_SHORT).show();
                }
            }).show();
        } else {
            Toast.makeText(this, "Start the pet first", Toast.LENGTH_SHORT).show();
        }
    }

    public void triggerHackerModeDialog() {
        openHackerDialog();
    }

    public void setHackerMode(boolean active) {
        // UI update if needed
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private abstract static class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
    }
}
