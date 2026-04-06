package com.example.dotrybe;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;

public class ApiClient {
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface ApiCallback {
        void onSuccess(String body);
        void onFailure(String errorMessage);
    }

    public static void postJson(String url, String jsonBody, ApiCallback callback) {
        RequestBody body = RequestBody.create(jsonBody == null ? "{}" : jsonBody, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (callback != null) callback.onFailure(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    if (callback != null) callback.onFailure("HTTP " + response.code());
                    return;
                }
                String resp = response.body() != null ? response.body().string() : "";
                if (callback != null) callback.onSuccess(resp);
            }
        });
    }
}
