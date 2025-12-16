package com.example.uhf.supabase;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseClient {
    private static final String TAG = "SupabaseClient";

    private final OkHttpClient client;
    private final Gson gson;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public SupabaseClient() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public interface SupabaseCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public static class RFIDTag {
        public String tid;
        public String epc;
        public String sku;

        public RFIDTag(String tid, String epc, String sku) {
            this.tid = tid;
            this.epc = epc;
            this.sku = sku;
        }
    }

    public void sendRFIDData(List<RFIDTag> tags, SupabaseCallback callback) {
        // Validate API key first
        if (SupabaseConfig.SUPABASE_ANON_KEY == null ||
            SupabaseConfig.SUPABASE_ANON_KEY.equals("YOUR_ANON_KEY_HERE") ||
            SupabaseConfig.SUPABASE_ANON_KEY.isEmpty()) {
            Log.e(TAG, "Supabase anon key is not configured!");
            mainHandler.post(() -> callback.onError("API key not configured. Please update SupabaseConfig.java"));
            return;
        }

        executor.execute(() -> {
            try {
                Log.d(TAG, "Preparing to send " + tags.size() + " tags to Supabase");
                String jsonData = gson.toJson(tags);
                Log.d(TAG, "JSON Data: " + jsonData);

                RequestBody body = RequestBody.create(
                    jsonData,
                    MediaType.parse("application/json; charset=utf-8")
                );

                String url = SupabaseConfig.SUPABASE_URL + "/rest/v1/" + SupabaseConfig.TABLE_NAME;
                Log.d(TAG, "Sending POST request to: " + url);

                Request request = new Request.Builder()
                    .url(url)
                    .addHeader("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer " + SupabaseConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .post(body)
                    .build();

                Response response = client.newCall(request).execute();
                int statusCode = response.code();
                Log.d(TAG, "Response code: " + statusCode);

                if (response.isSuccessful()) {
                    Log.d(TAG, "Data sent successfully!");
                    mainHandler.post(() -> callback.onSuccess("Data sent successfully"));
                } else {
                    String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                    Log.e(TAG, "Server error " + statusCode + ": " + errorBody);
                    mainHandler.post(() -> callback.onError("Server error: " + statusCode + " - " + errorBody));
                }

                response.close();

            } catch (IOException e) {
                Log.e(TAG, "Network error: " + e.getMessage(), e);
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "Error: " + e.getMessage(), e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}

