package com.example.codedeeply.auth;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.navigation.AppNavigator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && user.isAnonymous()) {
            // Guest sessions are no longer supported. Sign out old anonymous sessions
            // without deleting the Firebase account or any server-side data.
            auth.signOut();
            user = null;
        }

        if (user != null) {
            AppNavigator.openAuthenticatedHome(this,
                    user.getDisplayName());
        } else {
            AppNavigator.openLogin(this);
        }
        finish();
    }
}
