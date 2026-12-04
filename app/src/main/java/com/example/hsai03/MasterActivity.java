package com.example.hsai03;

import android.Manifest;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.pm.PackageManager;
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
    protected final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    new ActivityResultCallback<Map<String, Boolean>>() {
                        @Override
                        public void onActivityResult(Map<String, Boolean> result) {
                            Boolean cameraGranted = result.get(Manifest.permission.CAMERA);
                            if (Boolean.FALSE.equals(cameraGranted)) {
                                Toast.makeText(MasterActivity.this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                            }

                            // בדיקת הרשאת האחסון/תמונות הרלוונטית לגרסת האנדרואיד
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
        ActivityManager am = (ActivityManager) this .getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> taskInfo = am.getRunningTasks(1);
        String Actvity_Name = taskInfo.get(0).topActivity.getClassName();
        int itemId = item.getItemId();
        if (itemId == R.id.menuText) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.MainActivity")) {
                Log.i(TAG,"Changing to MainActivity");
                Intent intent = new Intent(this.getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuPhoto) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.PhotoActivity")) {
                Log.i(TAG,"Changing to PhotoActivity");
                Intent intent = new Intent(this.getApplicationContext(), PhotoActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuPhotos) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.PhotosActivity")) {
                Log.i(TAG,"Changing to PhotosActivity");
                Intent intent = new Intent(this.getApplicationContext(), PhotosActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuFile) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.FileActivity")) {
                Log.i(TAG,"Changing to FileActivity");
                Intent intent = new Intent(this.getApplicationContext(), FileActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuFiles) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.FilesActivity")) {
                Log.i(TAG,"Changing to FilesActivity");
                Intent intent = new Intent(this.getApplicationContext(), FilesActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuChat) {
            if (!Actvity_Name.equals("com.example.hsai03.activities.ChatActivity")) {
                Log.i(TAG,"Changing to ChatActivity");
                Intent intent = new Intent(this.getApplicationContext(), ChatActivity.class);
                startActivity(intent);
            }
        } else if (itemId == R.id.menuExit) {
            finishAffinity();
        }
        return super.onOptionsItemSelected(item);
    }
}