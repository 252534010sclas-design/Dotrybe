package com.example.dotrybe;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.widget.Toolbar;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dotrybe.model.NotificationItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;
import java.util.function.Consumer;

public class AdminNotificationsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private static final String PREFS = "admin_prefs";
    private static final String KEY_NOTIFS = "notifications_json";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_notifications);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        EditText titleInput = findViewById(R.id.titleInput);
        EditText descInput = findViewById(R.id.descInput);
        Spinner audience = findViewById(R.id.audienceSpinner);
        Button sendBtn = findViewById(R.id.sendBtn);

        // simple spinner options
        audience.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"All Users","Active Users","Specific Segment"}));

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = titleInput.getText().toString().trim();
                String desc = descInput.getText().toString().trim();
                if(title.isEmpty() || desc.isEmpty()){
                    Toast.makeText(AdminNotificationsActivity.this, "Please fill title and description", Toast.LENGTH_SHORT).show();
                    return;
                }

                String audienceSelected = audience.getSelectedItem() != null ? audience.getSelectedItem().toString() : "All Users";
                sendNotificationToServer(title, desc, audienceSelected, success -> {
                    runOnUiThread(() -> {
                        if (success) {
                            List<NotificationItem> list = loadNotifications();
                            NotificationItem n = new NotificationItem(UUID.randomUUID().toString(), title, desc, System.currentTimeMillis());
                            list.add(0, n);
                            saveNotifications(list);
                            Toast.makeText(AdminNotificationsActivity.this, "Notification sent", Toast.LENGTH_SHORT).show();
                            titleInput.setText(""); descInput.setText("");
                        } else {
                            Toast.makeText(AdminNotificationsActivity.this, "Failed to send notification", Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            }
        });
    }

    private List<NotificationItem> loadNotifications(){
        String json = prefs.getString(KEY_NOTIFS, null);
        if(json != null){
            Type t = new TypeToken<List<NotificationItem>>(){}.getType();
            return new Gson().fromJson(json, t);
        }
        return new ArrayList<>();
    }

    private void saveNotifications(List<NotificationItem> list){
        String json = new Gson().toJson(list);
        prefs.edit().putString(KEY_NOTIFS, json).apply();
    }

    private void sendNotificationToServer(String title, String description, String audience, Consumer<Boolean> cb) {
        try {
            JSONObject body = new JSONObject();
            body.put("title", title);
            body.put("description", description);
            String aud = "all";
            if (audience != null) {
                String al = audience.toLowerCase();
                if (al.contains("active")) aud = "active";
                else if (al.contains("segment")) aud = "segment";
            }
            body.put("audience", aud);

            Request req = new Request.Builder()
                    .url(ApiConstants.SEND_NOTIFICATION_URL)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json; charset=utf-8")))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("AdminNotif", "send failure", e);
                    cb.accept(false);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    android.util.Log.d("AdminNotif", "send response: " + resp);
                    try {
                        JSONObject obj = new JSONObject(resp);
                        boolean status = obj.optBoolean("status", false);
                        cb.accept(status);
                    } catch (Exception e) {
                        android.util.Log.e("AdminNotif", "parse", e);
                        cb.accept(false);
                    }
                }
            });
        } catch (Exception e) {
            android.util.Log.e("AdminNotif", "build body", e);
            cb.accept(false);
        }
    }
}
