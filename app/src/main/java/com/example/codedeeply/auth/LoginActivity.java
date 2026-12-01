package com.example.codedeeply.auth;

import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;
import androidx.core.content.ContextCompat;

import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private FirebaseAuth auth;
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private MaterialButton googleButton;
    private MaterialButton githubButton;
    private TextView registerTextView;
    private TextView forgotPasswordTextView;
    private LinearProgressIndicator progressIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        initializeViews();
        setupClickListeners();
        resumePendingGithubSignIn();
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        loginButton = findViewById(R.id.btnLogin);
        googleButton = findViewById(R.id.btnGoogleSignIn);
        githubButton = findViewById(R.id.btnGithubSignIn);
        registerTextView = findViewById(R.id.tvRegister);
        forgotPasswordTextView = findViewById(R.id.tvForgotPassword);
        progressIndicator = findViewById(R.id.progressIndicator);
        progressIndicator.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());
        googleButton.setOnClickListener(v -> beginGoogleSignIn());
        githubButton.setOnClickListener(v -> beginGithubSignIn());
        registerTextView.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, RegisterActivity.class)));
        forgotPasswordTextView.setOnClickListener(v -> sendPasswordResetEmail());
    }

    private void beginGoogleSignIn() {
        int clientIdResource = getResources().getIdentifier(
                "default_web_client_id", "string", getPackageName());
        if (clientIdResource == 0) {
            showMessage(getString(R.string.google_sign_in_setup_required));
            return;
        }

        String webClientId = getString(clientIdResource).trim();
        if (webClientId.isEmpty() || webClientId.contains("YOUR_WEB_CLIENT_ID")) {
            showMessage(getString(R.string.google_sign_in_setup_required));
            return;
        }

        setLoading(true);
        try {
            GetSignInWithGoogleOption googleSignInOption =
                    new GetSignInWithGoogleOption.Builder(webClientId).build();
            GetCredentialRequest request = new GetCredentialRequest.Builder()
                    .addCredentialOption(googleSignInOption)
                    .build();

            CredentialManager credentialManager = CredentialManager.create(getApplicationContext());
            credentialManager.getCredentialAsync(this, request, new CancellationSignal(),
                    ContextCompat.getMainExecutor(this),
                    new CredentialManagerCallback<androidx.credentials.GetCredentialResponse,
                            GetCredentialException>() {
                        @Override
                        public void onResult(androidx.credentials.GetCredentialResponse response) {
                            handleGoogleCredential(response.getCredential());
                        }

                        @Override
                        public void onError(GetCredentialException error) {
                            setLoading(false);
                            if (error instanceof androidx.credentials.exceptions.GetCredentialCancellationException) return;
                            if (error instanceof NoCredentialException) {
                                showMessage(getString(R.string.google_sign_in_no_account));
                                return;
                            }
                            Log.w(TAG, "Google credential selection failed", error);
                            showMessage(getString(R.string.google_sign_in_failed));
                        }
                    });
        } catch (RuntimeException error) {
            setLoading(false);
            Log.w(TAG, "Could not start Google sign-in", error);
            showMessage(getString(R.string.google_sign_in_failed));
        }
    }

    private void handleGoogleCredential(Credential credential) {
        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                .equals(credential.getType())) {
            setLoading(false);
            showMessage(getString(R.string.google_sign_in_failed));
            return;
        }

        try {
            GoogleIdTokenCredential googleCredential =
                    GoogleIdTokenCredential.createFrom(((CustomCredential) credential).getData());
            auth.signInWithCredential(GoogleAuthProvider.getCredential(googleCredential.getIdToken(), null))
                    .addOnCompleteListener(this, task -> handleAuthResult(task.isSuccessful()
                            ? task.getResult() : null, task.getException()));
        } catch (Exception error) {
            setLoading(false);
            Log.w(TAG, "Could not read Google ID token", error);
            showMessage(getString(R.string.google_sign_in_failed));
        }
    }

    private void beginGithubSignIn() {
        setLoading(true);
        OAuthProvider.Builder provider = OAuthProvider.newBuilder("github.com");
        auth.startActivityForSignInWithProvider(this, provider.build())
                .addOnCompleteListener(this, task -> handleAuthResult(task.isSuccessful()
                        ? task.getResult() : null, task.getException()));
    }

    private void resumePendingGithubSignIn() {
        com.google.android.gms.tasks.Task<AuthResult> pendingResult = auth.getPendingAuthResult();
        if (pendingResult == null) return;
        setLoading(true);
        pendingResult.addOnCompleteListener(this, task -> handleAuthResult(task.isSuccessful()
                ? task.getResult() : null, task.getException()));
    }

    private void handleAuthResult(AuthResult result, Exception error) {
        setLoading(false);
        if (result != null && result.getUser() != null) {
            completeSignIn(result.getUser());
            return;
        }
        Log.w(TAG, "Authentication provider sign-in failed", error);
        showMessage(getAuthError(error));
    }

    private void completeSignIn(FirebaseUser user) {
        saveProfileIfMissing(user);
        AppNavigator.openAuthenticatedHome(this, user.getDisplayName());
    }

    private void saveProfileIfMissing(FirebaseUser user) {
        DocumentReference profile = FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid());
        profile.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) return;

            Map<String, Object> data = new HashMap<>();
            String name = user.getDisplayName();
            if (TextUtils.isEmpty(name)) {
                if (!TextUtils.isEmpty(user.getEmail())) {
                    name = user.getEmail().split("@", 2)[0];
                } else {
                    name = getString(R.string.default_user_name);
                }
            }
            data.put("name", name.length() > 100 ? name.substring(0, 100) : name);
            if (!TextUtils.isEmpty(user.getEmail())) data.put("email", user.getEmail());
            if (!TextUtils.isEmpty(user.getPhoneNumber())) {
                data.put("phoneNumber", user.getPhoneNumber());
            }
            data.put("createdAt", FieldValue.serverTimestamp());
            data.put("progress", new HashMap<String, Object>());
            profile.set(data).addOnFailureListener(error ->
                    Log.w(TAG, "Could not create the Firebase user profile", error));
        }).addOnFailureListener(error ->
                Log.w(TAG, "Could not check whether the Firebase profile exists", error));
    }

    private void attemptLogin() {
        String email = emailEditText.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
        String password = passwordEditText.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email address");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            return;
        }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, task ->
                handleAuthResult(task.isSuccessful() ? task.getResult() : null, task.getException()));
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
        auth.sendPasswordResetEmail(email.toLowerCase(java.util.Locale.ROOT)).addOnCompleteListener(task -> {
            forgotPasswordTextView.setEnabled(true);
            if (task.isSuccessful()) {
                showMessage(getString(R.string.password_reset_sent));
            } else {
                showMessage(getString(R.string.password_reset_failed));
            }
        });
    }

    private void setLoading(boolean loading) {
        progressIndicator.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!loading);
        googleButton.setEnabled(!loading);
        githubButton.setEnabled(!loading);
        registerTextView.setEnabled(!loading);
        forgotPasswordTextView.setEnabled(!loading);
        loginButton.setText(loading ? R.string.signing_in : R.string.login);
    }

    private String getAuthError(Exception error) {
        if (error == null) return getString(R.string.auth_generic_error);
        if (error instanceof FirebaseAuthInvalidUserException) {
            return getString(R.string.auth_user_missing);
        }
        if (error instanceof FirebaseAuthInvalidCredentialsException) {
            return getString(R.string.auth_invalid_credentials);
        }
        if (error instanceof FirebaseAuthUserCollisionException) {
            return getString(R.string.auth_account_exists);
        }
        if (error instanceof FirebaseTooManyRequestsException) {
            return getString(R.string.auth_rate_limited);
        }
        String detail = error.getLocalizedMessage();
        return TextUtils.isEmpty(detail) ? getString(R.string.auth_generic_error) : detail;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
