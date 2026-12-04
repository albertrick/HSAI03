package com.example.hsai03.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       4/12/2026
 *
 * This Activity enables the user to select a file from the device storage
 * and send its byte content to the Gemini API for analysis. It provides a
 * concise summary of the file's content in Hebrew.
 */
public class FileActivity extends MasterActivity {
    private final String TAG = "FileActivity";
    private TextView tVFileData, tVSummary;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;
    private static final int FILE_PICKER_REQUEST_CODE = 401;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file);

        initViews();

        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();
    }

    private void initViews() {
        tVFileData = findViewById(R.id.tVFileData);
        tVSummary = findViewById(R.id.tVSummary);
        tVSummary.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

    /**
     * filePrompt method
     * <p> Method triggered by the user clicking the "Choose File" button
     * </p>
     *
     * @param view The view that was clicked.
     */
    public void filePrompt(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, FILE_PICKER_REQUEST_CODE);
    }

    /**
     * Prompting selected file to Gemini
     * <p>
     *
     * @param requestCode   The call sign of the intent that requested the result
     * @param resultCode    A code that symbols the status of the result of the activity
     * @param data_back     The data returned
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data_back) {
        super.onActivityResult(requestCode, resultCode, data_back);
        if ((resultCode == Activity.RESULT_OK)
                && (requestCode == FILE_PICKER_REQUEST_CODE)
                && (data_back != null)) {
            Log.i(TAG, "onActivityResult/ File request returned OK");
            Uri fileUri = data_back.getData();
            String strFileUri = fileUri.toString();
            String mimeType = getContentResolver().getType(fileUri);

            Cursor c = getContentResolver().query(fileUri, null, null, null, null);
            c.moveToFirst();
            @SuppressLint("Range")
            String fileName =  c.getString(c.getColumnIndex(OpenableColumns.DISPLAY_NAME));
            tVFileData.setText("File chosen:\n" +
                    "NAME: " + fileName + "\n" +
                    "MIME Type: " + mimeType);
            c.close();

            loadingDialog.show("Sent Prompt", "Waiting for response...");
            String prompt = getString(R.string.FILE_PROMPT);
            geminiManager.sendTextWithFilePrompt(prompt, strFileUri, mimeType,
                    new GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            loadingDialog.dismiss();
                            Log.i(TAG, "onActivityResult/ Response arrived OK");
                            tVSummary.setText(result);
                        }

                        @Override
                        public void onFailure(Throwable error) {
                            loadingDialog.dismiss();
                            Log.e(TAG, "onActivityResult/ Error: " + error.getMessage());
                            tVSummary.setText("Error: " + error.getMessage());
                        }
                    });
        }
    }
}