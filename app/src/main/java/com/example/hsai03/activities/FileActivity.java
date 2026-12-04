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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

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

    /**
     * An ActivityResultLauncher that handles the result of the file picker intent.
     * It is used as a modern replacement for the deprecated startActivityForResult method.
     * When the file picker returns a successful result (Activity.RESULT_OK) with data, this launcher:
     * 1. Extracts the file URI and MIME type.
     * 2. Queries the content resolver to get the display name of the file.
     * 3. Displays the file details on the UI.
     * 4. Shows a loading dialog.
     * 5. Sends the file URI along with a predefined prompt to the Gemini API for analysis.
     * 6. Updates the UI with the resulting summary or an error message.
     */
    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Log.i(TAG, "File request returned OK");
                        Uri fileUri = result.getData().getData();
                        if (fileUri == null) {
                            Log.e(TAG, "Error: Data return null");
                            Toast.makeText(FileActivity.this, "Error: Data return null", Toast.LENGTH_LONG).show();
                        } else {
                            String mimeType = getContentResolver().getType(fileUri);

                            Cursor c = getContentResolver().query(fileUri, null, null, null, null);
                            if (c != null) {
                                c.moveToFirst();
                                @SuppressLint("Range")
                                String fileName = c.getString(c.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                                String strDisplay = "File chosen:\n"
                                        + "NAME: " + fileName + "\n"
                                        + "MIME Type: " + mimeType;
                                tVFileData.setText(strDisplay);
                                c.close();

                                byte[] bytes = null;
                                try {
                                    bytes = getBytes(fileUri);
                                } catch (Exception e) {
                                    Log.i(TAG, "onActivityResult/ bytes: " + e.getMessage());
                                    throw new RuntimeException(e);
                                }
                                if (bytes == null) {
                                    tVSummary.setText("Error: File is empty");
                                    return;
                                }

                                loadingDialog.show("Sent Prompt", "Waiting for response...");
                                String prompt = getString(R.string.FILE_PROMPT);
                                geminiManager.sendTextWithFilePrompt(prompt, bytes, mimeType,
                                        new GeminiCallback() {
                                            @Override
                                            public void onSuccess(String resultStr) {
                                                loadingDialog.dismiss();
                                                Log.i(TAG, "Response arrived OK");
                                                tVSummary.setText(resultStr);
                                            }

                                            @Override
                                            public void onFailure(Throwable error) {
                                                loadingDialog.dismiss();
                                                String strDisplay = "Error: " + error.getMessage();
                                                Log.e(TAG, strDisplay);
                                                tVSummary.setText(strDisplay);
                                            }
                                        });
                            }
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file);

        initViews();

        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();
    }

    /**
     * Initializes the UI components by finding their respective views in the layout.
     * It also sets up scrolling capabilities for the result text view and
     * instantiates the loading dialog.
     */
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
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        filePickerLauncher.launch(intent);
    }

    /**
     * getBytes method
     * <p> Method to convert the file to bytes
     * </p>
     *
     * @param fileUri The uri of the file
     * @return The byte array of the file
     */
    private byte[] getBytes(Uri fileUri) throws IOException {
        InputStream iStream =   getContentResolver().openInputStream(fileUri);
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        if (iStream != null) {
            len = iStream.read(buffer);
            while (len != -1) {
                byteBuffer.write(buffer, 0, len);
                len = iStream.read(buffer);
            }
            iStream.close();
        }
        return byteBuffer.toByteArray();
    }

}