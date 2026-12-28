package com.dangquynhnhi.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_about);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        float density = getResources().getDisplayMetrics().density;

        View ivAvatar = findViewById(R.id.ivAvatar);
        ivAvatar.setAlpha(0f);
        ivAvatar.setScaleX(0.6f);
        ivAvatar.setScaleY(0.6f);
        ivAvatar.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.25f))
                .start();

        View[] slideViews = {
                findViewById(R.id.tvName),
                findViewById(R.id.tvMssvBadge),
                findViewById(R.id.tvRole),
                findViewById(R.id.cardInfo),
                findViewById(R.id.cardBio),
                findViewById(R.id.btnBack)
        };

        for (int i = 0; i < slideViews.length; i++) {
            View view = slideViews[i];
            view.setAlpha(0f);
            view.setTranslationY(24f * density);
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(100L + i * 70L)
                    .setDuration(400)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }
}
