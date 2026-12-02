package com.example.hsai03;

import android.app.ActivityManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hsai03.activities.ChatActivity;
import com.example.hsai03.activities.FileActivity;
import com.example.hsai03.activities.FilesActivity;
import com.example.hsai03.activities.MainActivity;
import com.example.hsai03.activities.PhotoActivity;
import com.example.hsai03.activities.PhotosActivity;

import java.util.List;

public class MasterActivity extends AppCompatActivity {
    private static final String TAG = "MasterActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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