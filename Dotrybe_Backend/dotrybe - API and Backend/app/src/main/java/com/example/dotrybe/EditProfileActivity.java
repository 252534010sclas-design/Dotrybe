package com.example.dotrybe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.dotrybe.viewmodel.ProfileViewModel;

public class EditProfileActivity extends AppCompatActivity {

    private EditText fullNameInput, emailInput, phoneInput;
    private Button saveChangesBtn;
    private ImageView profileImage;
    private static final int PICK_IMAGE_REQUEST = 1;
    private ProfileViewModel profileViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize ViewModel
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        fullNameInput = findViewById(R.id.fullNameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        saveChangesBtn = findViewById(R.id.saveChangesBtn);
        profileImage = findViewById(R.id.profileImage);

        // Load profile data via ViewModel
        profileViewModel.getProfile().observe(this, profile -> {
            if (profile != null) {
                if (fullNameInput != null) {
                    fullNameInput.setText(profile.getName());
                }
                if (emailInput != null) {
                    emailInput.setText(profile.getEmail());
                }
                if (phoneInput != null) {
                    phoneInput.setText(profile.getPhone());
                }
            }
        });

        if (saveChangesBtn != null) {
            saveChangesBtn.setOnClickListener(v -> saveProfileChanges());
        }

        // Profile image click to open gallery
        if (profileImage != null) {
            profileImage.setOnClickListener(v -> openImagePicker());
        }
    }

    private void saveProfileChanges() {
        String fullName = fullNameInput != null ? fullNameInput.getText().toString().trim() : "";
        String email = emailInput != null ? emailInput.getText().toString().trim() : "";
        String phone = phoneInput != null ? phoneInput.getText().toString().trim() : "";

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update via ViewModel
        profileViewModel.updateProfile(fullName, email, phone);

        Toast.makeText(EditProfileActivity.this, "Changes saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            if (profileImage != null) {
                profileImage.setImageURI(data.getData());
                // Save image URI via ViewModel
                profileViewModel.updateProfileImage(data.getData().toString());
            }
        }
    }
}
