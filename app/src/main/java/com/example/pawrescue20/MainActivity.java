package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    EditText name, pass;
    Button login, signup;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        name = findViewById(R.id.name);
        pass = findViewById(R.id.pass);
        login = findViewById(R.id.login);
        signup = findViewById(R.id.signup);

        dbHelper = new DatabaseHelper(this);

        login.setOnClickListener(v -> {
            String user = name.getText().toString().trim();
            String password = pass.getText().toString().trim();

            if (user.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean valid = dbHelper.checkUser(user, password);
            if (valid) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(MainActivity.this, dashboard.class);
                i.putExtra("USERNAME", user); // ✅ Pass username to next screen
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "No account found. Please Sign Up!", Toast.LENGTH_SHORT).show();
            }
        });

        signup.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, register.class)));
    }
}
