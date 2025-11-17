package com.sarker.lifora.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.sarker.lifora.R;

import java.util.Locale;

public class TimerManager {

    private TextView timerText, timerText2;
    private CircularProgressIndicator progressCircle;
    private ImageView btnReset;

    private Handler handler = new Handler();
    private boolean isRunning = false;
    private long startTimeMillis = 0L;

    private static final String PREFS = "TimerPrefs";
    private static final int SECONDS_IN_DAY = 86400;
    private Context context;

    public TimerManager(Context context, TextView timerText, TextView timerText2,
                        CircularProgressIndicator progressCircle, ImageView btnReset) {
        this.context = context;
        this.timerText = timerText;
        this.timerText2 = timerText2;
        this.progressCircle = progressCircle;
        this.btnReset = btnReset;

        loadTimerState();
        updateButtonIcon();
        startTimerLoop();

        // btnReset click listener
        if(this.btnReset != null) {
            this.btnReset.setOnClickListener(v -> {
                if (!isRunning) startTimer();
                else confirmReset();
            });
        }
    }

    public void startTimer() {
        isRunning = true;
        if (startTimeMillis == 0L) startTimeMillis = System.currentTimeMillis();
        saveTimerState();
        updateButtonIcon();
    }

    public void resetTimer() {
        isRunning = false;
        startTimeMillis = 0L;
        if(timerText != null) timerText.setText("00:00:00");
        if(timerText2 != null) timerText2.setText("0 Year 0 Day");
        if(progressCircle != null) progressCircle.setProgressCompat(0, true);
        saveTimerState();
        updateButtonIcon();
    }

    // ✅ New confirmReset() method
    private void confirmReset() {
        if(context == null) return;
        new AlertDialog.Builder(context)
                .setTitle("Reset Timer")
                .setMessage("Do you want to stop and reset the timer?")
                .setPositiveButton("Yes", (dialog, which) -> resetTimer())
                .setNegativeButton("No", null)
                .show();
    }

    public boolean isRunning() {
        return isRunning;
    }

    private void startTimerLoop() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    long elapsedSeconds = (System.currentTimeMillis() - startTimeMillis) / 1000;
                    updateTimerText(elapsedSeconds);

                    if(progressCircle != null) {
                        progressCircle.setMax(SECONDS_IN_DAY);
                        progressCircle.setProgressCompat((int)(elapsedSeconds % SECONDS_IN_DAY), true);
                    }
                }
                handler.postDelayed(this, 1000);
            }
        });
    }

    private void updateTimerText(long seconds) {
        long totalDays = seconds / SECONDS_IN_DAY;
        long years = totalDays / 365;
        long days = totalDays % 365;
        long hours = (seconds % SECONDS_IN_DAY) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if(timerText != null)
            timerText.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, secs));
        if(timerText2 != null)
            timerText2.setText(String.format(Locale.getDefault(), "%d Year %d Day", years, days));
    }

    private void updateButtonIcon() {
        if(btnReset == null) return;
        if(isRunning) {
            setButtonIcon(btnReset, R.drawable.ic_reset, 1f);
        } else {
            setButtonIcon(btnReset, R.drawable.ic_start, 0.8f);
        }
    }

    private void setButtonIcon(ImageView btn, @DrawableRes int resId, float alpha) {
        btn.setImageResource(resId);
        btn.setAlpha(alpha);
    }

    private void saveTimerState() {
        if(context == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("isRunning", isRunning)
                .putLong("startTimeMillis", startTimeMillis)
                .apply();
    }

    private void loadTimerState() {
        if(context == null) return;
        var prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        isRunning = prefs.getBoolean("isRunning", false);
        startTimeMillis = prefs.getLong("startTimeMillis", 0L);
    }
}
