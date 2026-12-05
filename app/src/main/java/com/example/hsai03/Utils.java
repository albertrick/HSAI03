package com.example.hsai03;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Utils {

    /**
     * Checks whether a Wi-Fi or Cellular data connection is currently available and active.
     *
     * @param context The application or activity context.
     * @return true if Wi-Fi or Cellular connection is available; false otherwise.
     */
    public static boolean isNetworkAvailable(Context context) {
        if (context == null) {
            return false;
        }

        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager == null) {
            return false;
        }

        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return false;
        }
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        if (capabilities == null) {
            return false;
        }
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
    }

    /**
     * getBytes method
     * <p> Method to convert the file to bytes
     * </p>
     *
     * @param context The context of the application/activity
     * @param fileUri The uri of the file
     * @return The byte array of the file
     */
    public static byte[] getBytes(Context context, Uri fileUri) throws IOException {
        InputStream iStream = context.getContentResolver().openInputStream(fileUri);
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
