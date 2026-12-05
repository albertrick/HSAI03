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

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;
import com.example.hsai03.Utils;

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
    private ArrayList<byte[]> bytesArrayFiles;
    private ArrayList<String> mimeTypes;

    /**
     * An ActivityResultLauncher that handles the result of the file picker intent.
     * It is used as a modern replacement for the deprecated startActivityForResult method.
     * When the file picker returns a successful result (Activity.RESULT_OK) with data, this launcher:
     * 1. Extracts the file URI and MIME type.
     * 2. Queries the content resolver to get the display name of the file.
     * 3. Converts the file to a byte array.
     * 4. Adds the file byte array and MIME type to their respective lists for comparison.
     * 5. Updates the file count and file details on the UI.
     */
    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri fileUri = result.getData().getData();
                        if (fileUri == null) {
                            Log.e(TAG, "onActivityResult/ Error: Data return null");
                            Toast.makeText(FilesActivity.this, "Error: Data return null", Toast.LENGTH_LONG).show();
                        } else {
                            String mimeType = getContentResolver().getType(fileUri);

                            Cursor c = getContentResolver().query(fileUri, null, null, null, null);
                            String line = "";
                            if (c != null) {
                                c.moveToFirst();
                                @SuppressLint("Range")
                                String fileName = c.getString(c.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                                line = "File chosen: " + fileName + "," + mimeType;
                                c.close();
                            }

                            byte[] bytes;
                            try {
                                bytes = Utils.getBytes(FilesActivity.this, fileUri);
                            } catch (Exception e) {
                                Log.e(TAG, "onActivityResult/ bytes: " + e.getMessage());
                                throw new RuntimeException(e);
                            }
                            if (bytes.length == 0) {
                                Log.e(TAG, "onActivityResult/ bytes: Error: File is empty");
                                Toast.makeText(FilesActivity.this, "Error: File is empty", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            filesCount++;
                            bytesArrayFiles.add(bytes);
                            mimeTypes.add(mimeType);
                            String strDisplay = "Number of files: " + filesCount + "\n" + line;
                            tVFilesCount.setText(strDisplay);
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_files);

        initViews();

        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();

        filesCount = 0;
        bytesArrayFiles = new ArrayList<>();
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
        filePickerLauncher.launch(intent);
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
            if (!Utils.isNetworkAvailable(this)) {
                Log.e(TAG, "filesPrompt/ No internet connection");
                tVCompare.setText("Error: No internet connection");
                return;
            }
            loadingDialog.show("Sent Prompt", "Waiting for response...");
            String prompt = getString(R.string.FILES_COMPARISON_PROMPT);
            geminiManager.sendTextWithFilesPrompt(prompt, bytesArrayFiles, mimeTypes,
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