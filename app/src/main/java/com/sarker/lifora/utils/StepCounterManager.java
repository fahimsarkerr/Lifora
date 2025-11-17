package com.sarker.lifora.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.widget.TextView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Calendar;

public class StepCounterManager implements SensorEventListener {

    private TextView stepCountText;
    private LinearProgressIndicator stepProgress;
    private int stepCount = 0;
    private final int STEP_GOAL = 7000;
    private SensorManager sensorManager;
    private Sensor stepSensor;
    private Context context;

    private Handler stepResetHandler = new Handler();

    public StepCounterManager(Context context, TextView stepCountText, LinearProgressIndicator stepProgress) {
        this.context = context;
        this.stepCountText = stepCountText;
        this.stepProgress = stepProgress;

        stepProgress.setMax(STEP_GOAL);
        stepProgress.setProgress(stepCount);

        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if(sensorManager != null) stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        startMidnightResetCheck();
    }

    public void registerListener() {
        if(stepSensor != null) sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
    }

    public void unregisterListener() {
        if(stepSensor != null) sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if(event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            stepCount = (int) event.values[0];
            if(stepCount > STEP_GOAL) stepCount = STEP_GOAL;
            if(stepCountText != null) stepCountText.setText(stepCount + " Steps");
            if(stepProgress != null) stepProgress.setProgress(stepCount, true);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // no-op
    }

    private void startMidnightResetCheck() {
        stepResetHandler.post(new Runnable() {
            @Override
            public void run() {
                Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                int second = calendar.get(Calendar.SECOND);

                if(hour == 0 && minute == 0 && second == 0) resetStepCounter();

                stepResetHandler.postDelayed(this, 1000);
            }
        });
    }

    private void resetStepCounter() {
        stepCount = 0;
        if(stepCountText != null) stepCountText.setText(stepCount + " Steps");
        if(stepProgress != null) stepProgress.setProgress(stepCount, true);
    }
}
