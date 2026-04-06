package com.example.dotrybe;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.dotrybe.model.Service;

import java.util.ArrayList;
import java.util.List;

public class UserServicesActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView servicesRecyclerView;
    private BroadcastReceiver serviceUpdateReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_our_services);

        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        servicesRecyclerView = findViewById(R.id.servicesRecyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        if (servicesRecyclerView != null) {
            servicesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> {
                if (servicesRecyclerView != null) fetchServicesFromApi(servicesRecyclerView);
                else swipeRefresh.setRefreshing(false);
            });
        }

        // register receiver so admin updates trigger a refresh in user UI
        serviceUpdateReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (servicesRecyclerView != null) {
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(true);
                    fetchServicesFromApi(servicesRecyclerView);
                }
            }
        };
        registerReceiver(serviceUpdateReceiver, new IntentFilter(ApiConstants.ACTION_SERVICE_UPDATED));

        // initial fetch
        if (servicesRecyclerView != null) fetchServicesFromApi(servicesRecyclerView);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (serviceUpdateReceiver != null) unregisterReceiver(serviceUpdateReceiver);
        } catch (Exception ignored) {}
    }

    private void fetchServicesFromApi(RecyclerView servicesRecyclerView) {
        if (swipeRefresh != null) swipeRefresh.setRefreshing(true);
        String url = ApiConstants.GET_SERVICES_URL;
        ApiClient.postJson(url, "{}", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                try {
                    org.json.JSONObject root = new org.json.JSONObject(body);
                    boolean status = root.optBoolean("status", false);
                    if (status) {
                        org.json.JSONArray arr = root.optJSONArray("services");
                        List<com.example.dotrybe.model.Service> list = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                org.json.JSONObject item = arr.optJSONObject(i);
                                if (item == null) continue;
                                int id = item.optInt("id", 0);
                                String name = item.optString("name", "");
                                String desc = item.optString("description", "");
                                String imageUrl = item.optString("image_url", null);
                                list.add(new com.example.dotrybe.model.Service(id, imageUrl, name, desc));
                            }
                        }

                        runOnUiThread(() -> {
                            ServiceAdapter adapter = new ServiceAdapter(list);
                            servicesRecyclerView.setAdapter(adapter);
                            if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                        });
                        return;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // fallback to static list on error
                runOnUiThread(() -> {
                    List<com.example.dotrybe.model.Service> services = new ArrayList<>();
                    services.add(new com.example.dotrybe.model.Service(R.drawable.website, "Web Development", "Custom website development with modern technologies."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.graphicdesign, "Graphic Design", "Eye-catching graphic design for social media, branding, and marketing materials."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.socialmediamarketting, "Social Media Marketing", "Comprehensive social media strategy and management."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.seo, "SEO Optimization", "Improve your website ranking on search engines."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.contentwriting, "Content Writing", "High-quality content writing for blogs, websites, and marketing."));
                    ServiceAdapter adapter = new ServiceAdapter(services);
                    servicesRecyclerView.setAdapter(adapter);
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> {
                    List<com.example.dotrybe.model.Service> services = new ArrayList<>();
                    services.add(new com.example.dotrybe.model.Service(R.drawable.website, "Web Development", "Custom website development with modern technologies."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.graphicdesign, "Graphic Design", "Eye-catching graphic design for social media, branding, and marketing materials."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.socialmediamarketting, "Social Media Marketing", "Comprehensive social media strategy and management."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.seo, "SEO Optimization", "Improve your website ranking on search engines."));
                    services.add(new com.example.dotrybe.model.Service(R.drawable.contentwriting, "Content Writing", "High-quality content writing for blogs, websites, and marketing."));
                    ServiceAdapter adapter = new ServiceAdapter(services);
                    servicesRecyclerView.setAdapter(adapter);
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                });
            }
        });
    }
}
