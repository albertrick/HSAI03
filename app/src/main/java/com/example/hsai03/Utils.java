package com.example.hsai03;

import android.content.Context;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Utils {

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
