package com.sarker.lifora;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.sarker.lifora.fragment.ClockFragment;
import com.sarker.lifora.fragment.HealthFragment;
import com.sarker.lifora.fragment.HomeFragment;

public class MainActivity extends AppCompatActivity
        implements ClockFragment.ClockFragmentListener {

    ImageView imageSetting, imageClock, imageHome, imageHealth;
    View bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageSetting = findViewById(R.id.imageSetting);
        imageClock = findViewById(R.id.imageClock);
        imageHome = findViewById(R.id.imageHome);
        imageHealth = findViewById(R.id.imageHealth);

        SettingOption();

        // Default Fragment (Home)
        loadFragment(new HomeFragment(), R.anim.slide_in_bottom);
        selectNavItem(imageHome);

        imageClock.setOnClickListener(v -> {
            loadFragment(new ClockFragment(), R.anim.slide_in_left_bottom);
            selectNavItem(imageClock);
        });

        imageHome.setOnClickListener(v -> {
            loadFragment(new HomeFragment(), R.anim.slide_in_bottom);
            selectNavItem(imageHome);
        });

        imageHealth.setOnClickListener(v -> {
            loadFragment(new HealthFragment(), R.anim.slide_in_right_bottom);
            selectNavItem(imageHealth);
        });
    }

    // ClockFragment callbacks
    @Override
    public void hideBottomNavForClock() {
        if (bottomNav != null) {
            bottomNav.setVisibility(View.GONE);
            hideSystemUI();
        }
    }

    @Override
    public void showDefaultBottomNav() {
        if (bottomNav != null) {
            bottomNav.setVisibility(View.VISIBLE);
            showSystemUI();

            // Optional: restore default fragment (Home)
            loadFragment(new HomeFragment(), R.anim.slide_in_bottom);
            selectNavItem(imageHome);
        }
    }

    // Bubble animation for settings
    public void SettingOption() {
        imageSetting.setOnClickListener(v -> {
            ObjectAnimator bubble = ObjectAnimator.ofPropertyValuesHolder(
                    imageSetting,
                    PropertyValuesHolder.ofFloat("scaleX", 0.8f, 1.3f, 1.0f),
                    PropertyValuesHolder.ofFloat("scaleY", 0.8f, 1.3f, 1.0f)
            );
            bubble.setDuration(250);
            bubble.start();

            View waterView = new View(this);
            waterView.setBackground(ContextCompat.getDrawable(this, R.drawable.circle_fill_bg));
            int size = 200;
            android.widget.FrameLayout.LayoutParams params = new android.widget.FrameLayout.LayoutParams(size, size);
            addContentView(waterView, params);

            float centerX = v.getX() + v.getWidth() / 2 - size / 2;
            float centerY = v.getY() + v.getHeight() / 2 - size / 2;
            waterView.setX(centerX);
            waterView.setY(centerY);

            ObjectAnimator scaleX = ObjectAnimator.ofFloat(waterView, "scaleX", 1f, 30f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(waterView, "scaleY", 1f, 30f);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(waterView, "alpha", 1f, 0f);

            scaleX.setDuration(1000);
            scaleY.setDuration(1000);
            alpha.setDuration(1000);

            scaleX.start();
            scaleY.start();
            alpha.start();

            alpha.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    ((android.view.ViewGroup) waterView.getParent()).removeView(waterView);
                }
            });

            startActivity(new android.content.Intent(MainActivity.this, SettingActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    // Nav select animation
    private void selectNavItem(ImageView selected) {
        imageClock.setBackground(null);
        imageHome.setBackground(null);
        imageHealth.setBackground(null);

        selected.setBackground(ContextCompat.getDrawable(this, R.drawable.nav_item_bg));

        ObjectAnimator bubble = ObjectAnimator.ofPropertyValuesHolder(
                selected,
                PropertyValuesHolder.ofFloat("scaleX", 0.8f, 1.2f, 1.0f),
                PropertyValuesHolder.ofFloat("scaleY", 0.8f, 1.2f, 1.0f)
        );
        bubble.setDuration(300);
        bubble.start();
    }

    // Load Fragment with animation
    private void loadFragment(Fragment fragment, int animRes) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(animRes, 0);
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }

    private void showSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
    }
}
