package com.example.pawrescue20;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.*;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class report extends AppCompatActivity {

    EditText etLocation, etDate, etTime, etSituation;
    Button btnUploadPhoto, btnSubmitReport;
    Spinner spinnerAnimalType;
    CheckBox chkInjured;
    ImageView imgPreview;

    Calendar calendar;
    DatabaseHelper dbHelper;

    Uri photoUri = null;
    String currentPhotoPath = "";
    String imagePath = "";
    String username = "";

    static final int CAMERA_REQUEST_CODE = 101;
    static final int GALLERY_REQUEST_CODE = 102;
    static final int LOCATION_REQUEST_CODE = 103;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // Bind views
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etSituation = findViewById(R.id.etSituation);
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);
        spinnerAnimalType = findViewById(R.id.spinnerAnimalType);
        chkInjured = findViewById(R.id.chkInjured);
        imgPreview = findViewById(R.id.imgPreview);

        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        username = getIntent().getStringExtra("USERNAME");
        if (username == null) username = "Unknown";

        etLocation.setOnClickListener(v -> {
            Intent i = new Intent(report.this, map.class);
            startActivityForResult(i, LOCATION_REQUEST_CODE);
        });

        setDefaultDateTime();

        etDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, y, m, d) ->
                    etDate.setText(d + "/" + (m + 1) + "/" + y),
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        etTime.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, h, min) ->
                    etTime.setText(String.format("%02d:%02d", h, min)),
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true).show();
        });

        String[] animalTypes = {"Select Animal", "Dog", "Cat", "Bird", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, animalTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAnimalType.setAdapter(adapter);

        btnUploadPhoto.setOnClickListener(v -> showImagePickerDialog());
        btnSubmitReport.setOnClickListener(v -> saveReport());
    }

    private void setDefaultDateTime() {
        int y = calendar.get(Calendar.YEAR);
        int m = calendar.get(Calendar.MONTH) + 1;
        int d = calendar.get(Calendar.DAY_OF_MONTH);
        int h = calendar.get(Calendar.HOUR_OF_DAY);
        int min = calendar.get(Calendar.MINUTE);
        etDate.setText(d + "/" + m + "/" + y);
        etTime.setText(String.format("%02d:%02d", h, min));
    }

    private void showImagePickerDialog() {
        String[] options = {"Capture Photo", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Upload Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) openCamera();
                    else openGallery();
                })
                .show();
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST_CODE);
        } else {
            try {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    photoUri = FileProvider.getUriForFile(this,
                            "com.example.pawrescue20.fileprovider",
                            photoFile);
                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                    startActivityForResult(intent, CAMERA_REQUEST_CODE);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), GALLERY_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {

            if (requestCode == LOCATION_REQUEST_CODE && data != null) {
                String loc = data.getStringExtra("LOCATION");
                etLocation.setText(loc);
            }

            else if (requestCode == CAMERA_REQUEST_CODE) {
                File file = new File(currentPhotoPath);
                if (file.exists()) {
                    imgPreview.setImageBitmap(BitmapFactory.decodeFile(file.getAbsolutePath()));
                    imgPreview.setVisibility(ImageView.VISIBLE);
                    imagePath = currentPhotoPath;
                }
            }

            else if (requestCode == GALLERY_REQUEST_CODE && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    imgPreview.setImageURI(selectedImage);
                    imgPreview.setVisibility(ImageView.VISIBLE);
                    imagePath = selectedImage.toString(); // ✅ save as URI string, not path
                }
            }
        }
    }

    private void saveReport() {
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String situation = etSituation.getText().toString().trim();
        String animal = spinnerAnimalType.getSelectedItem().toString();
        boolean injured = chkInjured.isChecked();

        if (location.isEmpty() || situation.isEmpty() || animal.equals("Select Animal")) {
            Toast.makeText(this, "Please complete all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = dbHelper.insertReport(username, location, date, time, animal,
                injured ? "Yes" : "No", situation, imagePath);

        if (inserted) {
            Toast.makeText(this, "Report saved successfully!", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(report.this, dashboard.class);
            i.putExtra("USERNAME", username);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Error saving report!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
        }
    }
}
