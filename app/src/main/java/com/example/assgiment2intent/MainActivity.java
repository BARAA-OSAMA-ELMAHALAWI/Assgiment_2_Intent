package com.example.assgiment2intent;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etStudentId;
    private Spinner spinnerDepartment;
    private RadioGroup radioGroupGender;
    private ImageView imageProfile;
    private Uri selectedImageUri;

    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDepartmentSpinner();
        initLaunchers();
        loadSavedData();

        Button btnPickGallery = findViewById(R.id.btnPickGallery);
        Button btnCaptureCamera = findViewById(R.id.btnCaptureCamera);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnPickGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        btnCaptureCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnSubmit.setOnClickListener(v -> submitData());
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etStudentId = findViewById(R.id.etStudentId);
        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        imageProfile = findViewById(R.id.imageProfile);
    }

    private void setupDepartmentSpinner() {
        String[] departments = new String[]{"Select Department", "Computer Science", "IT", "Engineering", "Business", "Arts"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, departments);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDepartment.setAdapter(adapter);
    }

    private void initLaunchers() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        imageProfile.setImageURI(uri);
                    }
                });

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                result -> {
                    if (Boolean.TRUE.equals(result) && selectedImageUri != null) {
                        imageProfile.setImageURI(selectedImageUri);
                    } else {
                        Toast.makeText(this, "Camera capture canceled", Toast.LENGTH_SHORT).show();
                    }
                });

        cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchCamera();
                    } else {
                        Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void launchCamera() {
        try {
            File imageDir = new File(getCacheDir(), "images");
            if (!imageDir.exists()) {
                imageDir.mkdirs();
            }
            File imageFile = File.createTempFile("student_", ".jpg", imageDir);
            selectedImageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    imageFile
            );
            cameraLauncher.launch(selectedImageUri);
        } catch (IOException e) {
            Toast.makeText(this, "Failed to open camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitData() {
        String name = etName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String department = spinnerDepartment.getSelectedItem().toString();

        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        String gender = "";
        if (selectedGenderId == R.id.rbMale) {
            gender = "Male";
        } else if (selectedGenderId == R.id.rbFemale) {
            gender = "Female";
        }

        if (!validateInput(name, studentId, department, gender, selectedImageUri)) {
            return;
        }

        saveToPreferences(name, studentId, department, gender, selectedImageUri.toString());

        Intent intent = new Intent(MainActivity.this, ResultActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("studentId", studentId);
        intent.putExtra("department", department);
        intent.putExtra("gender", gender);
        intent.putExtra("imageUri", selectedImageUri.toString());
        startActivity(intent);
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    private boolean validateInput(String name, String studentId, String department, String gender, Uri imageUri) {
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(studentId)) {
            etStudentId.setError("Student ID is required");
            etStudentId.requestFocus();
            return false;
        }
        if ("Select Department".equals(department)) {
            Toast.makeText(this, "Please select department", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(gender)) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (imageUri == null) {
            Toast.makeText(this, "Please select or capture profile image", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void saveToPreferences(String name, String studentId, String department, String gender, String imageUri) {
        SharedPreferences preferences = getSharedPreferences("student_data", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("name", name);
        editor.putString("studentId", studentId);
        editor.putString("department", department);
        editor.putString("gender", gender);
        editor.putString("imageUri", imageUri);
        editor.apply();
    }

    private void loadSavedData() {
        SharedPreferences preferences = getSharedPreferences("student_data", MODE_PRIVATE);
        etName.setText(preferences.getString("name", ""));
        etStudentId.setText(preferences.getString("studentId", ""));

        String savedDepartment = preferences.getString("department", "Select Department");
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerDepartment.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(savedDepartment);
            if (position >= 0) {
                spinnerDepartment.setSelection(position);
            }
        }

        String savedGender = preferences.getString("gender", "");
        if ("Male".equals(savedGender)) {
            radioGroupGender.check(R.id.rbMale);
        } else if ("Female".equals(savedGender)) {
            radioGroupGender.check(R.id.rbFemale);
        }

        String imageUri = preferences.getString("imageUri", "");
        if (!TextUtils.isEmpty(imageUri)) {
            selectedImageUri = Uri.parse(imageUri);
            imageProfile.setImageURI(selectedImageUri);
        }
    }
}
