package com.example.mono.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FileUtil {

    /**
     * Sao chép file (từ thư viện ảnh) vào bộ nhớ trong riêng tư của ứng dụng.
     * Trả về đường dẫn tuyệt đối của file mới đã lưu.
     */
    public static String copyFileToInternalStorage(Context context, Uri uri) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "INV_" + timeStamp + ".jpg";

        File outputDir = context.getFilesDir(); // Thư mục /data/data/com.example.mono/files
        File outputFile = new File(outputDir, fileName);

        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(outputFile)) {

            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            return outputFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Sao chép file từ bộ nhớ trong ra thư mục Downloads công khai.
     */
    public static void saveImageToDownloads(Context context, String internalPath) {
        if (internalPath == null || internalPath.isEmpty()) {
            Toast.makeText(context, "No receipt file found", Toast.LENGTH_SHORT).show();
            return;
        }

        File internalFile = new File(internalPath);
        if (!internalFile.exists()) {
            Toast.makeText(context, "Receipt file is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = internalFile.getName();
        ContentResolver resolver = context.getContentResolver();
        OutputStream fos = null;
        Uri imageUri = null;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                imageUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri != null) {
                    fos = resolver.openOutputStream(imageUri);
                }
            } else {
                // Android 9-
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadsDir, fileName);
                fos = new FileOutputStream(file);
            }

            if (fos == null) {
                throw new IOException("Failed to create output stream.");
            }

            // Sao chép nội dung file
            try (InputStream in = new FileInputStream(internalFile)) {
                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    fos.write(buf, 0, len);
                }
            }
            Toast.makeText(context, "Receipt saved to Downloads", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Error saving receipt: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
