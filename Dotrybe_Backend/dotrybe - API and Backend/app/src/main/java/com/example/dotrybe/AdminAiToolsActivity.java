package com.example.dotrybe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dotrybe.model.AiTool;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminAiToolsActivity extends AppCompatActivity {

    private RecyclerView rv;
    private AdminAiToolsAdapter adapter;
    private List<AiTool> tools = new ArrayList<>();
    private SharedPreferences prefs;
    private static final String PREFS = "admin_prefs";
    private static final String KEY_TOOLS = "ai_tools_json";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_ai_tools);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadTools();

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        tb.setNavigationOnClickListener(v -> finish());

        rv = findViewById(R.id.aiToolsRecyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminAiToolsAdapter(this, tools, position -> {
            tools.remove(position);
            adapter.notifyItemRemoved(position);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.addToolBtn).setOnClickListener(v -> {
            AiTool t = new AiTool(UUID.randomUUID().toString(), "New AI Tool", "Describe this tool", 0);
            tools.add(0, t);
            adapter.notifyItemInserted(0);
            rv.scrollToPosition(0);
        });

        Button save = findViewById(R.id.saveBtn);
        save.setOnClickListener(v -> { 
            saveTools(); 
            finish(); 
        });
    }

    private void loadTools(){
        String json = prefs.getString(KEY_TOOLS, null);
        if(json != null) {
            Type t = new TypeToken<List<AiTool>>(){}.getType();
            tools = new Gson().fromJson(json, t);
            if (adapter != null) adapter.notifyDataSetChanged();
        } else {
            // Default tools
            tools = new ArrayList<>();
            tools.add(new AiTool(UUID.randomUUID().toString(), "SEO Analyzer", "Generates SEO-friendly analysis and recommendations", 0));
            tools.add(new AiTool(UUID.randomUUID().toString(), "Script Writer", "Create short promotional scripts for marketing", 0));
            tools.add(new AiTool(UUID.randomUUID().toString(), "Caption Maker", "Produce engaging social media captions", 0));
        }
    }

    private void saveTools(){
        String json = new Gson().toJson(tools);
        prefs.edit().putString(KEY_TOOLS, json).apply();
        Toast.makeText(this, "AI Tools saved successfully", Toast.LENGTH_SHORT).show();
    }
}
