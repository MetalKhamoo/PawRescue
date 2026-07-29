package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AdminDashboard extends AppCompatActivity {

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        LinearLayout layout = findViewById(R.id.layoutUsers);
        dbHelper = new DatabaseHelper(this);

        // ✅ If there are no reports at all
        if (!dbHelper.hasAnyReports()) {
            TextView emptyMsg = new TextView(this);
            emptyMsg.setText("No responses yet 🐾");
            emptyMsg.setTextSize(20);
            emptyMsg.setTypeface(Typeface.DEFAULT_BOLD);
            emptyMsg.setTextColor(Color.WHITE);
            emptyMsg.setPadding(40, 200, 40, 200);
            emptyMsg.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            layout.addView(emptyMsg);
            return;
        }

        // ✅ Fetch all registered users
        Cursor cursor = dbHelper.getAllUsers();

        if (cursor.getCount() == 0) {
            TextView noUserMsg = new TextView(this);
            noUserMsg.setText("No users found");
            noUserMsg.setTextSize(18);
            noUserMsg.setTextColor(Color.WHITE);
            noUserMsg.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            layout.addView(noUserMsg);
            cursor.close();
            return;
        }

        // ✅ Add a button for each user that has at least one report
        while (cursor.moveToNext()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow("USERNAME"));

            if (!dbHelper.userHasReports(username)) continue;

            Button btn = new Button(this);
            btn.setText(username);
            btn.setBackgroundTintList(getColorStateList(R.color.teal_200));
            btn.setTextColor(getColor(R.color.black));
            btn.setAllCaps(false);
            btn.setPadding(20, 30, 20, 30);
            btn.setTextSize(16);

            btn.setOnClickListener(v -> {
                Intent i = new Intent(AdminDashboard.this, UserReportsActivity.class);
                i.putExtra("USERNAME", username);
                startActivity(i);
            });

            layout.addView(btn);
        }

        cursor.close();
    }
}
