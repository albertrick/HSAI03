package com.example.hsai03;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.hsai03.activities.ChatActivity;
import com.example.hsai03.activities.FileActivity;
import com.example.hsai03.activities.FilesActivity;
import com.example.hsai03.activities.MainActivity;
import com.example.hsai03.activities.PhotoActivity;
import com.example.hsai03.activities.PhotosActivity;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MasterActivity extends AppCompatActivity {
    private static final String TAG = "MasterActivity";
    private ConnectivityManager.NetworkCallback networkCallback;

    /**
     * An ActivityResultLauncher that handles the result of multiple permission requests.
     * It is used as a modern replacement for the deprecated onRequestPermissionsResult method.
     * When the permission request dialog returns a result, this launcher:
     * 1. Checks if camera permission (CAMERA) was granted.
     * 2. Checks if storage/media permission (READ_MEDIA_IMAGES or READ_EXTERNAL_STORAGE) was granted.
     * 3. Displays a Toast message to the user if any required permission was denied.
     */
    protected final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            Boolean cameraGranted = result.get(Manifest.permission.CAMERA);
                            if (Boolean.FALSE.equals(cameraGranted)) {
                                Toast.makeText(MasterActivity.this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                            }

                            String storagePermission = getStoragePermission();
                            Boolean storageGranted = result.get(storagePermission);
                            if (Boolean.FALSE.equals(storageGranted)) {
                                Toast.makeText(MasterActivity.this, "Storage/Images permission denied", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance());
    }

    @Override
    protected void onStart() {
        super.onStart();
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            if (networkCallback == null) {
                networkCallback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onLost(@NonNull android.net.Network network) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Log.w(TAG, "No internet connection: Wi-Fi and Cellular data are unavailable.");
                                Toast.makeText(MasterActivity.this, "No Wi-Fi or cellular data connection available", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                };
            }
            connectivityManager.registerDefaultNetworkCallback(networkCallback);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (networkCallback != null) {
            ConnectivityManager connectivityManager =
                    (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (connectivityManager != null) {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            }
        }
    }

    /**
     * Checks for required runtime permissions (Camera and Storage/Media) and requests any missing permissions.
     * <p>
     * This method evaluates whether the app has been granted:
     * 1. Camera permission (Manifest.permission.CAMERA).
     * 2. Storage/Media permission suitable for the running Android API level
     *    (READ_MEDIA_IMAGES for Android 13+ or READ_EXTERNAL_STORAGE for older versions).
     * </p>
     * Any missing permissions are aggregated into a single request list and launched via {@link #requestPermissionsLauncher}.
     */
    protected void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        // Camera permission check
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA);
        }

        // Checking photo/storage permissions based on the device version
        String storagePermission = getStoragePermission();
        if (ContextCompat.checkSelfPermission(this, storagePermission)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(storagePermission);
        }

        // Sending all missing permissions in a single, consolidated request
        if (!permissionsToRequest.isEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toArray(new String[0]));
        }
    }

    /**
     * Determines the appropriate storage/media permission string based on the Android API version.
     * <p>
     * Returns {@link Manifest.permission#READ_MEDIA_IMAGES} for Android 13+ (API 33 / TIRAMISU) and higher,
     * or {@link Manifest.permission#READ_EXTERNAL_STORAGE} for older Android versions.
     * </p>
     *
     * @return The permission manifest string relevant for the device's SDK version.
     */
    private String getStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            return Manifest.permission.READ_EXTERNAL_STORAGE;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main,menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menuText) {
            if (!(this instanceof MainActivity)) {
                Log.i(TAG, "Changing to MainActivity");
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuPhoto) {
            if (!(this instanceof PhotoActivity)) {
                Log.i(TAG, "Changing to PhotoActivity");
                Intent intent = new Intent(this, PhotoActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuPhotos) {
            if (!(this instanceof PhotosActivity)) {
                Log.i(TAG, "Changing to PhotosActivity");
                Intent intent = new Intent(this, PhotosActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuFile) {
            if (!(this instanceof FileActivity)) {
                Log.i(TAG, "Changing to FileActivity");
                Intent intent = new Intent(this, FileActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuFiles) {
            if (!(this instanceof FilesActivity)) {
                Log.i(TAG, "Changing to FilesActivity");
                Intent intent = new Intent(this, FilesActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuChat) {
            if (!(this instanceof ChatActivity)) {
                Log.i(TAG, "Changing to ChatActivity");
                Intent intent = new Intent(this, ChatActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuExit) {
            finishAffinity();
        }
        return super.onOptionsItemSelected(item);
    }
}