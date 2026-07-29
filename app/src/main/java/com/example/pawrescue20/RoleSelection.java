package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class RoleSelection extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        Button btnUser = findViewById(R.id.btnUserLogin);
        Button btnAdmin = findViewById(R.id.btnAdminLogin);

        btnUser.setOnClickListener(v ->
                startActivity(new Intent(RoleSelection.this, MainActivity.class)));

        btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(RoleSelection.this, AdminLogin.class)));
    }
}
