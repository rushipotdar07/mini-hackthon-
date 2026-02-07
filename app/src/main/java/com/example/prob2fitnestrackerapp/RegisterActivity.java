package com.example.prob2fitnestrackerapp;


import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private LottieAnimationView characterAnimation;
    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    private TextInputLayout nameContainer, emailContainer, passwordContainer, confirmPasswordContainer;
    private MaterialButton registerButton;
    private TextView loginLink;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupCharacterAnimations();
        setupRegisterButton();
        setupLoginLink();
    }

    private void initViews() {
        characterAnimation = findViewById(R.id.characterAnimation);
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        nameContainer = findViewById(R.id.nameContainer);
        emailContainer = findViewById(R.id.emailContainer);
        passwordContainer = findViewById(R.id.passwordContainer);
        confirmPasswordContainer = findViewById(R.id.confirmPasswordContainer);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);
    }

    private void setupCharacterAnimations() {
        // Name field - character waves hello
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterWave();
            } else {
                characterIdle();
            }
        });

        // Name typing animation
        nameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                animateCharacterNod();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Email field - character looks at email
        emailInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterLookAt("email");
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
                animateCharacterScale();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Validate email in real-time
                String email = s.toString().trim();
                if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    emailContainer.setError("Invalid email format");
                } else {
                    emailContainer.setError(null);
                }
            }
        });

        // Password field - character closes eyes
        passwordInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterCloseEyes();
            } else {
                characterIdle();
            }
        });

        // Confirm Password field - character closes eyes
        confirmPasswordInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                characterCloseEyes();
            } else {
                characterIdle();
            }
        });

        // Password visibility toggles
        passwordContainer.setEndIconOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible && passwordInput.hasFocus()) {
                characterPeek();
            } else if (passwordInput.hasFocus()) {
                characterCloseEyes();
            }
        });

        confirmPasswordContainer.setEndIconOnClickListener(v -> {
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            if (isConfirmPasswordVisible && confirmPasswordInput.hasFocus()) {
                characterPeek();
            } else if (confirmPasswordInput.hasFocus()) {
                characterCloseEyes();
            }
        });

        // Real-time password match validation
        confirmPasswordInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String password = passwordInput.getText().toString();
                String confirmPassword = s.toString();

                if (!confirmPassword.isEmpty() && !password.equals(confirmPassword)) {
                    confirmPasswordContainer.setError("Passwords don't match");
                } else {
                    confirmPasswordContainer.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void characterWave() {
        characterAnimation.setAnimation(R.raw.idle);
        characterAnimation.setSpeed(1.5f);
        characterAnimation.playAnimation();
    }

    private void characterLookAt(String target) {
        characterAnimation.setAnimation(R.raw.cursorfollowseyes);
        characterAnimation.playAnimation();
    }

    private void characterCloseEyes() {
        characterAnimation.setAnimation(R.raw.sleep);
        characterAnimation.playAnimation();
    }

    private void characterPeek() {
        characterAnimation.setAnimation(R.raw.click);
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

    private void animateCharacterNod() {
        ValueAnimator nodAnimator = ValueAnimator.ofFloat(0f, -10f, 0f);
        nodAnimator.setDuration(300);
        nodAnimator.addUpdateListener(animation -> {
            float translationY = (float) animation.getAnimatedValue();
            characterAnimation.setTranslationY(translationY);
        });
        nodAnimator.start();
    }

    private void setupRegisterButton() {
        registerButton.setOnClickListener(v -> {
            if (validateAllInputs()) {
                characterCelebrate();
            }
        });
    }

    private boolean validateAllInputs() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        boolean isValid = true;

        // Validate name
        if (name.isEmpty()) {
            nameContainer.setError("Name is required");
            isValid = false;
        } else if (name.length() < 3) {
            nameContainer.setError("Name must be at least 3 characters");
            isValid = false;
        } else {
            nameContainer.setError(null);
        }

        // Validate email
        if (email.isEmpty()) {
            emailContainer.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailContainer.setError("Invalid email format");
            isValid = false;
        } else {
            emailContainer.setError(null);
        }

        // Validate password
        if (password.isEmpty()) {
            passwordContainer.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordContainer.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            passwordContainer.setError(null);
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            confirmPasswordContainer.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordContainer.setError("Passwords don't match");
            isValid = false;
        } else {
            confirmPasswordContainer.setError(null);
        }

        return isValid;
    }

    private void characterCelebrate() {
        characterAnimation.setAnimation(R.raw.click);

        characterAnimation.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                registerButton.setEnabled(false);
                registerButton.setText("Creating Account...");
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                transitionToMainApp();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                registerButton.setEnabled(true);
                registerButton.setText("Create Account");
            }

            @Override
            public void onAnimationRepeat(Animator animation) {}
        });

        characterAnimation.playAnimation();
    }

    private void transitionToMainApp() {
        Intent intent = new Intent(RegisterActivity.this, FitnessmainActivity.class);
        intent.putExtra("NEW_USER", true); // Flag to show welcome message
        startActivity(intent);
        overridePendingTransition(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
        );
        finish();
    }

    private void setupLoginLink() {
        loginLink.setOnClickListener(v -> {
            // Navigate back to login
            finish();
            overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right
            );
        });
    }
}

