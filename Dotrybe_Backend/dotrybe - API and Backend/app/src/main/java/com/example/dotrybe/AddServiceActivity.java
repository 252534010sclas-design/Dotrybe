package com.example.dotrybe;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class AddServiceActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText inputTitle, inputDescription;
    private ImageView imagePreview;
    private Button selectImageBtn, saveServiceBtn;
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_service);

        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        imagePreview = findViewById(R.id.imagePreview);
        selectImageBtn = findViewById(R.id.selectImageBtn);
        saveServiceBtn = findViewById(R.id.saveServiceBtn);

        // Setup toolbar back navigation
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // if editing, populate fields
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("title")) {
            inputTitle.setText(intent.getStringExtra("title"));
            inputDescription.setText(intent.getStringExtra("description"));
            
            // Load existing image if available
            String imageUriString = intent.getStringExtra("imageUri");
            if (imageUriString != null && !imageUriString.isEmpty()) {
                selectedImageUri = Uri.parse(imageUriString);
                imagePreview.setImageURI(selectedImageUri);
            }
        }

        selectImageBtn.setOnClickListener(v -> openImagePicker());

        saveServiceBtn.setOnClickListener(v -> {
            String title = inputTitle.getText().toString().trim();
            String desc = inputDescription.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                return;
            }

            if (desc.isEmpty()) {
                Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show();
                return;
            }

            // Build JSON payload and POST to server API. If an image was selected, we currently only send textual data; server will generate a placeholder image URL when missing.
            try {
                JSONObject body = new JSONObject();
                body.put("title", title);
                body.put("description", desc);
                body.put("price", "0");
                body.put("duration", "");

                // If editing an existing service, include its id and call update endpoint
                Intent editIntent = getIntent();
                int serviceIdExtra = editIntent != null ? editIntent.getIntExtra("service_id", 0) : 0;
                String url = ApiConstants.ADD_SERVICE_URL;
                if (serviceIdExtra > 0) {
                    body.put("service_id", serviceIdExtra);
                    url = ApiConstants.UPDATE_SERVICE_URL;
                }
                ApiClient.postJson(url, body.toString(), new ApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        try {
                            org.json.JSONObject resp = new org.json.JSONObject(responseBody);
                            final int serviceId = resp.optInt("service_id", 0);
                            org.json.JSONObject serviceObj = resp.optJSONObject("service");
                            final String returnedImageUrl = serviceObj != null ? serviceObj.optString("image_url", null) : null;
                            final String returnedTitle = serviceObj != null ? serviceObj.optString("title", title) : title;
                            final String returnedDesc = serviceObj != null ? serviceObj.optString("description", desc) : desc;

                            runOnUiThread(() -> {
                                Toast.makeText(AddServiceActivity.this, "Service saved", Toast.LENGTH_SHORT).show();
                                Intent out = new Intent();
                                out.putExtra("title", returnedTitle);
                                out.putExtra("description", returnedDesc);
                                if (serviceId > 0) out.putExtra("service_id", serviceId);
                                if (returnedImageUrl != null && !returnedImageUrl.isEmpty()) out.putExtra("imageUri", returnedImageUrl);
                                // pass back pos if editing
                                if (intent != null && intent.hasExtra("pos")) {
                                    out.putExtra("pos", intent.getIntExtra("pos", -1));
                                }
                                setResult(Activity.RESULT_OK, out);
                                finish();
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                            runOnUiThread(() -> {
                                Toast.makeText(AddServiceActivity.this, "Service saved", Toast.LENGTH_SHORT).show();
                                Intent out = new Intent();
                                out.putExtra("title", title);
                                out.putExtra("description", desc);
                                setResult(Activity.RESULT_OK, out);
                                finish();
                            });
                        }
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        runOnUiThread(() -> Toast.makeText(AddServiceActivity.this, "Failed to save service: " + errorMessage, Toast.LENGTH_LONG).show());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error creating service", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Service Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                imagePreview.setImageURI(selectedImageUri);
                Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
            }
        }
    }
}