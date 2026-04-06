package com.example.dotrybe;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.Service;

import java.util.ArrayList;
import java.util.List;

public class AdminServicesActivity extends AppCompatActivity implements AdminServiceAdapter.Callback {

    private static final int REQ_ADD = 1001;
    private static final int REQ_EDIT = 1002;

    private RecyclerView recyclerView;
    private AdminServiceAdapter adapter;
    private List<Service> services = new ArrayList<>();
    private EditText searchEditText;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_services);

        recyclerView = findViewById(R.id.adminServicesRecyclerView);
        // setup toolbar back navigation
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(android.R.drawable.ic_media_previous);
            toolbar.setNavigationOnClickListener(v -> finish());
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchEditText = findViewById(R.id.searchEditText);

        // load services from server
        fetchServicesFromApi();

        Button addBtn = findViewById(R.id.addServiceBtn);
        addBtn.setOnClickListener(v -> {
            Intent i = new Intent(this, AddServiceActivity.class);
            startActivityForResult(i, REQ_ADD);
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterServices(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchServicesFromApi() {
        String url = ApiConstants.GET_SERVICES_URL;
        ApiClient.postJson(url, "{}", new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                try {
                    org.json.JSONObject root = new org.json.JSONObject(body);
                    boolean status = root.optBoolean("status", false);
                    if (status) {
                        org.json.JSONArray arr = root.optJSONArray("services");
                        List<Service> list = new ArrayList<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) {
                                org.json.JSONObject item = arr.optJSONObject(i);
                                if (item == null) continue;
                                int id = item.optInt("id", 0);
                                String name = item.optString("name", item.optString("title", ""));
                                String desc = item.optString("description", "");
                                String imageUrl = item.optString("image_url", null);
                                list.add(new Service(id, imageUrl, name, desc));
                            }
                        }

                        runOnUiThread(() -> {
                            services = list;
                            adapter = new AdminServiceAdapter(AdminServicesActivity.this, services, AdminServicesActivity.this);
                            recyclerView.setAdapter(adapter);
                        });
                        return;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // fallback to static list on error
                runOnUiThread(() -> {
                    services = new ArrayList<>();
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "SEO Optimization", "Improve search rankings and organic traffic."));
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "Social Media Marketing", "Grow audience and engagement on social platforms."));
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "Content Writing", "High-quality blog and landing page content."));
                    adapter = new AdminServiceAdapter(AdminServicesActivity.this, services, AdminServicesActivity.this);
                    recyclerView.setAdapter(adapter);
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> {
                    services = new ArrayList<>();
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "SEO Optimization", "Improve search rankings and organic traffic."));
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "Social Media Marketing", "Grow audience and engagement on social platforms."));
                    services.add(new Service(android.R.drawable.ic_menu_gallery, "Content Writing", "High-quality blog and landing page content."));
                    adapter = new AdminServiceAdapter(AdminServicesActivity.this, services, AdminServicesActivity.this);
                    recyclerView.setAdapter(adapter);
                });
            }
        });
    }

    private void filterServices(String q) {
        if (q == null) q = "";
        String lower = q.toLowerCase();
        List<Service> filtered = new ArrayList<>();
        for (Service s : services) {
            if (s.getTitle().toLowerCase().contains(lower) || s.getDescription().toLowerCase().contains(lower)) {
                filtered.add(s);
            }
        }
        // update adapter with filtered list
        adapter = new AdminServiceAdapter(this, filtered, new AdminServiceAdapter.Callback() {
            @Override
            public void onEdit(int position) {
                Service target = filtered.get(position);
                int idx = services.indexOf(target);
                if (idx >= 0) AdminServicesActivity.this.onEdit(idx);
            }

            @Override
            public void onDelete(int position) {
                Service target = filtered.get(position);
                int idx = services.indexOf(target);
                if (idx >= 0) AdminServicesActivity.this.onDelete(idx);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onEdit(int position) {
        Service s = services.get(position);
        Intent i = new Intent(this, AddServiceActivity.class);
        i.putExtra("pos", position);
        i.putExtra("title", s.getTitle());
        i.putExtra("description", s.getDescription());
        if (s.getId() > 0) {
            i.putExtra("service_id", s.getId());
        }
        if (s.getImageUri() != null) {
            i.putExtra("imageUri", s.getImageUri().toString());
        }
        startActivityForResult(i, REQ_EDIT);
    }

    @Override
    public void onDelete(int position) {
        if (position < 0 || position >= services.size()) return;
        Service s = services.get(position);
        int serviceId = s.getId();
        if (serviceId <= 0) {
            // local-only item, just remove
            services.remove(position);
            adapter = new AdminServiceAdapter(this, services, this);
            recyclerView.setAdapter(adapter);
            Toast.makeText(this, "Service removed", Toast.LENGTH_SHORT).show();
            return;
        }

        // call delete API
        try {
            String body = "{\"service_id\": " + serviceId + "}";
            ApiClient.postJson(ApiConstants.DELETE_SERVICE_URL, body, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String responseBody) {
                    try {
                        org.json.JSONObject resp = new org.json.JSONObject(responseBody);
                        boolean ok = false;
                        if (resp.has("status")) {
                            String st = resp.optString("status", "");
                            ok = st.equalsIgnoreCase("success") || resp.optBoolean("status", false);
                        }
                        final boolean success = ok;
                        runOnUiThread(() -> {
                            if (success) {
                                Toast.makeText(AdminServicesActivity.this, "Service deleted", Toast.LENGTH_SHORT).show();
                                // refresh list from server
                                fetchServicesFromApi();
                                // notify users
                                try { sendBroadcast(new Intent(ApiConstants.ACTION_SERVICE_UPDATED)); } catch (Exception ignored) {}
                            } else {
                                Toast.makeText(AdminServicesActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(AdminServicesActivity.this, "Delete failed", Toast.LENGTH_SHORT).show());
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    runOnUiThread(() -> Toast.makeText(AdminServicesActivity.this, "Delete failed: " + errorMessage, Toast.LENGTH_SHORT).show());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null) return;

        String title = data.getStringExtra("title");
        String description = data.getStringExtra("description");
        String imageUriString = data.getStringExtra("imageUri");
        Uri imageUri = imageUriString != null ? Uri.parse(imageUriString) : null;

        if (requestCode == REQ_ADD) {
            int serviceId = data.getIntExtra("service_id", 0);
            Service s;
            if (serviceId > 0) {
                s = new Service(serviceId, 0, title, description);
            } else {
                s = new Service(imageUri, title, description);
            }
            services.add(0, s);
            adapter = new AdminServiceAdapter(this, services, this);
            recyclerView.setAdapter(adapter);
            Toast.makeText(this, "Service added", Toast.LENGTH_SHORT).show();
            // notify user UIs to refresh
            try {
                Intent b = new Intent(ApiConstants.ACTION_SERVICE_UPDATED);
                sendBroadcast(b);
            } catch (Exception ignored) {}
            // refresh from server to ensure list reflects stored values
            fetchServicesFromApi();
        } else if (requestCode == REQ_EDIT) {
            int pos = data.getIntExtra("pos", -1);
            if (pos >= 0 && pos < services.size()) {
                int serviceId = data.getIntExtra("service_id", 0);
                String returnedImage = data.getStringExtra("imageUri");
                Service s;
                if (serviceId > 0) {
                    if (returnedImage != null && !returnedImage.isEmpty()) {
                        s = new Service(serviceId, returnedImage, title, description);
                    } else {
                        s = new Service(serviceId, 0, title, description);
                    }
                } else {
                    s = new Service(imageUri, title, description);
                }
                services.set(pos, s);
                adapter = new AdminServiceAdapter(this, services, this);
                recyclerView.setAdapter(adapter);
                Toast.makeText(this, "Service updated", Toast.LENGTH_SHORT).show();
                // notify user UIs to refresh
                try {
                    Intent b = new Intent(ApiConstants.ACTION_SERVICE_UPDATED);
                    sendBroadcast(b);
                } catch (Exception ignored) {}
                // refresh from server to ensure list reflects stored values
                fetchServicesFromApi();
            }
        }
    }
}