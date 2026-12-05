package com.example.hsai03.activities;

import android.content.Context;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;
import com.example.hsai03.Utils;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       1/12/2026
 *
 * This Activity serves as the main entry point for the application, providing
 * an interface for the user to interact with the Gemini API using text prompts.
 * Users can input a desired language and word count, and the app will generate
 * a short story based on those parameters using the Gemini text-generation model.
 */
public class MainActivity extends MasterActivity {
    private final String TAG = "MainActivity";
    private EditText eTLanguage, eTWords;
    private TextView tVResult;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        geminiManager = GeminiManager.getInstance(this);
    }

    /**
     * Initializes the UI components by finding their respective views in the layout.
     * It also sets up scrolling capabilities for the result text view and
     * instantiates the loading dialog.
     */
    private void initViews() {
        eTLanguage = findViewById(R.id.eTLanguage);
        eTWords = findViewById(R.id.eTWords);
        tVResult = findViewById(R.id.tVResult);
        tVResult.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

    /**
     * This method is called when the user clicks the "Send Prompt" button.
     * It retrieves the language and words from the EditText fields, constructs a prompt,
     * and sends it to the Gemini AI model.
     *
     * @param view The view that was clicked.
     */
    public void textPrompt(View view) {
        if (!Utils.isNetworkAvailable(this)) {
            Log.e(TAG, "textPrompt/ No internet connection");
            tVResult.setText("Error: No internet connection");
            return;
        }
        String language = eTLanguage.getText().toString();
        String words = eTWords.getText().toString();
        if (language.isEmpty() || words.isEmpty()) {
            Log.e(TAG, "One of the fields was empty");
            String strDisplay = "Please enter both language and words.";
            tVResult.setText(strDisplay);
        } else {
            InputMethodManager imm =
                    (InputMethodManager) this.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            String prompt = "Create a story in " + language + " with " + words +
                    " words. return only the name of the story and the story.";
            loadingDialog.show("Sent Prompt", "Waiting for response...");
            geminiManager.sendTextPrompt(prompt,
                    new GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            loadingDialog.dismiss();
                            Log.i(TAG, "textPrompt/ Response Arrived OK");
                            tVResult.setText(result);
                        }

                        @Override
                        public void onFailure(Throwable error) {
                            loadingDialog.dismiss();
                            String strDisplay = "Error: " + error.getMessage();
                            Log.e(TAG, "textPrompt/ " + strDisplay);
                            tVResult.setText(strDisplay);
                        }
                    });
        }
    }

}