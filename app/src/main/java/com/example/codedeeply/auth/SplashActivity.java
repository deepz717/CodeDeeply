package com.example.codedeeply.auth;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.navigation.AppNavigator;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            AppNavigator.openAuthenticatedHome(this,
                    FirebaseAuth.getInstance().getCurrentUser().getDisplayName());
        } else {
            AppNavigator.openLogin(this);
        }
        finish();
    }
}
