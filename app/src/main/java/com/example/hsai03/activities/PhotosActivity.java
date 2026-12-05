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
import java.util.ArrayList;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       4/12/2026
 *
 * This Activity allows the user to capture multiple photos using the device camera
 * and send them as a collection to the Gemini API. It analyzes the images to
 * determine the nutritional information (carbs, proteins, fats, and calories)
 * of the dish and returns the data in a structured JSON schema.
 */
public class PhotosActivity extends MasterActivity {
    private final String TAG = "PhotosActivity";
    private TextView tVCount, tVDetails;
    private String imagePath;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;
    private int photosCount;
    private ArrayList<Bitmap> photos;

    /**
     * An ActivityResultLauncher that handles the result of the camera intent.
     * It is used as a modern replacement for the deprecated startActivityForResult method.
     * When the camera returns a successful result (Activity.RESULT_OK), this launcher:
     * 1. Decodes the captured image from the temporary file path.
     * 2. Adds the image to the photos list.
     * 3. Updates the photos count on the UI.
     */
    private final ActivityResultLauncher<Intent> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Log.i(TAG, "Image request returned OK");
                        Bitmap imageBitmap = BitmapFactory.decodeFile(imagePath);
                        if (imageBitmap != null) {
                            Log.i(TAG, "Image arrived OK");
                            photosCount++;
                            photos.add(imageBitmap);
                            Toast.makeText(PhotosActivity.this, "Photo added to photos list", Toast.LENGTH_LONG).show();
                            String strDisplay = "Number of photos: " + photosCount;
                            tVCount.setText(strDisplay);
                        } else {
                            Log.e(TAG, "Error: Arrived empty image");
                            Toast.makeText(PhotosActivity.this, "Error saving image to list.", Toast.LENGTH_LONG).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photos);

        initViews();

        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();

        photosCount = 0;
        photos = new ArrayList<>();
    }

    /**
     * Initializes the UI components by finding their respective views in the layout.
     * It also sets up scrolling capabilities for the result text view and
     * instantiates the loading dialog.
     */
    private void initViews() {
        tVCount = findViewById(R.id.tVCount);
        tVDetails = findViewById(R.id.tVDetails);
        tVDetails.setMovementMethod(new ScrollingMovementMethod());
        loadingDialog = new LoadingDialog(this);
    }

    /**
     * This method is called when the user clicks the "Add Photo" button.
     * It opens the camera to take a photo and saves it to a temporary file.
     *
     * @param view The view that was clicked.
     */
    public void addPhoto(View view) {
        String filename = "tempfile";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File imgFile = File.createTempFile(filename,".jpg",storageDir);
            imagePath = imgFile.getAbsolutePath();
            Uri imageUri = FileProvider.getUriForFile(PhotosActivity.this,"com.example.hsai03.fileprovider",imgFile);
            Intent takePicIntent = new Intent();
            takePicIntent.setAction(MediaStore.ACTION_IMAGE_CAPTURE);
            takePicIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            takePicIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,imageUri);
            if (takePicIntent.resolveActivity(getPackageManager()) != null) {
                takePictureLauncher.launch(takePicIntent);
            }
        } catch (IOException e) {
            Log.e(TAG, "addPhoto/ Error: " + e.getMessage());
            Toast.makeText(PhotosActivity.this,"Failed to create temporary file",Toast.LENGTH_LONG).show();
            throw new RuntimeException(e);
        }
    }

    /**
     * Prompting the image list to Gemini
     * <p>
     *
     * @param view The view that was clicked.
     */
    public void photosPrompt(View view) {
        if (photosCount != 0) {
            if (!Utils.isNetworkAvailable(this)) {
                Log.e(TAG, "photosPrompt/ No internet connection");
                tVDetails.setText("Error: No internet connection");
                return;
            }
            loadingDialog.show("Sent Prompt", "Waiting for response...");
            String prompt = getString(R.string.PHOTOS_PROMPT) + "\n" +
                    "return the data in the given schema:" +
                    getString(R.string.INGREDIENTS_SCHEMA);
            geminiManager.sendTextWithPhotosPrompt(prompt, photos,
                    new GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            loadingDialog.dismiss();
                            Log.i(TAG, "photosPrompt/ Response arrived OK");
                            tVDetails.setText(result);
                        }

                        @Override
                        public void onFailure(Throwable error) {
                            loadingDialog.dismiss();
                            String strDisplay = "Error: " + error.getMessage();
                            Log.e(TAG, "photosPrompt/ " + strDisplay);
                            tVDetails.setText(strDisplay);
                        }
                    });
        } else {
            Toast.makeText(this, "No photos to send", Toast.LENGTH_LONG).show();
        }
    }

}