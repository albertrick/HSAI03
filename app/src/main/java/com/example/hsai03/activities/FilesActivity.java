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
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;

import java.util.ArrayList;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       4/12/2026
 *
 * This Activity allows the user to select multiple files from the device storage
 * and sends them to the Gemini API for comparative analysis. It provides a
 * detailed comparison of the files, including their types, commonalities,
 * differences, and content analysis.
 */
public class FilesActivity extends MasterActivity {
    private final String TAG = "FilesActivity";
    private TextView tVFilesCount, tVCompare;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;
    private int filesCount;
    private ArrayList<String> strUriFiles, mimeTypes;
    private static final int FILE_PICKER_REQUEST_CODE = 401;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_files);

        initViews();

        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();

        filesCount = 0;
        strUriFiles = new ArrayList<>();
        mimeTypes = new ArrayList<>();
    }

    private void initViews() {
        tVFilesCount = findViewById(R.id.tVFilesCount);
        tVCompare = findViewById(R.id.tVCompare);
        tVCompare.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

    /**
     * filePrompt method
     * <p> Method triggered by the user clicking the "Choose File" button
     * </p>
     *
     * @param view The view that was clicked.
     */
    public void addFile(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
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
            Uri fileUri = data_back.getData();
            if (fileUri == null) {
                Log.e(TAG, "onActivityResult/ Error: Data return null");
                Toast.makeText(this, "Error: Data return null", Toast.LENGTH_LONG).show();
            } else {
                String strFileUri = fileUri.toString();
                String mimeType = getContentResolver().getType(fileUri);

                Cursor c = getContentResolver().query(fileUri, null, null, null, null);
                String line = "";
                if (c != null) {
                    c.moveToFirst();
                    @SuppressLint("Range")
                    String fileName =  c.getString(c.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                    line = "File chosen: " + fileName + "," + mimeType;
                    c.close();
                }

                filesCount++;
                strUriFiles.add(strFileUri);
                mimeTypes.add(mimeType);
                String strDisplay = "Number of files: " + filesCount + "\n" + line;
                tVFilesCount.setText(strDisplay);
            }
        }
    }

    /**
     * filesPrompt method
     * <p> Method triggered by the user clicking the "Choose File" button
     * </p>
     *
     * @param view The view that was clicked.
     */
    public void filesPrompt(View view) {
        if (filesCount != 0) {
            loadingDialog.show("Sent Prompt", "Waiting for response...");
            String prompt = getString(R.string.FILES_COMPARISON_PROMPT);
            geminiManager.sendTextWithFilesPrompt(prompt, strUriFiles, mimeTypes,
                    new GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            loadingDialog.dismiss();
                            Log.i(TAG, "filesPrompt/ Response arrived OK");
                            tVCompare.setText(result);
                        }

                        @Override
                        public void onFailure(Throwable error) {
                            loadingDialog.dismiss();
                            String strDisplay = "Error: " + error.getMessage();
                            Log.e(TAG, "onActivityResult/ " + strDisplay);
                            tVCompare.setText(strDisplay);
                        }
                    });
        } else {
            Toast.makeText(this, "No files to send", Toast.LENGTH_LONG).show();
        }
    }

}