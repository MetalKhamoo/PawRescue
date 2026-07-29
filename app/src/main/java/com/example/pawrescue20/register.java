package com.example.pawrescue20;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Random;
import java.util.regex.Pattern;

public class register extends AppCompatActivity {

    EditText name, pass, contact, otpInput;
    Button getOtp, verifyOtp, signup;
    DatabaseHelper dbHelper;
    int generatedOtp = 0;
    boolean otpVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize all views
        name = findViewById(R.id.name);
        pass = findViewById(R.id.pass);
        contact = findViewById(R.id.contact);
        otpInput = findViewById(R.id.Otp);
        getOtp = findViewById(R.id.GetOtp);
        verifyOtp = findViewById(R.id.Verify);
        signup = findViewById(R.id.signup);

        // Database Helper instance
        dbHelper = new DatabaseHelper(this);

        // 🔹 Get OTP button
        getOtp.setOnClickListener(v -> {
            String phone = contact.getText().toString().trim();

            if (!isValidPhone(phone)) {
                contact.setError("Enter a valid 10-digit phone number");
                contact.requestFocus();
                return;
            }

            // Generate 4-digit OTP
            generatedOtp = new Random().nextInt(9000) + 1000;

            // Show OTP in an AlertDialog (for demo purposes)
            new AlertDialog.Builder(this)
                    .setTitle("OTP Generated")
                    .setMessage("Your OTP is: " + generatedOtp)
                    .setPositiveButton("OK", null)
                    .show();
        });

        // 🔹 Verify OTP button
        verifyOtp.setOnClickListener(v -> {
            String enteredOtp = otpInput.getText().toString().trim();

            if (enteredOtp.isEmpty()) {
                otpInput.setError("Please enter the OTP");
                otpInput.requestFocus();
                return;
            }

            if (String.valueOf(generatedOtp).equals(enteredOtp)) {
                otpVerified = true;
                Toast.makeText(this, "OTP Verified Successfully!", Toast.LENGTH_SHORT).show();
            } else {
                otpVerified = false;
                otpInput.setError("Incorrect OTP, please try again");
                otpInput.requestFocus();
                Toast.makeText(this, "Incorrect OTP!", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔹 Create Account button
        signup.setOnClickListener(v -> {
            String username = name.getText().toString().trim();
            String password = pass.getText().toString().trim();
            String phone = contact.getText().toString().trim();

            // Username validation
            if (username.isEmpty()) {
                name.setError("Please enter a username");
                name.requestFocus();
                return;
            }

            // Password validation
            if (password.isEmpty()) {
                pass.setError("Please enter a password");
                pass.requestFocus();
                return;
            }

            if (!isValidPassword(password)) {
                pass.setError("Password must have:\n• 8+ characters\n• Uppercase letter\n• Number\n• Special character (!@#$%^&*)");
                pass.requestFocus();
                return;
            }

            // Phone validation
            if (phone.isEmpty()) {
                contact.setError("Please enter your phone number");
                contact.requestFocus();
                return;
            }

            if (!isValidPhone(phone)) {
                contact.setError("Phone number must be 10 digits");
                contact.requestFocus();
                return;
            }

            // OTP verification
            if (!otpVerified) {
                otpInput.setError("Please verify OTP before signing up");
                otpInput.requestFocus();
                Toast.makeText(this, "Verify OTP first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Insert user data into SQLite
            boolean inserted = dbHelper.insertUser(username, password, phone);

            if (inserted) {
                Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();

                // Redirect to login page
                Intent intent = new Intent(register.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error creating account! Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✅ Function to validate strong password
    private boolean isValidPassword(String password) {
        // Regex for strong password
        String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";
        return Pattern.compile(passwordPattern).matcher(password).matches();
    }

    // ✅ Function to validate phone number (10 digits, numeric only)
    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }
}
