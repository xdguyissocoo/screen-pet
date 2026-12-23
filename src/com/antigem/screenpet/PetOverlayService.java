package com.antigem.screenpet;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;

import android.content.Intent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.FrameLayout;
import android.os.Build;
import android.util.Log;

import android.widget.Toast;

import java.util.Random;

public class PetOverlayService extends Service {
    public static final String ACTION_START = "com.antigem.screenpet.START";
    public static final String ACTION_STOP = "com.antigem.screenpet.STOP";
    public static final String ACTION_REFRESH = "com.antigem.screenpet.REFRESH";
    private static final String CHANNEL_ID = "screen_pet_channel";
    private static final int NOTIF_ID = 1001;

    private WindowManager wm;
    private FrameLayout container;
    private ImageView petView;
    private TextView bubble;
    private WindowManager.LayoutParams params;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private Prefs prefs;

    private int screenW;
    private int screenH;
    private float posX;
    private float posY;
    private float velX = 1.2f;
    private float velY = 0.8f;
    private long frame = 0;
    private boolean dragging = false;
    private float dragOffsetX, dragOffsetY;
    private long lastTouchDown = 0;
    private float downRawX, downRawY;
    private boolean movedFar = false;

    private final String[] MESSAGES = new String[] {
        "Hi! 👋", "Boop!", "Let's go!", "Hehe~", "I'm here!", "Don't forget to drink water!",
        "You got this!", "*wiggles*", "Take a break?", "✨ sparkle ✨", "I like it here.", "Tap tap!",
        "Zoomies!", "Nice screen!", "I'm your buddy."
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (petView == null) return;
            frame++;
            if (frame % 3 == 0) {
                applyBitmap();
            }
            if (!dragging && prefs.getWander()) {
                movePet();
            }
            handler.postDelayed(this, 50);
        }
    };

    private final Runnable messageTick = new Runnable() {
        @Override
        public void run() {
            if (prefs != null && prefs.getMessages() && !dragging && bubble != null && random.nextInt(100) < 35) {
                showBubble(randomMessage());
            }
            handler.postDelayed(this, 12000 + random.nextInt(8000));
        }
    };

    private HackerModeHandler hackerHandler;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new Prefs(this);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : ACTION_START;
        if (ACTION_STOP.equals(action)) {
            prefs.setRunning(false);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_REFRESH.equals(action)) {
            if (container == null) {
                showOverlay();
            } else {
                refreshPet();
            }
            startForeground(NOTIF_ID, buildNotification());
            prefs.setRunning(true);
            return START_STICKY;
        }
        if (container == null) {
            showOverlay();
        } else {
            refreshPet();
        }
        startForeground(NOTIF_ID, buildNotification());
        prefs.setRunning(true);
        return START_STICKY;
    }

    private void showOverlay() {
        Point p = new Point();
        wm.getDefaultDisplay().getSize(p);
        screenW = p.x;
        screenH = p.y;

        int size = prefs.sizePx(this);
        container = new FrameLayout(this);
        petView = new ImageView(this);
        petView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(size, size);
        ivLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        container.addView(petView, ivLp);

        bubble = new TextView(this);
        bubble.setTextColor(Color.parseColor("#24324A"));
        bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        bubble.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), Color.parseColor("#DCE8F7"));
        bubble.setBackground(bg);
        bubble.setVisibility(View.GONE);
        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        bLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        container.addView(bubble, bLp);

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        posX = screenW / 2f - size / 2f;
        posY = screenH * 0.55f;
        params.x = (int) posX;
        params.y = (int) posY;

        container.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dragging = true;
                        movedFar = false;
                        dragOffsetX = e.getRawX() - params.x;
                        dragOffsetY = e.getRawY() - params.y;
                        downRawX = e.getRawX();
                        downRawY = e.getRawY();
                        lastTouchDown = System.currentTimeMillis();
                        if (hackerHandler != null) hackerHandler.onTouch(e);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downRawX;
                        float dy = e.getRawY() - downRawY;
                        if (Math.abs(dx) > dp(6) || Math.abs(dy) > dp(6)) movedFar = true;
                        if (movedFar) {
                            posX = e.getRawX() - dragOffsetX;
                            posY = e.getRawY() - dragOffsetY;
                            clampPosition();
                            params.x = (int) posX;
                            params.y = (int) posY;
                            wm.updateViewLayout(container, params);
                        }
                        if (hackerHandler != null) hackerHandler.onTouch(e);
                        return true;
                    case MotionEvent.ACTION_UP:
                        dragging = false;
                        long held = System.currentTimeMillis() - lastTouchDown;
                        if (!movedFar) {
                            onPetTap();
                        } else {
                            velX = (random.nextBoolean() ? 1 : -1) * prefs.speedPx(PetOverlayService.this);
                            velY = (random.nextFloat() - 0.5f) * prefs.speedPx(PetOverlayService.this);
                        }
                        if (hackerHandler != null) hackerHandler.onTouch(e);
                        return true;
                }
                return false;
            }
        });

        applyBitmap();
        wm.addView(container, params);
        showBubble("Hi! I'm " + prefs.getPetName() + " 💙");
        handler.post(tick);
        handler.postDelayed(messageTick, 6000);

        // Initialize hacker mode handler after petView is laid out
        hackerHandler = new HackerModeHandler(petView, this);
    }

    private void refreshPet() {
        if (petView == null || container == null) return;
        int size = prefs.sizePx(this);
        FrameLayout.LayoutParams ivLp = (FrameLayout.LayoutParams) petView.getLayoutParams();
        ivLp.width = size;
        ivLp.height = size;
        petView.setLayoutParams(ivLp);
        applyBitmap();
        clampPosition();
        params.x = (int) posX;
        params.y = (int) posY;
        try { wm.updateViewLayout(container, params); } catch (Exception ignored) {}
    }

    private void applyBitmap() {
        if (petView == null) return;
        int size = prefs.sizePx(this);
        Bitmap bmp = PetRenderer.render(this, prefs.getPetType(), prefs.getCustomPath(), size, frame);
        petView.setImageBitmap(bmp);
    }

    private void movePet() {
        float speed = prefs.speedPx(this);
        float mag = (float) Math.sqrt(velX * velX + velY * velY);
        if (mag < 0.01f) { velX = speed; velY = speed * 0.5f; mag = (float) Math.sqrt(velX * velX + velY * velY); }
        velX = (velX / mag) * speed;
        velY = (velY / mag) * speed;

        if (random.nextInt(120) == 0) {
            velX += (random.nextFloat() - 0.5f) * speed;
            velY += (random.nextFloat() - 0.5f) * speed;
        }

        posX += velX;
        posY += velY;

        int size = prefs.sizePx(this);
        boolean bounced = false;
        if (posX < 0) { posX = 0; velX = Math.abs(velX); bounced = true; }
        if (posY < dp(40)) { posY = dp(40); velY = Math.abs(velY); bounced = true; }
        if (posX > screenW - size) { posX = screenW - size; velX = -Math.abs(velX); bounced = true; }
        if (posY > screenH - size - dp(40)) { posY = screenH - size - dp(40); velY = -Math.abs(velY); bounced = true; }
        if (bounced && random.nextInt(4) == 0) hop();

        params.x = (int) posX;
        params.y = (int) posY;
        try { wm.updateViewLayout(container, params); } catch (Exception ignored) {}
    }

    private void clampPosition() {
        int size = prefs.sizePx(this);
        if (posX < -size / 3f) posX = -size / 3f;
        if (posY < 0) posY = 0;
        if (posX > screenW - size / 2f) posX = screenW - size / 2f;
        if (posY > screenH - size / 2f) posY = screenH - size / 2f;
    }

    private void onPetTap() {
        hop();
        showBubble(randomMessage());
        velX = (random.nextBoolean() ? 1 : -1) * prefs.speedPx(this) * 2.2f;
        velY = -prefs.speedPx(this) * 1.5f;
    }

    private void hop() {
        if (petView == null) return;
        petView.animate().cancel();
        petView.animate().scaleX(1.15f).scaleY(0.85f).setDuration(80).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (petView == null) return;
                petView.animate().scaleX(0.95f).scaleY(1.08f).translationY(-dp(18)).setDuration(120).setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (petView == null) return;
                            petView.animate().scaleX(1f).scaleY(1f).translationY(0).setDuration(160).setInterpolator(new android.view.animation.OvershootInterpolator()).start();
                        }
                    }).start();
            }
        }).start();
    }

    private void showBubble(String msg) {
        if (bubble == null) return;
        bubble.setText(msg);
        bubble.setAlpha(0f);
        bubble.setVisibility(View.VISIBLE);
        bubble.animate().cancel();
        bubble.animate().alpha(1f).setDuration(150).start();
        handler.removeCallbacks(hideBubble);
        handler.postDelayed(hideBubble, 2600);
    }

    private final Runnable hideBubble = new Runnable() {
        @Override
        public void run() {
            if (bubble != null) bubble.animate().alpha(0f).setDuration(200).withEndAction(new Runnable() {
                @Override
                public void run() { if (bubble != null) bubble.setVisibility(View.GONE); }
            }).start();
        }
    };

    private String randomMessage() {
        String name = prefs.getPetName();
        String[] pool = new String[] {
            "Hi! I'm " + name + "!",
            "Boop!",
            "You got this! 💪",
            "Drink some water~",
            "*happy wiggle*",
            "Let's take a break.",
            "Hehe, caught me!",
            "I'm guarding your screen.",
            "Tap me again!",
            "✨ " + name + " is here ✨",
            "So cozy here.",
            "Zzz... oh! Hi!"
        };
        return pool[random.nextInt(pool.length)];
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, getString(R.string.pet_channel), NotificationManager.IMPORTANCE_LOW);
            ch.setDescription(getString(R.string.pet_channel_desc));
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));

        Intent stopIntent = new Intent(this, PetOverlayService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b = new Notification.Builder(this, CHANNEL_ID);
        } else {
            b = new Notification.Builder(this);
        }
        b.setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.pet_running))
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setContentIntent(pi)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, getString(R.string.stop_pet), stopPi).build());
        return b.build();
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (container != null) {
            try { wm.removeView(container); } catch (Exception ignored) {}
            container = null;
            petView = null;
            bubble = null;
        }
        prefs.setRunning(false);
        if (hackerHandler != null) hackerHandler = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
