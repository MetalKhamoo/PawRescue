package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class dashboard extends AppCompatActivity {

    Button btnReport, btnLogout;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnReport = findViewById(R.id.btnReport);
        btnLogout = findViewById(R.id.btnLogout);

        username = getIntent().getStringExtra("USERNAME");

        btnReport.setOnClickListener(v -> {
            Intent i = new Intent(dashboard.this, report.class);
            i.putExtra("USERNAME", username); // ✅ Pass username to report
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(dashboard.this, MainActivity.class));
            finish();
        });
    }
}
