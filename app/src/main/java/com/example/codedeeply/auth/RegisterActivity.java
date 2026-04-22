package com.example.codedeeply.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.home.HomeActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText nameEditText, emailEditText, passwordEditText;
    private Button registerButton;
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

        progressIndicator.setVisibility(android.view.View.GONE);
    }

    private void setupClickListeners() {
        registerButton.setOnClickListener(v -> attemptRegistration());
    }

    private void attemptRegistration() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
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

        return isValid;
    }

    private void createUserProfile(String name, String email, String userId) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("createdAt", com.google.firebase.Timestamp.now());
        user.put("progress", new HashMap<>());

        db.collection("users").document(userId)
            .set(user)
            .addOnSuccessListener(aVoid -> {
                showLoading(false);
                navigateToHome();
            })
            .addOnFailureListener(e -> {
                showLoading(false);
                Toast.makeText(this, "Profile creation failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            });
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

    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
