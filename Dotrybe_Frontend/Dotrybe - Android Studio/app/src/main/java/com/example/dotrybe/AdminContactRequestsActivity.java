package com.example.dotrybe;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.ContactRequest;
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

public class AdminContactRequestsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private static final String PREFS = "admin_prefs";
    private static final String KEY_CONTACTS = "contact_requests_json";
    private List<ContactRequest> list = new ArrayList<>();
    private ContactRequestsAdapter adapter;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_contact_requests);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.requestsRecycler);
        rv.setLayoutManager(new LinearLayoutManager(this));

        loadList();
        adapter = new ContactRequestsAdapter(this, list);
        rv.setAdapter(adapter);

        // Fetch latest contact requests from server and update cache
        fetchContactRequests();

        EditText search = findViewById(R.id.searchInput);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadList(){
        String json = prefs.getString(KEY_CONTACTS, null);
        if(json != null){
            try {
                Type t = new TypeToken<List<ContactRequest>>(){}.getType();
                list = new Gson().fromJson(json, t);
            } catch (Exception e) {
                list = new ArrayList<>();
            }
        } else list = new ArrayList<>();
    }

    private void fetchContactRequests() {
        Request request = new Request.Builder()
                .url(ApiConstants.GET_CONTACT_REQUESTS_URL)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e("AdminContactReq", "Failed to fetch contact requests", e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ? response.body().string() : "";
                android.util.Log.d("AdminContactReq", "response: " + body);
                try {
                    JSONObject obj = new JSONObject(body);
                    boolean status = obj.optBoolean("status", false);
                    JSONArray arr = obj.optJSONArray("requests");
                    if (status && arr != null) {
                        Type t = new TypeToken<List<ContactRequest>>(){}.getType();
                        // Use Gson to parse the array string
                        final List<ContactRequest> fetched = new Gson().fromJson(arr.toString(), t);

                        // Cache JSON in prefs
                        prefs.edit().putString(KEY_CONTACTS, arr.toString()).apply();

                        // Update UI on main thread
                        runOnUiThread(() -> {
                            list = fetched != null ? fetched : new ArrayList<>();
                            adapter = new ContactRequestsAdapter(AdminContactRequestsActivity.this, list);
                            ((RecyclerView)findViewById(R.id.requestsRecycler)).setAdapter(adapter);
                        });
                    }
                } catch (Exception e) {
                    android.util.Log.e("AdminContactReq", "Parse error", e);
                }
            }
        });
    }

    private void filter(String q){
        if(q==null || q.isEmpty()){ adapter = new ContactRequestsAdapter(this, list); findViewById(R.id.requestsRecycler).setTag(adapter); ((RecyclerView)findViewById(R.id.requestsRecycler)).setAdapter(adapter); return; }
        String lower = q.toLowerCase();
        List<ContactRequest> filtered = new ArrayList<>();
        for(ContactRequest c: list){
            if((c.name!=null && c.name.toLowerCase().contains(lower)) || (c.email!=null && c.email.toLowerCase().contains(lower)) || (c.message!=null && c.message.toLowerCase().contains(lower))) filtered.add(c);
        }
        adapter = new ContactRequestsAdapter(this, filtered);
        ((RecyclerView)findViewById(R.id.requestsRecycler)).setAdapter(adapter);
    }
}
