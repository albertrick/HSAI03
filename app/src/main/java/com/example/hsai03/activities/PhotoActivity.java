package com.example.hsai03.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;
import com.example.hsai03.Utils;

import java.io.File;
import java.io.IOException;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       2/12/2026
 *
 * This Activity allows the user to capture a single photo using the device camera
 * and send it to the Gemini API along with a predefined prompt. It analyzes
 * the image to identify fruits or vegetables and generates a recipe based on them.
 */
public class PhotoActivity extends MasterActivity {
    private final String TAG = "PhotoActivity";
    private ImageView iV;
    private TextView tVRecipe;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;
    private String imagePath;

    /**
     * An ActivityResultLauncher that handles the result of the camera intent.
     * It is used as a modern replacement for the deprecated startActivityForResult method.
     * When the camera returns a successful result (Activity.RESULT_OK), this launcher:
     * 1. Decodes the captured image from the temporary file path.
     * 2. Displays the image on the ImageView.
     * 3. Shows a loading dialog.
     * 4. Sends the image along with a predefined prompt to the Gemini API for analysis.
     * 5. Updates the UI with the resulting recipe or an error message.
     */
    private final ActivityResultLauncher<Intent> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Log.i(TAG, "Image request returned OK");
                        Bitmap imageBitmap = BitmapFactory.decodeFile(imagePath);
                        iV.setImageBitmap(imageBitmap);

                        if (!Utils.isNetworkAvailable(PhotoActivity.this)) {
                            Log.e(TAG, "textPrompt/ No internet connection");
                            tVRecipe.setText("Error: No internet connection");
                            return;
                        }

                        loadingDialog.show("Sent Prompt", "Waiting for response...");
                        String prompt = getString(R.string.PHOTO_PROMPT);
                        geminiManager.sendTextWithPhotoPrompt(prompt, imageBitmap,
                                new GeminiCallback() {
                                    @Override
                                    public void onSuccess(String resultStr) {
                                        loadingDialog.dismiss();
                                        Log.i(TAG, "Response arrived OK");
                                        tVRecipe.setText(resultStr);
                                    }

                                    @Override
                                    public void onFailure(Throwable error) {
                                        loadingDialog.dismiss();
                                        String strDisplay = "Error: " + error.getMessage();
                                        Log.e(TAG, "textPrompt/ " + strDisplay);
                                        tVRecipe.setText(strDisplay);
                                    }
                                });
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo);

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
        iV = findViewById(R.id.iV);
        tVRecipe = findViewById(R.id.tVRecipe);
        tVRecipe.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

    /**
     * This method is called when the user clicks the "Take Photo" button.
     * It creates a temporary file for the photo and starts the camera intent to capture the image.
     *
     * @param view The view that was clicked.
     */
    public void photoPrompt(View view) {
        String filename = "tempfile";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File imgFile = File.createTempFile(filename,".jpg",storageDir);
            imagePath = imgFile.getAbsolutePath();
            Uri imageUri = FileProvider.getUriForFile(PhotoActivity.this,"com.example.hsai03.fileprovider",imgFile);
            Intent takePicIntent = new Intent();
            takePicIntent.setAction(MediaStore.ACTION_IMAGE_CAPTURE);
            takePicIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            takePicIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, imageUri);
            if (takePicIntent.resolveActivity(getPackageManager()) != null) {
                takePictureLauncher.launch(takePicIntent);
            }
        } catch (IOException e) {
            Toast.makeText(PhotoActivity.this, "Failed to create temporary file", Toast.LENGTH_LONG).show();
            throw new RuntimeException(e);
        }
    }
}