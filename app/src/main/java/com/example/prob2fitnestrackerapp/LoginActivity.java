package com.example.prob2fitnestrackerapp;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.example.prob2fitnestrackerapp.R;

public class LoginActivity extends AppCompatActivity {

    private LottieAnimationView characterAnimation;
    private TextInputEditText emailInput, passwordInput;
    private TextInputLayout emailContainer, passwordContainer;
    private MaterialButton loginButton;

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupCharacterAnimations();
        setupLoginButton();
    }

    private void initViews() {
        characterAnimation = findViewById(R.id.characterAnimation);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        emailContainer = findViewById(R.id.emailContainer);
        passwordContainer = findViewById(R.id.passwordContainer);
        loginButton = findViewById(R.id.loginButton);
    }

    private void setupCharacterAnimations() {
        // Email field focus - character looks at email
        emailInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterLookAt();
            } else {
                characterIdle();
            }
        });

        // Email typing animation
        emailInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Subtle head bob while typing
                animateCharacterScale();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Password field focus - character closes eyes
        passwordInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterCloseEyes();
            } else {
                characterIdle();
            }
        });

        // Password visibility toggle
        passwordContainer.setEndIconOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                characterPeek();
            } else {
                characterCloseEyes();
            }
        });
    }

    private void characterLookAt() {
        characterAnimation.setAnimation(R.raw.cursorfollowseyes);
        characterAnimation.playAnimation();
    }

    private void characterCloseEyes() {
        characterAnimation.setAnimation(R.raw.sleep);
        characterAnimation.playAnimation();
    }

    private void characterPeek() {
        // Play peek animation partially
        characterAnimation.setAnimation(R.raw.digitalmarketing);
        characterAnimation.setMinAndMaxProgress(0.5f, 0.7f);
        characterAnimation.playAnimation();
    }

    private void characterIdle() {
        characterAnimation.setAnimation(R.raw.idle);
        characterAnimation.loop(true);
        characterAnimation.playAnimation();
    }

    private void animateCharacterScale() {
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(1.0f, 1.05f, 1.0f);
        scaleAnimator.setDuration(200);
        scaleAnimator.addUpdateListener(animation -> {
            float scale = (float) animation.getAnimatedValue();
            characterAnimation.setScaleX(scale);
            characterAnimation.setScaleY(scale);
        });
        scaleAnimator.start();
    }

    private void setupLoginButton() {
        loginButton.setOnClickListener(v -> {
            if (validateInputs()) {
                characterPushAnimation();
            }
        });
    }

    private boolean validateInputs() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty()) {
            emailContainer.setError("Email required");
            return false;
        }
        if (password.isEmpty()) {
            passwordContainer.setError("Password required");
            return false;
        }

        emailContainer.setError(null);
        passwordContainer.setError(null);

        // Character smiles when valid
        characterSmile();
        return true;
    }

    private void characterSmile() {
        characterAnimation.setAnimation(R.raw.idle);
        characterAnimation.setSpeed(1.5f);
        characterAnimation.playAnimation();
    }

    private void characterPushAnimation() {
        characterAnimation.setAnimation(R.raw.click);
        characterAnimation.addAnimatorUpdateListener(animation -> {
            if (animation.getAnimatedFraction() == 1.0f) {
                transitionToMainApp();
            }
        });
        characterAnimation.playAnimation();
    }

//    private void transitionToMainApp() {
//        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
//        startActivity(intent);
//        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
//        finish();
//    }

    private void transitionToMainApp() {
        // ✅ Use view's postDelayed - no Handler needed
        loginButton.postDelayed(() -> {
            Intent intent = new Intent(LoginActivity.this, FitnessmainActivity.class);
            startActivity(intent);
            overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right
            );
            finish();
        }, 300);
    }
}
