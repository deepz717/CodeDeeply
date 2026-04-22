// DSA/BaseDsaActivity.java
package com.example.codedeeply.dsa;

import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.dsa.data.DsaDataRepository;

public abstract class BaseDsaActivity extends AppCompatActivity {
    protected DsaDataRepository dataRepository;

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataRepository = DsaDataRepository.getInstance();
    }

    protected void showLoading(boolean show) {
        // Common loading indicator logic
    }

    protected void showError(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }
}
