package com.example.dotrybe;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.NotificationItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class NotificationsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private static final String PREFS = "admin_prefs";
    private static final String KEY_NOTIFS = "notifications_json";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_notifications);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.notificationsRecycler);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<NotificationItem> list = loadNotifications();
        NotificationsAdapter adapter = new NotificationsAdapter(list);
        rv.setAdapter(adapter);

        // Fetch latest notifications from server
        fetchNotifications(adapter);
    }

    private List<NotificationItem> loadNotifications(){
        String json = prefs.getString(KEY_NOTIFS, null);
        if(json != null){
            Type t = new TypeToken<List<NotificationItem>>(){}.getType();
            return new Gson().fromJson(json, t);
        }
        return new ArrayList<>();
    }

    private void fetchNotifications(NotificationsAdapter adapter) {
        Request request = new Request.Builder()
                .url(ApiConstants.GET_NOTIFICATIONS_URL)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e("NotifFetch", "failed", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "";
                android.util.Log.d("NotifFetch","resp:"+body);
                try {
                    JSONObject obj = new JSONObject(body);
                    boolean status = obj.optBoolean("status", false);
                    JSONArray arr = obj.optJSONArray("notifications");
                    if (status && arr != null) {
                        java.lang.reflect.Type t = new TypeToken<List<NotificationItem>>(){}.getType();
                        final List<NotificationItem> items = new Gson().fromJson(arr.toString(), t);
                        // cache
                        prefs.edit().putString(KEY_NOTIFS, arr.toString()).apply();
                        // Mark all as read
                        markAllNotificationsAsRead(items);
                        runOnUiThread(() -> {
                            NotificationsAdapter newAdapter = new NotificationsAdapter(items != null ? items : new ArrayList<>());
                            ((RecyclerView)findViewById(R.id.notificationsRecycler)).setAdapter(newAdapter);
                        });
                    }
                } catch (Exception e) {
                    android.util.Log.e("NotifFetch","parse", e);
                }
            }
        });
    }

    private void markAllNotificationsAsRead(List<NotificationItem> items) {
        if (items == null || items.isEmpty()) return;
        for (NotificationItem item : items) {
            Request request = new Request.Builder()
                    .url(ApiConstants.MARK_NOTIFICATION_READ_URL + "?notification_id=" + item.id)
                    .get()
                    .build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("MarkNotifRead", "failed", e);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    android.util.Log.d("MarkNotifRead", "marked");
                }
            });
        }
        // Clear cached notifications
        prefs.edit().remove(KEY_NOTIFS).apply();
    }
}
