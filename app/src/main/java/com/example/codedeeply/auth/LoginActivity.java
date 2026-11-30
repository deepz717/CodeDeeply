package com.example.codedeeply.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.home.HomeActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerTextView, forgotPasswordTextView;
    private LinearProgressIndicator progressIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        loginButton = findViewById(R.id.btnLogin);
        registerTextView = findViewById(R.id.tvRegister);
        forgotPasswordTextView = findViewById(R.id.tvForgotPassword);
        progressIndicator = findViewById(R.id.progressIndicator);

        // Hide progress indicator initially
        progressIndicator.setVisibility(android.view.View.GONE);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());

        registerTextView.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class))
        );
        forgotPasswordTextView.setOnClickListener(v -> sendPasswordResetEmail());
    }

    private void sendPasswordResetEmail() {
        String email = emailEditText.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Enter your email to reset your password");
            emailEditText.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email address");
            emailEditText.requestFocus();
            return;
        }

        forgotPasswordTextView.setEnabled(false);
        auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            forgotPasswordTextView.setEnabled(true);
            if (task.isSuccessful()) {
                Toast.makeText(this, "If an account exists, a password reset email has been sent.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Could not send reset email. Check your connection and try again.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (!validateInputs(email, password)) {
            return;
        }

        showLoading(true);

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                showLoading(false);

                if (task.isSuccessful()) {
                    // Login successful
                    navigateToHome();
                } else {
                    // Login failed
                    handleLoginError(task.getException());
                }
            });
    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email address");
            isValid = false;
        } else {
            emailEditText.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            passwordEditText.setError(null);
        }

        return isValid;
    }

    private void handleLoginError(Exception exception) {
        String errorMessage;

        if (exception == null) {
            errorMessage = "Login failed. Please try again.";
        } else if (exception instanceof FirebaseAuthInvalidUserException) {
            errorMessage = "No account found with this email. Please register.";
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            errorMessage = "Invalid email or password. Please check your credentials.";
        } else if (exception instanceof FirebaseAuthUserCollisionException) {
            errorMessage = "This account already exists with different credentials.";
        } else {
            errorMessage = "Login failed: " + exception.getLocalizedMessage();
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressIndicator.setVisibility(android.view.View.VISIBLE);
            loginButton.setEnabled(false);
            loginButton.setText("Logging in...");
        } else {
            progressIndicator.setVisibility(android.view.View.GONE);
            loginButton.setEnabled(true);
            loginButton.setText("Login");
        }
    }

    private void navigateToHome() {
        AppNavigator.openAuthenticatedHome(this, null);
    }
}
