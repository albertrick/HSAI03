package com.example.hsai03.activities;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hsai03.GeminiCallback;
import com.example.hsai03.GeminiManager;
import com.example.hsai03.LoadingDialog;
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class PhotosActivity extends MasterActivity {
    private final String TAG = "PhotosActivity";
    private TextView tVCount, tVDetails;
    private String imagePath;
    private Bitmap imageBitmap;
    private LoadingDialog loadingDialog;
    private GeminiManager geminiManager;
    private int photosCount;
    private ArrayList<Bitmap> photos;
    private static final int REQUEST_FULL_IMAGE_CAPTURE = 202;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photos);

        initViews();

        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck
                .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
        geminiManager = GeminiManager.getInstance(this);

        checkAndRequestPermissions();

        photosCount = 0;
        photos = new ArrayList<>();
    }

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
            takePicIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,imageUri);
            if (takePicIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(takePicIntent, REQUEST_FULL_IMAGE_CAPTURE);
            }
        } catch (IOException e) {
            Log.e(TAG, "addPhoto/ Error: " + e.getMessage());
            Toast.makeText(PhotosActivity.this,"Failed to create temporary file",Toast.LENGTH_LONG);
            throw new RuntimeException(e);
        }
    }

    /**
     * Add selected image file to image list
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
                && (requestCode == REQUEST_FULL_IMAGE_CAPTURE)) {
            Log.i(TAG, "onActivityResult/ Image request returned OK");
            imageBitmap = BitmapFactory.decodeFile(imagePath);
            if (imageBitmap != null) {
                Log.i(TAG, "onActivityResult/ Image arrived OK");
                photosCount++;
                photos.add(imageBitmap);
                Toast.makeText(this, "Photo added to photos list", Toast.LENGTH_LONG).show();
                tVCount.setText("Number of photos: " + photosCount);
            } else {
                Log.e(TAG, "onActivityResult/ Error: Arrived empty image");
                Toast.makeText(this, "Error saving image to list.", Toast.LENGTH_LONG).show();
            }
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
                            Log.e(TAG, "photosPrompt/ Error: " + error.getMessage());
                            tVDetails.setText("Error: " + error.getMessage());
                        }
                    });
        } else {
            Toast.makeText(this, "No photos to send", Toast.LENGTH_LONG).show();
        }
    }

}