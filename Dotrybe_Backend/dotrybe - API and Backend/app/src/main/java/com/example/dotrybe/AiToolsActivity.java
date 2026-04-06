package com.example.dotrybe;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONObject;
import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class AiToolsActivity extends AppCompatActivity {

    ImageView headerImage;
    Button seoBtn, scriptBtn, captionBtn;
    LinearLayout seoLayout;
    View scriptLayout, captionLayout;

    EditText seoUrlInput;
    EditText scriptTopicInput, scriptToneInput;
    EditText captionPlatformInput, captionToneInput;
    EditText captionDescriptionInput;
    TextView captionImageStatusText;
    private static final int REQUEST_CODE_PICK_IMAGE = 1001;
    private Uri captionSelectedImageUri = null;
    
    TextView seoResultText;
    TextView seoScoreText, seoCriticalText, seoMediumText, seoFixesText, seoTimelineText, seoPriorityText;
    ProgressBar seoProgressBar, scriptProgressBar, captionProgressBar;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .callTimeout(50, TimeUnit.SECONDS)
            .build();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_ai_tools);
            android.util.Log.d("AiToolsActivity", "Layout inflated successfully");

            // Back button
            View back = findViewById(R.id.backButton);
            if (back != null) back.setOnClickListener(v -> finish());

            // Header & tabs
            headerImage = findViewById(R.id.aiHeaderImage);
            seoBtn = findViewById(R.id.btnSeo);
            scriptBtn = findViewById(R.id.btnScript);
            captionBtn = findViewById(R.id.btnCaption);

            // Content layouts
            seoLayout = findViewById(R.id.seoContent);
            scriptLayout = findViewById(R.id.scriptScrollContainer);
            captionLayout = findViewById(R.id.captionScrollContainer);

            // SEO inputs
            seoUrlInput = findViewById(R.id.seoUrlInput);
            seoResultText = findViewById(R.id.seoResultText);
            seoScoreText = findViewById(R.id.seoScoreText);
            seoCriticalText = findViewById(R.id.seoCriticalText);
            seoMediumText = findViewById(R.id.seoMediumText);
            seoFixesText = findViewById(R.id.seoFixesText);
            seoTimelineText = findViewById(R.id.seoTimelineText);
            seoPriorityText = findViewById(R.id.seoPriorityText);
            seoProgressBar = findViewById(R.id.seoProgressBar);

            // Script inputs
            scriptTopicInput = findViewById(R.id.scriptTopicInput);
            scriptToneInput = findViewById(R.id.scriptToneInput);
            scriptProgressBar = findViewById(R.id.scriptProgressBar);

            // Caption inputs
            captionPlatformInput = findViewById(R.id.captionPlatformInput);
            captionToneInput = findViewById(R.id.captionToneInput);
            captionProgressBar = findViewById(R.id.captionProgressBar);
            
            // Caption description input (new)
            captionDescriptionInput = findViewById(R.id.captionDescriptionInput);
            Button captionImageButton = findViewById(R.id.captionImageButton);
            captionImageStatusText = findViewById(R.id.captionImageStatusText);

            // Buttons
            Button generateSeoBtn = findViewById(R.id.generateSeoBtn);
            Button generateScriptBtn = findViewById(R.id.generateScriptBtn);
            Button generateCaptionBtn = findViewById(R.id.generateCaptionBtn);

            // SEO Click Listener
            if (generateSeoBtn != null) {
                generateSeoBtn.setOnClickListener(v -> {
                    if (seoUrlInput == null) return;
                    String url = seoUrlInput.getText().toString().trim();
                    if (url.isEmpty()) {
                        Toast.makeText(this, "Please enter a website URL", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Basic URL validation
                    boolean valid = android.util.Patterns.WEB_URL.matcher(url).matches();
                    if (!valid) {
                        if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                        if (seoResultText != null) {
                            seoResultText.setVisibility(View.VISIBLE);
                            seoResultText.setText("Invalid URL. Please check the website URL and try again.");
                        }
                        // Hide metric cards
                        if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                        if (seoCriticalText != null) seoCriticalText.setVisibility(View.GONE);
                        if (seoMediumText != null) seoMediumText.setVisibility(View.GONE);
                        if (seoFixesText != null) seoFixesText.setVisibility(View.GONE);
                        if (seoTimelineText != null) seoTimelineText.setVisibility(View.GONE);
                        if (seoPriorityText != null) seoPriorityText.setVisibility(View.GONE);
                        return;
                    }

                    // Clear previous results and hide metric UI until updated
                    if (seoResultText != null) {
                        seoResultText.setVisibility(View.GONE);
                        seoResultText.setText("");
                    }
                    if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                    if (seoCriticalText != null) seoCriticalText.setVisibility(View.GONE);
                    if (seoMediumText != null) seoMediumText.setVisibility(View.GONE);
                    if (seoFixesText != null) seoFixesText.setVisibility(View.GONE);
                    if (seoTimelineText != null) seoTimelineText.setVisibility(View.GONE);
                    if (seoPriorityText != null) seoPriorityText.setVisibility(View.GONE);

                    // Normalize URL (ensure scheme present)
                    String normalizedUrl = url;
                    if (!normalizedUrl.startsWith("http://") && !normalizedUrl.startsWith("https://")) {
                        normalizedUrl = "http://" + normalizedUrl;
                    }

                    // Skip preflight check - let API handle domain validation
                    analyzeSeo(normalizedUrl);
                });
            }

            // Script Click Listener
            if (generateScriptBtn != null) {
                generateScriptBtn.setOnClickListener(v -> {
                    if (scriptTopicInput == null || scriptToneInput == null) return;
                    String topic = scriptTopicInput.getText().toString().trim();
                    String tone = scriptToneInput.getText().toString().trim();
                    if (topic.isEmpty()) {
                        Toast.makeText(this, "Please enter a topic", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (tone.isEmpty()) tone = "professional";
                    generateScript(topic, tone);
                });
            }

            // Caption Click Listener
            if (generateCaptionBtn != null) {
                generateCaptionBtn.setOnClickListener(v -> {
                    if (captionPlatformInput == null || captionToneInput == null) return;
                    String platform = captionPlatformInput.getText().toString().trim();
                    String tone = captionToneInput.getText().toString().trim();
                    if (platform.isEmpty()) {
                        Toast.makeText(this, "Please enter a platform", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (tone.isEmpty()) tone = "engaging";
                    // For captions, we need a topic as well - use platform as topic if not specified
                    generateCaptions(platform, tone, platform);
                });
            }

            // Image picker
            if (captionImageButton != null) {
                captionImageButton.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("image/*");
                    startActivityForResult(Intent.createChooser(intent, "Select Image"), REQUEST_CODE_PICK_IMAGE);
                });
            }

            // Default tab
            if (seoBtn != null && scriptBtn != null && captionBtn != null) {
                selectTab(Tab.SEO);
                seoBtn.setOnClickListener(v -> selectTab(Tab.SEO));
                scriptBtn.setOnClickListener(v -> selectTab(Tab.SCRIPT));
                captionBtn.setOnClickListener(v -> selectTab(Tab.CAPTION));
            }
            android.util.Log.d("AiToolsActivity", "onCreate completed successfully");
        } catch (Exception e) {
            android.util.Log.e("AiToolsActivity", "onCreate error: " + e.getMessage(), e);
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                captionSelectedImageUri = uri;
                // Try to get a display name
                String name = "image";
                Cursor cursor = getContentResolver().query(uri, null, null, null, null);
                if (cursor != null) {
                    try {
                        int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                        if (nameIndex != -1 && cursor.moveToFirst()) {
                            name = cursor.getString(nameIndex);
                        }
                    } finally { cursor.close(); }
                }
                if (captionImageStatusText != null) captionImageStatusText.setText("Selected: " + name);
            }
        }
    }

    enum Tab { SEO, SCRIPT, CAPTION }

    private void showCaptionsPopup(List<String> captions) {
        // Display captions in a popup dialog with copy button.
        if (captions == null || captions.isEmpty()) {
            Toast.makeText(this, "No captions generated.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build caption text (one per line, numbered)
        StringBuilder captionText = new StringBuilder();
        for (int i = 0; i < captions.size(); i++) {
            captionText.append((i + 1)).append(". ").append(captions.get(i)).append("\n\n");
        }

        String allCaptions = captionText.toString().trim();

        // Create an EditText to display captions
        EditText captionDisplay = new EditText(this);
        captionDisplay.setText(allCaptions);
        captionDisplay.setTextIsSelectable(true);
        captionDisplay.setFocusable(false);
        captionDisplay.setMaxLines(15);
        captionDisplay.setVerticalScrollBarEnabled(true);
        captionDisplay.setBackground(null);
        captionDisplay.setPadding(16, 16, 16, 16);
        int scrollPad = (int) (16 * getResources().getDisplayMetrics().density);
        captionDisplay.setPadding(scrollPad, scrollPad, scrollPad, scrollPad);

        // Create AlertDialog
        new AlertDialog.Builder(this)
                .setTitle("Generated Captions")
                .setView(captionDisplay)
                .setPositiveButton("Copy All", (dialog, which) -> {
                    // Copy to clipboard
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText("Captions", allCaptions);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(AiToolsActivity.this, "Captions copied to clipboard!", Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showScriptPopup(String scriptContent) {
        // Display script in a popup dialog with copy button.
        if (scriptContent == null || scriptContent.isEmpty()) {
            Toast.makeText(this, "No script generated.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create an EditText to display script
        EditText scriptDisplay = new EditText(this);
        scriptDisplay.setText(scriptContent);
        scriptDisplay.setTextIsSelectable(true);
        scriptDisplay.setFocusable(false);
        scriptDisplay.setMaxLines(20);
        scriptDisplay.setVerticalScrollBarEnabled(true);
        scriptDisplay.setBackground(null);
        int scrollPad = (int) (16 * getResources().getDisplayMetrics().density);
        scriptDisplay.setPadding(scrollPad, scrollPad, scrollPad, scrollPad);

        // Create AlertDialog
        new AlertDialog.Builder(this)
                .setTitle("Generated Script")
                .setView(scriptDisplay)
                .setPositiveButton("Copy All", (dialog, which) -> {
                    // Copy to clipboard
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText("Script", scriptContent);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(AiToolsActivity.this, "Script copied to clipboard!", Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void selectTab(Tab tab) {
        if (seoBtn == null || scriptBtn == null || captionBtn == null) return;
        if (seoLayout == null || scriptLayout == null || captionLayout == null) return;
        
        seoBtn.setBackgroundResource(R.drawable.tab_unselected_background);
        scriptBtn.setBackgroundResource(R.drawable.tab_unselected_background);
        captionBtn.setBackgroundResource(R.drawable.tab_unselected_background);

        seoBtn.setTextColor(getColor(android.R.color.darker_gray));
        scriptBtn.setTextColor(getColor(android.R.color.darker_gray));
        captionBtn.setTextColor(getColor(android.R.color.darker_gray));

        seoLayout.setVisibility(View.GONE);
        scriptLayout.setVisibility(View.GONE);
        captionLayout.setVisibility(View.GONE);

        switch (tab) {
            case SEO:
                seoBtn.setBackgroundResource(R.drawable.tab_selected_background);
                seoBtn.setTextColor(getColor(android.R.color.white));
                seoLayout.setVisibility(View.VISIBLE);
                break;

            case SCRIPT:
                scriptBtn.setBackgroundResource(R.drawable.tab_selected_background);
                scriptBtn.setTextColor(getColor(android.R.color.white));
                scriptLayout.setVisibility(View.VISIBLE);
                break;

            case CAPTION:
                captionBtn.setBackgroundResource(R.drawable.tab_selected_background);
                captionBtn.setTextColor(getColor(android.R.color.white));
                captionLayout.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void analyzeSeo(String url) {
        if (seoProgressBar != null) seoProgressBar.setVisibility(View.VISIBLE);
        if (seoResultText != null) seoResultText.setText("");

        try {
            JSONObject body = new JSONObject();
            body.put("url", url);

            android.util.Log.d("AiToolsActivity", "SEO Request: " + body.toString());
            android.util.Log.d("AiToolsActivity", "SEO URL: " + ApiConstants.SEO_ANALYZE_URL);

            Request req = new Request.Builder()
                    .url(ApiConstants.SEO_ANALYZE_URL)
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("AiToolsActivity", "SEO Request Failed", e);
                    runOnUiThread(() -> {
                        if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                        // Hide metric card
                        if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                        if (seoCriticalText != null) seoCriticalText.setVisibility(View.GONE);
                        if (seoMediumText != null) seoMediumText.setVisibility(View.GONE);
                        if (seoFixesText != null) seoFixesText.setVisibility(View.GONE);
                        if (seoTimelineText != null) seoTimelineText.setVisibility(View.GONE);
                        if (seoPriorityText != null) seoPriorityText.setVisibility(View.GONE);
                        if (seoResultText != null) {
                            seoResultText.setVisibility(View.VISIBLE);
                            seoResultText.setText("SEO analysis failed: " + e.getMessage());
                        }
                        Toast.makeText(AiToolsActivity.this, "SEO analysis failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    android.util.Log.d("AiToolsActivity", "SEO Response: " + resp);
                    
                    try {
                        JSONObject result = new JSONObject(resp);
                        String summary = result.optString("summary", "No analysis available");
                        String score = result.optString("seo_score", "N/A");
                        
                        // Parse issues and suggestions first
                        JSONArray issuesArr = result.optJSONArray("issues");
                        JSONArray suggArr = result.optJSONArray("suggestions");
                        
                        // Check if domain unreachable — if so, show only that error
                        boolean isUnreachable = false;
                        if (issuesArr != null) {
                            for (int i = 0; i < issuesArr.length(); i++) {
                                String iss = issuesArr.optString(i, "").toLowerCase();
                                if (iss.contains("could not be reached") || iss.contains("website could not")) {
                                    isUnreachable = true;
                                    break;
                                }
                            }
                        }

                        if (isUnreachable) {
                            // Show only the "Website could not be reached" error
                            runOnUiThread(() -> {
                                if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                                // Hide metric cards
                                if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                                if (seoCriticalText != null) seoCriticalText.setVisibility(View.GONE);
                                if (seoMediumText != null) seoMediumText.setVisibility(View.GONE);
                                if (seoFixesText != null) seoFixesText.setVisibility(View.GONE);
                                if (seoTimelineText != null) seoTimelineText.setVisibility(View.GONE);
                                if (seoPriorityText != null) seoPriorityText.setVisibility(View.GONE);
                                if (seoResultText != null) {
                                    seoResultText.setVisibility(View.VISIBLE);
                                    seoResultText.setText("❌ Website could not be reached.\nPlease check the domain name, DNS, or hosting availability and try again.");
                                }
                            });
                            return;
                        }

                        List<String> issues = new ArrayList<>();
                        List<String> suggestions = new ArrayList<>();

                        if (issuesArr != null) {
                            for (int i = 0; i < issuesArr.length(); i++) {
                                String it = issuesArr.optString(i, "");
                                if (!it.isEmpty()) issues.add(it);
                            }
                        }

                        if (suggArr != null) {
                            for (int i = 0; i < suggArr.length(); i++) {
                                String s = suggArr.optString(i, "");
                                if (!s.isEmpty()) suggestions.add(s);
                            }
                        }

                        // Simple classification
                        int critical = 0;
                        for (String iss : issues) {
                            String low = iss.toLowerCase();
                            if (low.contains("missing") || low.contains("could not") || low.contains("not") || low.contains("error") || low.contains("fail")) {
                                critical++;
                            }
                        }
                        int medium = Math.max(0, issues.size() - critical);

                        // Build fixes string (top 3)
                        StringBuilder fixesBuilder = new StringBuilder();
                        if (suggestions.isEmpty()) {
                            fixesBuilder.append("- No fixes suggested\n");
                        } else {
                            for (int i = 0; i < Math.min(3, suggestions.size()); i++) {
                                fixesBuilder.append("• ").append(suggestions.get(i)).append("\n");
                            }
                        }

                        String timeline;
                        if (issues.size() < 3) timeline = "Quick";
                        else if (issues.size() < 6) timeline = "Medium";
                        else timeline = "Long";

                        String priority;
                        if (critical >= 2) priority = "🔴 HIGH - Fix immediately";
                        else if (critical == 1 || medium >= 2) priority = "🟡 MEDIUM - Schedule soon";
                        else priority = "🟢 LOW - Optimize gradually";

                        android.util.Log.d("AiToolsActivity", "SEO Score: " + score + ", issues=" + issues.size() + ", critical=" + critical);

                        final String finalScore = score;
                        final String finalSummary = summary;
                        final String finalFixes = fixesBuilder.toString();
                        final int finalCritical = critical;
                        final int finalMedium = medium;
                        final String finalTimeline = timeline;
                        final String finalPriority = priority;

                        runOnUiThread(() -> {
                            if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                            if (seoScoreText != null) {
                                seoScoreText.setText("📊 SEO Score: " + finalScore + "/100");
                                seoScoreText.setVisibility(View.VISIBLE);
                            }
                            if (seoCriticalText != null) {
                                seoCriticalText.setText("🔴 Critical: " + finalCritical);
                                seoCriticalText.setVisibility(View.VISIBLE);
                            }
                            if (seoMediumText != null) {
                                seoMediumText.setText("🟡 Medium: " + finalMedium);
                                seoMediumText.setVisibility(View.VISIBLE);
                            }
                            if (seoFixesText != null) {
                                seoFixesText.setText("🔧 Top fixes:\n" + finalFixes);
                                seoFixesText.setVisibility(View.VISIBLE);
                            }
                            if (seoTimelineText != null) {
                                seoTimelineText.setText("⏱️ Timeline: " + finalTimeline);
                                seoTimelineText.setVisibility(View.VISIBLE);
                            }
                            if (seoPriorityText != null) {
                                seoPriorityText.setText("📈 Priority: " + finalPriority);
                                seoPriorityText.setVisibility(View.VISIBLE);
                            }
                            // hide raw summary text and keep formatted metrics visible
                            if (seoResultText != null) {
                                seoResultText.setText(finalSummary);
                                seoResultText.setVisibility(View.GONE);
                            }
                        });
                    } catch (Exception ex) {
                        android.util.Log.e("AiToolsActivity", "SEO Parse Error", ex);
                        runOnUiThread(() -> {
                            if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                            // Hide metric card
                            if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                            if (seoCriticalText != null) seoCriticalText.setVisibility(View.GONE);
                            if (seoMediumText != null) seoMediumText.setVisibility(View.GONE);
                            if (seoFixesText != null) seoFixesText.setVisibility(View.GONE);
                            if (seoTimelineText != null) seoTimelineText.setVisibility(View.GONE);
                            if (seoPriorityText != null) seoPriorityText.setVisibility(View.GONE);
                            if (seoResultText != null) {
                                seoResultText.setVisibility(View.VISIBLE);
                                seoResultText.setText("Error parsing response: " + ex.getMessage());
                            }
                        });
                    }
                }
            });
        } catch (Exception ex) {
            android.util.Log.e("AiToolsActivity", "SEO Setup Error", ex);
            if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void generateScript(String topic, String tone) {
        if (scriptProgressBar != null) scriptProgressBar.setVisibility(View.VISIBLE);

        try {
            JSONObject body = new JSONObject();
            body.put("topic", topic);
            body.put("tone", tone);

            android.util.Log.d("AiToolsActivity", "Script Request: " + body.toString());
                    android.util.Log.d("AiToolsActivity", "Script URL: http://10.107.19.53:8000/generate-content");

                    Request req = new Request.Builder()
                        .url("http://10.107.19.53:8000/generate-content")
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("AiToolsActivity", "Script Request Failed", e);
                    runOnUiThread(() -> {
                        if (scriptProgressBar != null) scriptProgressBar.setVisibility(View.GONE);
                        Toast.makeText(AiToolsActivity.this, "❌ Script generation failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    android.util.Log.d("AiToolsActivity", "Script Response: " + resp);
                    
                    try {
                        JSONObject result = new JSONObject(resp);
                        String script = result.optString("script", "");
                        String content = result.optString("content", "");
                        
                        // Use 'script' if available, otherwise use 'content'
                        String finalScript = !script.isEmpty() ? script : content;
                        if (finalScript.isEmpty()) {
                            finalScript = "No script generated";
                        }
                        
                        final String displayScript = finalScript;
                        runOnUiThread(() -> {
                            if (scriptProgressBar != null) scriptProgressBar.setVisibility(View.GONE);
                            showScriptPopup(displayScript);
                        });
                    } catch (Exception ex) {
                        android.util.Log.e("AiToolsActivity", "Script Parse Error", ex);
                        runOnUiThread(() -> {
                            if (scriptProgressBar != null) scriptProgressBar.setVisibility(View.GONE);
                            Toast.makeText(AiToolsActivity.this, "Error parsing response: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        } catch (Exception ex) {
            android.util.Log.e("AiToolsActivity", "Script Setup Error", ex);
            if (scriptProgressBar != null) scriptProgressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Preflight check to ensure domain is reachable before sending to SEO API
    private void checkDomainAndAnalyze(String url) {
        if (seoProgressBar != null) seoProgressBar.setVisibility(View.VISIBLE);

        OkHttpClient shortClient = client.newBuilder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .callTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build();

        Request headReq = new Request.Builder()
                .url(url)
                .head()
                .build();

        shortClient.newCall(headReq).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e("AiToolsActivity", "Preflight HEAD failed", e);
                // Try resolving host via DNS lookup as fallback
                String host = null;
                try {
                    host = java.net.URI.create(url).getHost();
                } catch (Exception ex) {
                    android.util.Log.e("AiToolsActivity", "Host parse failed", ex);
                }

                if (host != null) {
                    // Make host effectively final for use inside lambda
                    final String hostFinal = host;
                    // DNS resolution on background thread
                    new Thread(() -> {
                        try {
                            java.net.InetAddress.getByName(hostFinal);
                            // DNS resolved, but HEAD failed — proceed to analyze (server may block HEAD)
                            runOnUiThread(() -> checkDomainGetFallback(url));
                        } catch (Exception dnsEx) {
                            runOnUiThread(() -> {
                                if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                                if (seoResultText != null) {
                                    seoResultText.setVisibility(View.VISIBLE);
                                    seoResultText.setText("Domain not reachable. Please check the domain name, DNS, or hosting and try again.");
                                }
                                if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                            });
                        }
                    }).start();
                } else {
                    runOnUiThread(() -> {
                        if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                        if (seoResultText != null) {
                            seoResultText.setVisibility(View.VISIBLE);
                            seoResultText.setText("Invalid domain. Please check the URL and try again.");
                        }
                        if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                    });
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                int code = response.code();
                response.close();
                android.util.Log.d("AiToolsActivity", "Preflight HEAD response code: " + code);
                if (code >= 200 && code < 400) {
                    // reachable
                    runOnUiThread(() -> analyzeSeo(url));
                } else if (code == 405) {
                    // HEAD not allowed — try GET fallback
                    runOnUiThread(() -> checkDomainGetFallback(url));
                } else {
                    runOnUiThread(() -> {
                        if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                        if (seoResultText != null) {
                            seoResultText.setVisibility(View.VISIBLE);
                            seoResultText.setText("Domain returned HTTP " + code + ". Please verify the domain and try again.");
                        }
                        if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                    });
                }
            }
        });
    }

    private void checkDomainGetFallback(String url) {
        OkHttpClient shortClient = client.newBuilder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .callTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build();

        Request getReq = new Request.Builder()
                .url(url)
                .get()
                .build();

        shortClient.newCall(getReq).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e("AiToolsActivity", "Preflight GET failed", e);
                runOnUiThread(() -> {
                    if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                    if (seoResultText != null) {
                        seoResultText.setVisibility(View.VISIBLE);
                        seoResultText.setText("Domain not reachable or blocked. Please check DNS/hosting and try again.");
                    }
                    if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                int code = response.code();
                response.close();
                android.util.Log.d("AiToolsActivity", "Preflight GET response code: " + code);
                if (code >= 200 && code < 400) {
                    runOnUiThread(() -> analyzeSeo(url));
                } else {
                    runOnUiThread(() -> {
                        if (seoProgressBar != null) seoProgressBar.setVisibility(View.GONE);
                        if (seoResultText != null) {
                            seoResultText.setVisibility(View.VISIBLE);
                            seoResultText.setText("Domain returned HTTP " + code + ". Please verify the domain and try again.");
                        }
                        if (seoScoreText != null) seoScoreText.setVisibility(View.GONE);
                    });
                }
            }
        });
    }

    private void generateCaptions(String platform, String tone, String topic) {
        if (captionProgressBar != null) captionProgressBar.setVisibility(View.VISIBLE);

        try {
            // Get description from UI (if available)
            String description = (captionDescriptionInput != null) ? captionDescriptionInput.getText().toString().trim() : "";

            // If an image is selected, send multipart/form-data with image + fields
            Request req;
            if (captionSelectedImageUri != null) {
                try {
                    InputStream is = getContentResolver().openInputStream(captionSelectedImageUri);
                    byte[] imageBytes = new byte[0];
                    if (is != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = is.read(buf)) != -1) {
                            baos.write(buf, 0, r);
                        }
                        imageBytes = baos.toByteArray();
                        is.close();
                    }

                    String fileName = "upload.jpg";
                    Cursor cursor = getContentResolver().query(captionSelectedImageUri, null, null, null, null);
                    if (cursor != null) {
                        try {
                            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            if (nameIndex != -1 && cursor.moveToFirst()) fileName = cursor.getString(nameIndex);
                        } finally { cursor.close(); }
                    }

                    okhttp3.RequestBody fileBody = RequestBody.create(imageBytes, MediaType.parse("image/*"));

                    okhttp3.MultipartBody.Builder mb = new okhttp3.MultipartBody.Builder().setType(okhttp3.MultipartBody.FORM);
                    mb.addFormDataPart("platform", platform);
                    mb.addFormDataPart("tone", tone);
                    mb.addFormDataPart("description", description);
                    mb.addFormDataPart("image", fileName, fileBody);

                    req = new Request.Builder()
                            .url("http://10.107.19.53:8000/generate-caption")
                            .post(mb.build())
                            .build();
                } catch (Exception ex) {
                    android.util.Log.e("AiToolsActivity", "Image read error", ex);
                    if (captionProgressBar != null) captionProgressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to read selected image.", Toast.LENGTH_LONG).show();
                    return;
                }
            } else {
                JSONObject body = new JSONObject();
                body.put("platform", platform);
                body.put("tone", tone);
                body.put("description", description);  // User's image description

                android.util.Log.d("AiToolsActivity", "Caption Request: " + body.toString());
                android.util.Log.d("AiToolsActivity", "Caption URL: http://10.107.19.53:8000/generate-caption");

                req = new Request.Builder()
                        .url("http://10.107.19.53:8000/generate-caption")
                        .post(RequestBody.create(body.toString(), JSON))
                        .build();
            }

            client.newCall(req).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    android.util.Log.e("AiToolsActivity", "Caption Request Failed", e);
                    runOnUiThread(() -> {
                        if (captionProgressBar != null) captionProgressBar.setVisibility(View.GONE);
                        Toast.makeText(AiToolsActivity.this, "Caption generation failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";
                    android.util.Log.d("AiToolsActivity", "Caption Response: " + resp);
                    
                    try {
                        JSONObject result = new JSONObject(resp);
                        JSONArray captionsArray = result.optJSONArray("captions");
                        
                        List<String> captionsList = new ArrayList<>();
                        if (captionsArray != null && captionsArray.length() > 0) {
                            for (int i = 0; i < captionsArray.length(); i++) {
                                String caption = captionsArray.optString(i, "");
                                if (!caption.isEmpty()) {
                                    captionsList.add(caption);
                                }
                            }
                        }
                        
                        final List<String> finalCaptions = captionsList;
                        runOnUiThread(() -> {
                            if (captionProgressBar != null) captionProgressBar.setVisibility(View.GONE);
                            if (!finalCaptions.isEmpty()) {
                                showCaptionsPopup(finalCaptions);
                            } else {
                                Toast.makeText(AiToolsActivity.this, "No captions generated. Try again.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception ex) {
                        android.util.Log.e("AiToolsActivity", "Caption Parse Error", ex);
                        runOnUiThread(() -> {
                            if (captionProgressBar != null) captionProgressBar.setVisibility(View.GONE);
                            Toast.makeText(AiToolsActivity.this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        } catch (Exception ex) {
            android.util.Log.e("AiToolsActivity", "Caption Setup Error", ex);
            if (captionProgressBar != null) captionProgressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
