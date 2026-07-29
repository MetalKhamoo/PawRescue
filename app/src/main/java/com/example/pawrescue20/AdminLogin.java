package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

public class AdminLogin extends AppCompatActivity {

    private static final String ADMIN_USER = "Pratham";
    private static final String ADMIN_PASS = "12345";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        EditText user = findViewById(R.id.etAdminUser);
        EditText pass = findViewById(R.id.etAdminPass);
        Button login = findViewById(R.id.btnAdminLogin);

        login.setOnClickListener(v -> {
            String u = user.getText().toString().trim();
            String p = pass.getText().toString().trim();

            if (u.equals(ADMIN_USER) && p.equals(ADMIN_PASS)) {
                Toast.makeText(this, "Welcome Admin!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AdminLogin.this, AdminDashboard.class));
            } else {
                user.setError("Invalid Username or Password");
                user.requestFocus();
            }
        });
    }
}
