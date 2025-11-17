package com.sarker.lifora.fragment;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sarker.lifora.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockFragment extends Fragment {

    public interface ClockFragmentListener {
        void showDefaultBottomNav();
        void hideBottomNavForClock();
    }

    private ClockFragmentListener listener;
    private TextView clockText;
    private Handler handler = new Handler();
    private boolean isClockFullScreen = true;
    private boolean isLandscape = false;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ClockFragmentListener) {
            listener = (ClockFragmentListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement ClockFragmentListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_clock, container, false);
        clockText = rootView.findViewById(R.id.clock_text);

        startClock();

        // Initially hide bottom nav for ClockFragment
        rootView.post(() -> {
            if (listener != null) listener.hideBottomNavForClock();
        });

        // Tap: toggle bottom nav or fullscreen + orientation
        rootView.setOnClickListener(v -> {
            toggleBottomNav();
            toggleOrientation();
        });

        return rootView;
    }

    private void startClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
                clockText.setText(sdf.format(new Date()));
                handler.postDelayed(this, 1000);
            }
        });
    }

    private void toggleBottomNav() {
        if (listener != null) {
            if (isClockFullScreen) {
                listener.showDefaultBottomNav();
            } else {
                listener.hideBottomNavForClock();
            }
            isClockFullScreen = !isClockFullScreen;
        }
    }

    private void toggleOrientation() {
        if (getActivity() != null) {
            if (isLandscape) {
                getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                isLandscape = false;
            } else {
                getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
                isLandscape = true;
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
