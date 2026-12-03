package com.example.hsai03.activities;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import com.example.hsai03.MasterActivity;
import com.example.hsai03.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PhotoActivity extends MasterActivity {
    private final String TAG = "PhotoActivity";
    private ImageView iV;
    private TextView tVRecipe;
    private String currentPath;
    private Bitmap imageBitmap;
    private GeminiManager geminiManager;
    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_READ_EXTERNAL_STORAGE_PERMISSION = 102;
    private static final int REQUEST_FULL_IMAGE_CAPTURE = 202;

    // 1. מחליף את onRequestPermissionsResult ומטפל בכל ההרשאות יחד
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            Boolean cameraGranted = result.get(Manifest.permission.CAMERA);
                            if (Boolean.FALSE.equals(cameraGranted)) {
                                Toast.makeText(PhotoActivity.this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                            }

                            // בדיקת הרשאת האחסון/תמונות הרלוונטית לגרסת האנדרואיד
                            String storagePermission = getStoragePermission();
                            Boolean storageGranted = result.get(storagePermission);
                            if (Boolean.FALSE.equals(storageGranted)) {
                                Toast.makeText(PhotoActivity.this, "Storage/Images permission denied", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo);

        initViews();

        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance());
        geminiManager = GeminiManager.getInstance(this);

        // 2. קריאה לבדיקה ב-onCreate במקום ב-onResume כדי למנוע לולאה אינסופית
        checkAndRequestPermissions();
    }

    private void initViews() {
        iV = findViewById(R.id.iV);
        tVRecipe = findViewById(R.id.tVRecipe);
        tVRecipe.setMovementMethod(new ScrollingMovementMethod());
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        // בדיקת הרשאת מצלמה
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA);
        }

        // בדיקת הרשאת תמונות/אחסון בהתאם לגרסת המכשיר
        String storagePermission = getStoragePermission();
        if (ContextCompat.checkSelfPermission(this, storagePermission)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(storagePermission);
        }

        // שליחת כל ההרשאות החסרות בבקשה אחת מרוכזת
        if (!permissionsToRequest.isEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toArray(new String[0]));
        }
    }

    private String getStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            return Manifest.permission.READ_EXTERNAL_STORAGE;
        }
    }

    /**
     * onRequestPermissionsResult method
     * <p> Method triggered by other activities returning result of permissions request
     * </p>
     *
     * @param requestCode the request code triggered the activity
     * @param permissions the array of permissions granted
     * @param grantResults the array of permissions granted
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
        if (requestCode == REQUEST_READ_EXTERNAL_STORAGE_PERMISSION) {
            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(this, "External storage permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * This method is called when the user clicks the "Take Photo" button.
     * It creates a temporary file for the photo and starts the camera intent to capture the image.
     *
     * @param view The view that was clicked.
     */
    public void photoPrompt(View view) {
        checkAndRequestPermissions();
        String filename = "tempfile";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File imgFile = File.createTempFile(filename,".jpg",storageDir);
            currentPath = imgFile.getAbsolutePath();
            Uri imageUri = FileProvider.getUriForFile(PhotoActivity.this,"com.example.hsai03.fileprovider",imgFile);
            Intent takePicIntent = new Intent();
            takePicIntent.setAction(MediaStore.ACTION_IMAGE_CAPTURE);
            takePicIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, imageUri);
            takePicIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if (takePicIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(takePicIntent, REQUEST_FULL_IMAGE_CAPTURE);
            }
        } catch (IOException e) {
            Toast.makeText(PhotoActivity.this, "Failed to create temporary file", Toast.LENGTH_LONG).show();
            throw new RuntimeException(e);
        }
    }

    /**
     * Prompting selected image file to Gemini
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
            imageBitmap = BitmapFactory.decodeFile(currentPath);
            iV.setImageBitmap(imageBitmap);
            ProgressDialog pD = new ProgressDialog(this);
            pD.setTitle("Sent Prompt");
            pD.setMessage("Waiting for response...");
            pD.setCancelable(false);
            pD.show();
            String prompt = getString(R.string.PHOTO_PROMPT);
            geminiManager.sendTextWithPhotoPrompt(prompt, imageBitmap,
                    new GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            pD.dismiss();
                            tVRecipe.setText(result);
                        }

                        @Override
                        public void onFailure(Throwable error) {
                            pD.dismiss();
                            tVRecipe.setText("Error: " + error.getMessage());
                            Log.e(TAG, "onActivityResult/ Error: " + error.getMessage());
                        }
                    });
        }
    }
}