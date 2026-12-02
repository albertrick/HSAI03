package com.example.hsai03;

import android.content.Context;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.FirebaseApp;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import java.util.concurrent.Executor;

public class GeminiManager {
    private final String TAG = "GeminiManager";

    private static final String MODEL_NAME = "gemini-3.5-flash-lite";
    private static boolean appCheckInstalled = false;
    private static volatile GeminiManager instance;
    private final GenerativeModelFutures model;   // המודל, בגרסה שמתאימה ל-Java
    private final Executor executor;          // התהליכון שבו תגיע התשובה

    private GeminiManager(Context context) {
        Context appContext = context.getApplicationContext();
        installAppCheck(appContext);

        GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI()).generativeModel(MODEL_NAME);
        model = GenerativeModelFutures.from(ai);
        executor = ContextCompat.getMainExecutor(appContext);
    }

    public static GeminiManager getInstance(Context context) {
        if (instance == null) {
            synchronized (GeminiManager.class) {
                if (instance == null) {
                    instance = new GeminiManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * Sends a text prompt to the Gemini model and receives a text response.
     *
     * @param prompt   The text prompt to send to the model.
     * @param callback The callback to receive the response or error.
     */
    public void sendTextPrompt(String prompt, GeminiCallback callback) {
        Content content = new Content.Builder().addText(prompt).build();

        // השליחה עצמה קורית ברקע. ה-Future הוא "קבלה" על תשובה שעוד תגיע.
        ListenableFuture<GenerateContentResponse> future = model.generateContent(content);

        Futures.addCallback(future, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                if (result == null) {
                    callback.onFailure(new Exception("Response was null"));
                    return;
                }
                String res = result.getText();
                if (res == null || res.isEmpty()) {
                    // Build a readable error message from PromptFeedback if available
                    String reason = "Empty response";
                    if (result.getPromptFeedback() != null) {
                        reason = result.getPromptFeedback().getBlockReasonMessage();
                        if (reason == null && result.getPromptFeedback().getBlockReason() != null) {
                            reason = result.getPromptFeedback().getBlockReason().getName();
                        }
                    }
                    Log.i(TAG, "Error: " + reason);
                    // Wrap the message in a new Exception (which is a Throwable)
                    callback.onFailure(new Exception("Content blocked or empty: " + reason));
                } else {
                    callback.onSuccess(res);
                }
            }

            @Override
            public void onFailure(Throwable error) {
                Log.e(TAG, "Gemini request failed", error);
                callback.onFailure(error);            }
        }, executor);
    }

    private static void installAppCheck(Context context) {
        if (appCheckInstalled) {
            return;
        }
        FirebaseApp.initializeApp(context);
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
        appCheckInstalled = true;
    }

}
