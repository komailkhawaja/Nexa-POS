package com.example.nexapos;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Talks to the PHP API. Every call runs in a background Thread and the result
 * is delivered to the Callback on the UI thread.
 */
public final class ApiClient {

    public interface Callback {
        /** Called on the UI thread with the raw JSON text sent by the server. */
        void onResponse(String body);

        /** Called on the UI thread when the server could not be reached. */
        default void onFailure() { }
    }

    /** The {"success":..., "message":...} reply of every POST. */
    public static final class Result {
        public final boolean success;
        public final String message;

        private Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static Result parse(String body) throws JSONException {
            JSONObject json = new JSONObject(body);
            return new Result(json.optBoolean("success", false),
                    json.optString("message", ""));
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long lastToastTime = 0;

    private final Context appContext;
    private final String baseUrl;

    public ApiClient(Context context) {
        appContext = context.getApplicationContext();
        baseUrl = appContext.getString(R.string.api_base_url);
    }

    public void get(String endpoint, Callback callback) {
        request("GET", endpoint, null, callback, false);
    }

    /** GET products.php; if the server cannot be reached, answer from SQLite. */
    public void getProducts(Callback callback) {
        request("GET", "products.php", null, new Callback() {
            @Override
            public void onResponse(String body) { callback.onResponse(body); }
            @Override
            public void onFailure() {
                Toast.makeText(appContext, "Offline: showing saved products", Toast.LENGTH_SHORT).show();
                callback.onResponse(new DbHelper(appContext).productsAsJson());
            }
        }, true);
    }

    public void post(String endpoint, Map<String, String> params, Callback callback) {
        request("POST", endpoint, params, callback, false);
    }

    public void showConnectionError() {
        // Several screens can fail at the same moment; show one Toast only.
        long now = System.currentTimeMillis();
        if (now - lastToastTime < 2000) return;
        lastToastTime = now;
        Toast.makeText(appContext, R.string.cannot_connect_server, Toast.LENGTH_SHORT).show();
    }

    public void showBadResponse() {
        Toast.makeText(appContext, R.string.bad_server_response, Toast.LENGTH_SHORT).show();
    }

    private void request(String method, String endpoint, Map<String, String> params,
                         Callback callback, boolean quiet) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(baseUrl + endpoint).openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(8000);
                connection.setRequestMethod(method);

                if ("POST".equals(method)) {
                    byte[] body = encode(params).getBytes(StandardCharsets.UTF_8);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type",
                            "application/x-www-form-urlencoded; charset=UTF-8");
                    connection.setFixedLengthStreamingMode(body.length);
                    try (OutputStream out = connection.getOutputStream()) {
                        out.write(body);
                    }
                }

                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP " + connection.getResponseCode());
                }
                String text = readAll(connection.getInputStream());
                if ("GET".equals(method) && "products.php".equals(endpoint)) {
                    try {
                        new DbHelper(appContext).replaceProducts(Product.listFromJson(text));
                    } catch (org.json.JSONException ignored) {
                        // the screen reports the bad reply
                    }
                }
                MAIN.post(() -> callback.onResponse(text));
            } catch (IOException exception) {
                MAIN.post(() -> {
                    if ("POST".equals(method)) {
                        Toast.makeText(appContext, "Server needed", Toast.LENGTH_SHORT).show();
                    } else if (!quiet) {
                        showConnectionError();
                    }
                    callback.onFailure();
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private static String encode(Map<String, String> params) throws IOException {
        StringBuilder builder = new StringBuilder();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (builder.length() > 0) builder.append('&');
                builder.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                        .append('=')
                        .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            }
        }
        return builder.toString();
    }

    private static String readAll(InputStream stream) throws IOException {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) text.append(line).append('\n');
        }
        return text.toString();
    }
}
