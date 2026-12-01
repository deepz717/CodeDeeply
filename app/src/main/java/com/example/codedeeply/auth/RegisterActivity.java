package com.example.codedeeply.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.home.HomeActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText nameEditText, emailEditText, passwordEditText;
    private Button registerButton;
    private CheckBox termsCheckBox;
    private TextView passwordStrengthView, termsLabelView, termsErrorView;
    private LinearProgressIndicator progressIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        nameEditText = findViewById(R.id.etName);
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        registerButton = findViewById(R.id.btnRegister);
        progressIndicator = findViewById(R.id.progressIndicator);
        termsCheckBox = findViewById(R.id.cbTerms);
        termsLabelView = findViewById(R.id.tvTermsLabel);
        termsErrorView = findViewById(R.id.tvTermsError);
        passwordStrengthView = findViewById(R.id.tvPasswordStrength);

        progressIndicator.setVisibility(android.view.View.GONE);
        termsErrorView.setVisibility(android.view.View.GONE);
        passwordEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        updatePasswordStrength("");
    }

    private void setupClickListeners() {
        registerButton.setOnClickListener(v -> attemptRegistration());
        termsLabelView.setOnClickListener(v -> termsCheckBox.setChecked(!termsCheckBox.isChecked()));
        termsCheckBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                termsErrorView.setVisibility(isChecked ? android.view.View.GONE : android.view.View.VISIBLE));
    }

    private void updatePasswordStrength(String password) {
        if (TextUtils.isEmpty(password)) {
            passwordStrengthView.setText("Not set");
            passwordStrengthView.setTextColor(getColor(R.color.text_secondary));
            return;
        }
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;

        if (password.length() < 6 || score <= 2) {
            passwordStrengthView.setText("Weak");
            passwordStrengthView.setTextColor(android.graphics.Color.parseColor("#B3261E"));
        } else if (score <= 4) {
            passwordStrengthView.setText("Fair");
            passwordStrengthView.setTextColor(android.graphics.Color.parseColor("#9A6700"));
        } else {
            passwordStrengthView.setText("Strong");
            passwordStrengthView.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
        }
    }

    private void attemptRegistration() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
        String password = passwordEditText.getText().toString().trim();

        if (!validateInputs(name, email, password)) {
            return;
        }

        showLoading(true);

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    // Create user profile in Firestore
                    createUserProfile(name, email, task.getResult().getUser().getUid());
                } else {
                    showLoading(false);
                    handleRegistrationError(task.getException());
                }
            });
    }

    private boolean validateInputs(String name, String email, String password) {
        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Name is required");
            isValid = false;
        } else if (name.length() < 2) {
            nameEditText.setError("Name must be at least 2 characters");
            isValid = false;
        } else {
            nameEditText.setError(null);
        }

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

        boolean acceptedTerms = termsCheckBox.isChecked();
        termsErrorView.setVisibility(acceptedTerms ? android.view.View.GONE : android.view.View.VISIBLE);
        if (!acceptedTerms) isValid = false;

        return isValid;
    }

    private void createUserProfile(String name, String email, String userId) {
        // Firebase Authentication is the source of truth for account creation. Keep the
        // name there too so the app remains usable if optional Firestore profile sync is
        // unavailable or takes a long time.
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser != null) {
            UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();
            firebaseUser.updateProfile(profile).addOnFailureListener(error ->
                Log.w("RegisterActivity", "Could not update the auth display name", error));
        }

        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("createdAt", com.google.firebase.Timestamp.now());
        user.put("progress", new HashMap<>());

        db.collection("users").document(userId)
            .set(user)
            .addOnFailureListener(e -> {
                Log.w("RegisterActivity", "Account was created but profile sync failed", e);
                Toast.makeText(getApplicationContext(),
                    "Account created, but profile sync failed. Check Firebase Firestore setup.",
                    Toast.LENGTH_LONG).show();
            });

        // Do not hold the new account behind a Firestore write. The user can start
        // learning immediately; Home falls back to the Firebase Auth display name.
        showLoading(false);
        navigateToHome(name);
    }

    private void handleRegistrationError(Exception exception) {
        String errorMessage;

        if (exception == null) {
            errorMessage = "Registration failed. Please try again.";
        } else if (exception instanceof FirebaseAuthUserCollisionException) {
            errorMessage = "This email is already registered. Please login instead.";
        } else if (exception instanceof FirebaseAuthWeakPasswordException) {
            errorMessage = "Password is too weak. Use at least 6 characters with mix of letters and numbers.";
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            errorMessage = "Invalid email format. Please enter a valid email.";
        } else {
            errorMessage = "Registration failed: " + exception.getLocalizedMessage();
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressIndicator.setVisibility(android.view.View.VISIBLE);
            registerButton.setEnabled(false);
            registerButton.setText("Creating account...");
        } else {
            progressIndicator.setVisibility(android.view.View.GONE);
            registerButton.setEnabled(true);
            registerButton.setText("Create Account");
        }
    }

    private void navigateToHome(String displayName) {
        AppNavigator.openAuthenticatedHome(this, displayName);
    }
}
