package com.example.codedeeply.auth;

import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.core.content.ContextCompat;

import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.FirebaseException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";
    private static final Pattern E164_PATTERN = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    private FirebaseAuth auth;
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private MaterialButton googleButton;
    private MaterialButton phoneButton;
    private MaterialButton githubButton;
    private TextView registerTextView;
    private TextView forgotPasswordTextView;
    private LinearProgressIndicator progressIndicator;
    private String phoneVerificationId;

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
        phoneButton = findViewById(R.id.btnPhoneSignIn);
        githubButton = findViewById(R.id.btnGithubSignIn);
        registerTextView = findViewById(R.id.tvRegister);
        forgotPasswordTextView = findViewById(R.id.tvForgotPassword);
        progressIndicator = findViewById(R.id.progressIndicator);
        progressIndicator.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());
        googleButton.setOnClickListener(v -> beginGoogleSignIn());
        phoneButton.setOnClickListener(v -> showPhoneEntryDialog());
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
            GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                    .setServerClientId(webClientId)
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build();
            GetCredentialRequest request = new GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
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
                            if (!(error instanceof androidx.credentials.exceptions.GetCredentialCancellationException)) {
                                Log.w(TAG, "Google credential selection failed", error);
                                showMessage(getString(R.string.google_sign_in_failed));
                            }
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

    private void showPhoneEntryDialog() {
        EditText phoneInput = new EditText(this);
        phoneInput.setSingleLine(true);
        phoneInput.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneInput.setHint(getString(R.string.phone_number_hint));
        int horizontalPadding = (int) (20 * getResources().getDisplayMetrics().density);
        phoneInput.setPadding(horizontalPadding, horizontalPadding, horizontalPadding, horizontalPadding);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.phone_sign_in_title)
                .setMessage(R.string.phone_sms_notice)
                .setView(phoneInput)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.send_code, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String phoneNumber = phoneInput.getText().toString()
                            .trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "");
                    if (!E164_PATTERN.matcher(phoneNumber).matches()) {
                        phoneInput.setError(getString(R.string.phone_number_invalid));
                        return;
                    }
                    dialog.dismiss();
                    requestPhoneCode(phoneNumber);
                }));
        dialog.show();
    }

    private void requestPhoneCode(String phoneNumber) {
        setLoading(true);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential credential) {
                        signInWithPhoneCredential(credential, null);
                    }

                    @Override
                    public void onVerificationFailed(FirebaseException error) {
                        setLoading(false);
                        Log.w(TAG, "Phone verification failed", error);
                        if (error instanceof FirebaseTooManyRequestsException) {
                            showMessage(getString(R.string.phone_rate_limited));
                        } else if (error instanceof FirebaseAuthInvalidCredentialsException) {
                            showMessage(getString(R.string.phone_number_invalid));
                        } else {
                            showMessage(getString(R.string.phone_verification_failed));
                        }
                    }

                    @Override
                    public void onCodeSent(String verificationId,
                                           PhoneAuthProvider.ForceResendingToken token) {
                        phoneVerificationId = verificationId;
                        setLoading(false);
                        showOtpDialog(phoneNumber);
                    }
                })
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void showOtpDialog(String phoneNumber) {
        EditText codeInput = new EditText(this);
        codeInput.setSingleLine(true);
        codeInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        codeInput.setHint(getString(R.string.phone_code_hint));
        codeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        int horizontalPadding = (int) (20 * getResources().getDisplayMetrics().density);
        codeInput.setPadding(horizontalPadding, horizontalPadding, horizontalPadding, horizontalPadding);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.phone_code_title)
                .setMessage(getString(R.string.phone_code_sent, phoneNumber))
                .setView(codeInput)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.verify_code, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String code = codeInput.getText().toString().trim();
                    if (code.length() != 6 || phoneVerificationId == null) {
                        codeInput.setError(getString(R.string.phone_code_invalid));
                        return;
                    }
                    PhoneAuthCredential credential =
                            PhoneAuthProvider.getCredential(phoneVerificationId, code);
                    signInWithPhoneCredential(credential, codeInput);
                }));
        dialog.show();
    }

    private void signInWithPhoneCredential(PhoneAuthCredential credential, EditText codeInput) {
        setLoading(true);
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                handleAuthResult(task.getResult(), null);
            } else {
                setLoading(false);
                if (codeInput != null) {
                    codeInput.setError(getString(R.string.phone_code_invalid));
                } else {
                    handleAuthResult(null, task.getException());
                }
            }
        });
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
                } else if (!TextUtils.isEmpty(user.getPhoneNumber())) {
                    name = getString(R.string.phone_user_name);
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
        phoneButton.setEnabled(!loading);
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
