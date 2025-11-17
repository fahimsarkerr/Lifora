package com.sarker.lifora.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.sarker.lifora.R;
import com.sarker.lifora.utils.StepCounterManager;
import com.sarker.lifora.utils.TimerManager;

public class HealthFragment extends Fragment {

    private TimerManager timerManager;
    private StepCounterManager stepCounterManager;
    private static final int PERMISSION_REQUEST_CODE = 1001;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_health, container, false);

        // Timer UI
        TextView timerText = view.findViewById(R.id.timerText);
        TextView timerText2 = view.findViewById(R.id.timerText2);
        CircularProgressIndicator progressCircle = view.findViewById(R.id.progressCircle);
        ImageView btnReset = view.findViewById(R.id.btnReset);

        // Initialize TimerManager
        timerManager = new TimerManager(getContext(), timerText, timerText2, progressCircle, btnReset);

        // Step Counter UI
        TextView stepCountText = view.findViewById(R.id.stepCountText);
        LinearProgressIndicator stepProgress = view.findViewById(R.id.stepProgress);

        // Initialize StepCounterManager
        stepCounterManager = new StepCounterManager(getContext(), stepCountText, stepProgress);

        // Permissions check for activity recognition
        checkPermissions();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (stepCounterManager != null) stepCounterManager.registerListener();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (stepCounterManager != null) stepCounterManager.unregisterListener();
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION, Manifest.permission.BODY_SENSORS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }
}
