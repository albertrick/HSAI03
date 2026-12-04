package com.example.hsai03;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

public class LoadingDialog {
    private final String TAG = "LoadingDialog";
    private final Activity activity;
    private AlertDialog dialog;
    private TextView messageTextView;

    public LoadingDialog(Activity activity) {
        this.activity = activity;
    }

    public void show(String title, String message) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        if (dialog == null) {
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            View view = LayoutInflater.from(activity).inflate(R.layout.dialog_loading, null);
            messageTextView = view.findViewById(R.id.loadingMessage);

            builder.setView(view);
            builder.setCancelable(false);
            dialog = builder.create();
        }

        dialog.setTitle(title);
        if (messageTextView != null) {
            messageTextView.setText(message);
        }

        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    public void updateMessage(String newMessage) {
        if (messageTextView != null) {
            messageTextView.setText(newMessage);
        }
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }
}