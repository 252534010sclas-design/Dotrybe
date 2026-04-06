package com.example.dotrybe;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;
import java.io.IOException;

import com.example.dotrybe.model.ContactRequest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import androidx.appcompat.app.AppCompatActivity;

public class ContactSupportActivity extends AppCompatActivity {

    private final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_support);

        View back = findViewById(R.id.backButton);
        if (back != null) back.setOnClickListener(v -> finish());

        Button sendBtn = findViewById(R.id.sendMessageBtn);
        EditText nameInput = findViewById(R.id.inputName);
        EditText emailInput = findViewById(R.id.inputEmail);
        EditText messageInput = findViewById(R.id.inputMessage);

        if (sendBtn != null) {
            sendBtn.setOnClickListener(v -> {
                String name = nameInput != null ? nameInput.getText().toString().trim() : "";
                String email = emailInput != null ? emailInput.getText().toString().trim() : "";
                String message = messageInput != null ? messageInput.getText().toString().trim() : "";

                // Simple validation
                if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                // persist locally for admin to view (replace with backend in production)
                // Try sending to backend
                try {
                    JSONObject body = new JSONObject();
                    body.put("name", name);
                    body.put("email", email);
                    body.put("message", message);
                    // include logged-in user id when available
                    SharedPreferences loginPrefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
                    int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);
                    if (userId > 0) body.put("user_id", userId);

                    Request req = new Request.Builder()
                            .url(ApiConstants.SEND_CONTACT_REQUEST_URL)
                            .post(RequestBody.create(body.toString(), JSON))
                            .build();

                    client.newCall(req).enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            // fallback to local persistence
                            persistLocally(name, email, message);
                            runOnUiThread(() -> Toast.makeText(ContactSupportActivity.this, "Message saved locally (offline).", Toast.LENGTH_LONG).show());
                            finish();
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            String resp = response.body() != null ? response.body().string() : "";
                            boolean ok = false;
                            try {
                                JSONObject obj = new JSONObject(resp);
                                ok = obj.optBoolean("status", false);
                            } catch (Exception ex) {
                                // ignore parse
                            }
                            if (ok) {
                                runOnUiThread(() -> Toast.makeText(ContactSupportActivity.this, "Message sent — we will contact you soon.", Toast.LENGTH_LONG).show());
                                finish();
                            } else {
                                // fallback
                                persistLocally(name, email, message);
                                runOnUiThread(() -> Toast.makeText(ContactSupportActivity.this, "Message saved locally.", Toast.LENGTH_LONG).show());
                                finish();
                            }
                        }
                    });
                } catch (Exception ex) {
                    persistLocally(name, email, message);
                    Toast.makeText(this, "Message saved locally.", Toast.LENGTH_LONG).show();
                    finish();
                }
            });
        }
    }

    private void persistLocally(String name, String email, String message) {
        SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
        List<ContactRequest> list = new ArrayList<>();
        String json = prefs.getString("contact_requests_json", null);
        if(json != null){
            Type t = new TypeToken<List<ContactRequest>>(){}.getType();
            list = new Gson().fromJson(json, t);
        }
        ContactRequest cr = new ContactRequest(UUID.randomUUID().toString(), name, email, message, System.currentTimeMillis());
        list.add(0, cr);
        prefs.edit().putString("contact_requests_json", new Gson().toJson(list)).apply();
    }
}
