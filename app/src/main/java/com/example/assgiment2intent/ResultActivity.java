package com.example.assgiment2intent;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

public class ResultActivity extends AppCompatActivity {

    private TextView tvWelcome, tvName, tvStudentId, tvDepartment, tvGender;
    private ImageView imageProfile, imageQr;
    private Button btnBack, btnShare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        initViews();
        displayStudentData();
        setupButtons();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvName = findViewById(R.id.tvName);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvDepartment = findViewById(R.id.tvDepartment);
        tvGender = findViewById(R.id.tvGender);

        imageProfile = findViewById(R.id.imageProfileResult);
        imageQr = findViewById(R.id.imageQr);

        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
    }

    private void displayStudentData() {
        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String studentId = intent.getStringExtra("studentId");
        String department = intent.getStringExtra("department");
        String gender = intent.getStringExtra("gender");
        String imageUriString = intent.getStringExtra("imageUri");

        tvWelcome.setText("Welcome, " + name);
        tvName.setText("Student Name: " + name);
        tvStudentId.setText("Student ID: " + studentId);
        tvDepartment.setText("Department: " + department);
        tvGender.setText("Gender: " + gender);

        if (imageUriString != null && !imageUriString.isEmpty()) {
            imageProfile.setImageURI(Uri.parse(imageUriString));
        }

        String qrContent = "Name: " + name + "\n"
                + "ID: " + studentId + "\n"
                + "Department: " + department + "\n"
                + "Gender: " + gender;
        generateQrCode(qrContent);
    }

    private void setupButtons() {
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnShare.setOnClickListener(v -> {
            String data = tvName.getText().toString() + "\n"
                    + tvStudentId.getText().toString() + "\n"
                    + tvDepartment.getText().toString() + "\n"
                    + tvGender.getText().toString();

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Student Information");
            shareIntent.putExtra(Intent.EXTRA_TEXT, data);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void generateQrCode(String content) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, 500, 500);
            Bitmap bitmap = Bitmap.createBitmap(500, 500, Bitmap.Config.RGB_565);

            for (int x = 0; x < 500; x++) {
                for (int y = 0; y < 500; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            imageQr.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
