package com.example.pawrescue20;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.ViewGroup;

public class UserReportsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    LinearLayout layoutReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_reports);

        layoutReports = findViewById(R.id.layoutReports);
        dbHelper = new DatabaseHelper(this);

        String username = getIntent().getStringExtra("USERNAME");
        if (username == null) username = "";

        loadReports(username);
    }

    private void loadReports(String username) {
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM reports WHERE USERNAME = ?",
                new String[]{username});

        if (cursor.getCount() == 0) {
            TextView emptyView = new TextView(this);
            emptyView.setText("No reports found for " + username + " 🐾");
            emptyView.setTextSize(18);
            emptyView.setTypeface(Typeface.DEFAULT_BOLD);
            emptyView.setTextColor(Color.WHITE);
            emptyView.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
            emptyView.setPadding(40, 200, 40, 200);
            layoutReports.addView(emptyView);
            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {
            String location = cursor.getString(cursor.getColumnIndexOrThrow("LOCATION"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("DATE"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("TIME"));
            String animal = cursor.getString(cursor.getColumnIndexOrThrow("ANIMAL"));
            String injured = cursor.getString(cursor.getColumnIndexOrThrow("INJURED"));
            String situation = cursor.getString(cursor.getColumnIndexOrThrow("SITUATION"));
            String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("IMAGE_URI"));

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(30, 30, 30, 30);
            card.setBackgroundColor(Color.parseColor("#33FFFFFF"));
            card.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            card.setPadding(30, 30, 30, 30);

            TextView details = new TextView(this);
            details.setText(
                    "📍 Location: " + location +
                            "\n📅 Date: " + date +
                            "\n⏰ Time: " + time +
                            "\n🐾 Animal: " + animal +
                            "\n💉 Injured: " + injured +
                            "\n📝 Situation: " + situation);
            details.setTextColor(Color.WHITE);
            details.setTextSize(16);
            card.addView(details);

            if (imageUri != null && !imageUri.isEmpty()) {
                ImageView imageView = new ImageView(this);
                imageView.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 400));
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                try {
                    imageView.setImageURI(Uri.parse(imageUri)); // ✅ safe for both camera + gallery
                } catch (Exception e) {
                    e.printStackTrace();
                }

                card.addView(imageView);
            }

            layoutReports.addView(card);
        }

        cursor.close();
    }
}
