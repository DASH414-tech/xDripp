package com.eveningoutpost.dexdrip.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.eveningoutpost.dexdrip.utilitymodels.OkHttpWrapper;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Created by jamorham on 29/01/2016.
 */
public class WebAppHelper implements Runnable {

    // TODO probably migrate uploader here as well

    private final String TAG = "jamorham webapphelper";
    private final OkHttpClient client = OkHttpWrapper.getClient().newBuilder()
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private final Preferences.OnServiceTaskCompleted listener;
    private final String url;
    private byte[] body = new byte[0];

    public WebAppHelper(Preferences.OnServiceTaskCompleted listener, String url) {
        this.listener = listener;
        this.url = url;
    }

    @Override
    public void run() {
        try {
            Log.d(TAG, "Processing URL: " + url);
            Request request = new Request.Builder()
                    .header("User-Agent", "Mozilla/5.0 (jamorham)")
                    .header("Connection", "close")
                    .url(url)
                    .build();

            final Response response = client.newCall(request).execute();
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            body = response.body().bytes();
        } catch (Exception e) {
            Log.d(TAG, "Exception in background task: " + e.toString());
        }
        final int bodyLength = body.length;
        Log.d(TAG, "OnPostExecute: body: " + bodyLength);
        if (listener != null) {
            final byte[] resultBody = body;
            new Handler(Looper.getMainLooper()).post(() -> listener.onTaskCompleted(resultBody));
        }
    }
}
