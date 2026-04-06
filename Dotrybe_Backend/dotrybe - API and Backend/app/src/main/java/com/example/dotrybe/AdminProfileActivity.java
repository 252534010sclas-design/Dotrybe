package com.example.dotrybe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.dotrybe.model.UserProfile;
import com.example.dotrybe.viewmodel.ProfileViewModel;

public class AdminProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ProfileViewModel profileViewModel;
    private ImageView profileImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        // Initialize ViewModel
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        profileImage = findViewById(R.id.profileImage);
        TextView displayName = findViewById(R.id.displayName);
        TextView displayEmail = findViewById(R.id.displayEmail);
        TextView displayPhone = findViewById(R.id.displayPhone);

        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        Button editProfileBtn = findViewById(R.id.editProfileBtn);
        if (editProfileBtn != null) {
            editProfileBtn.setOnClickListener(v -> {
                Intent intent = new Intent(AdminProfileActivity.this, EditProfileActivity.class);
                startActivity(intent);
            });
        }

        // Profile image click to open gallery
        if (profileImage != null) {
            profileImage.setOnClickListener(v -> openImagePicker());
        }

        // Observe profile changes
        profileViewModel.getProfile().observe(this, profile -> {
            if (profile != null) {
                if (displayName != null) {
                    displayName.setText(profile.getName());
                }
                if (displayEmail != null) {
                    displayEmail.setText(profile.getEmail());
                }
                if (displayPhone != null) {
                    displayPhone.setText(profile.getPhone());
                }
                if (profileImage != null && !profile.getImageUri().isEmpty()) {
                    profileImage.setImageURI(android.net.Uri.parse(profile.getImageUri()));
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile data when returning from Edit Profile
        profileViewModel.loadProfile();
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
