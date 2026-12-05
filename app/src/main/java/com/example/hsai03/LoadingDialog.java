package com.example.hsai03;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

/**
 * @author      Levy Albert albert.school2015@gmail.com
 * @version     1.0
 * @since       1/12/2026
 *
 * A custom loading dialog helper class that manages the creation, display,
 * updating, and dismissal of an AlertDialog with a custom progress layout.
 */
public class LoadingDialog {
    private final String TAG = "LoadingDialog";
    private final Activity activity;
    private AlertDialog dialog;
    private TextView messageTextView;

    /**
     * Constructs a LoadingDialog instance associated with a specific Activity.
     *
     * @param activity The Activity context in which the dialog will be displayed.
     */
    public LoadingDialog(Activity activity) {
        this.activity = activity;
    }

    /**
     * Displays the loading dialog with the specified title and message.
     * If the host activity is null, finishing, or destroyed, the request is ignored.
     *
     * @param title   The title text to display on the dialog.
     * @param message The message text to display in the custom loading view.
     */
    public void show(String title, String message) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Log.w(TAG, "show/ Cannot display dialog: Activity is null, finishing, or destroyed.");
            return;
        }

        if (dialog == null) {
            try {
                AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                View view = LayoutInflater.from(activity).inflate(R.layout.dialog_loading, null);
                messageTextView = view.findViewById(R.id.loadingMessage);

                builder.setView(view);
                builder.setCancelable(false);
                dialog = builder.create();
            } catch (Exception e) {
                Log.e(TAG, "show/ Error initializing loading dialog: " + e.getMessage(), e);
                return;
            }
        }

        dialog.setTitle(title);
        if (messageTextView != null) {
            messageTextView.setText(message);
        } else {
            Log.w(TAG, "show/ messageTextView is null, message text not set.");
        }

        if (!dialog.isShowing()) {
            dialog.show();
            Log.i(TAG, "show/ Loading dialog displayed: " + title);
        }
    }

    /**
     * Updates the message text displayed in the loading dialog.
     *
     * @param newMessage The new message string to display.
     */
    public void updateMessage(String newMessage) {
        if (messageTextView != null) {
            messageTextView.setText(newMessage);
            Log.i(TAG, "updateMessage/ Message updated: " + newMessage);
        } else {
            Log.w(TAG, "updateMessage/ Cannot update message: messageTextView is null.");
        }
    }

    /**
     * Dismisses the loading dialog if it is currently being displayed.
     */
    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
            Log.i(TAG, "dismiss/ Loading dialog dismissed.");
        } else {
            Log.w(TAG, "dismiss/ Cannot dismiss dialog: Dialog is null or not showing.");
        }
    }
}
