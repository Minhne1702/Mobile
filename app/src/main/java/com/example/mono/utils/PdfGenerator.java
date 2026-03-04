package com.example.mono.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.example.mono.data.model.Transaction;
import com.example.mono.data.model.User;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PdfGenerator {

    private final Context context;

    public PdfGenerator(Context context) {
        this.context = context;
    }

    public void createPdf(User user, List<Transaction> incomes, List<Transaction> expenses) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        int x = 40, y = 60;

        // Title
        paint.setTextSize(16f);
        paint.setColor(Color.BLACK);
        paint.setFakeBoldText(true);
        canvas.drawText("BÁO CÁO CHI TIẾT THU CHI", x, y, paint);
        paint.setFakeBoldText(false);
        y += 30;

        // User Info
        paint.setTextSize(12f);
        canvas.drawText("Họ và tên: " + user.getFullName(), x, y, paint);
        y += 20;
        canvas.drawText("Email: " + user.getEmail(), x, y, paint);
        y += 40;

        // --- Incomes Table ---
        paint.setTextSize(14f);
        paint.setFakeBoldText(true);
        canvas.drawText("Các khoản Thu nhập", x, y, paint);
        paint.setFakeBoldText(false);
        y += 25;
        y = drawTransactionTable(canvas, paint, incomes, x, y); // Draw table and update y

        // --- Expenses Table ---
        y += 30;
        paint.setTextSize(14f);
        paint.setFakeBoldText(true);
        canvas.drawText("Các khoản Chi tiêu", x, y, paint);
        paint.setFakeBoldText(false);
        y += 25;
        y = drawTransactionTable(canvas, paint, expenses, x, y); // Draw table and update y

        // --- Summary ---
        // ... (Bạn có thể thêm logic tóm tắt và so sánh ở đây) ...

        // --- Footer ---
        paint.setTextSize(10f);
        paint.setColor(Color.GRAY);
        canvas.drawText("Cảm ơn đã sử dụng Mono.", x, 800, paint);

        document.finishPage(page);

        // --- LƯU FILE BẰNG MEDIADTORE (Logic mới) ---
        String fileName = "Mono_Report_" + System.currentTimeMillis() + ".pdf";
        OutputStream fos = null;
        ContentResolver resolver = context.getContentResolver();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (uri != null) {
                fos = resolver.openOutputStream(uri);
            }
        } else {
            // Android 9 trở xuống (Cần quyền WRITE_EXTERNAL_STORAGE)
            java.io.File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            java.io.File file = new java.io.File(downloadsDir, fileName);
            fos = new java.io.FileOutputStream(file);
        }

        if (fos != null) {
            document.writeTo(fos);
            fos.close();
        } else {
            throw new IOException("Failed to create new file.");
        }
        document.close();
    }

    private int drawTransactionTable(Canvas canvas, Paint paint, List<Transaction> transactions, int startX, int startY) {
        paint.setTextSize(10f);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        int y = startY;

        // Header
        paint.setFakeBoldText(true);
        canvas.drawText("Tên giao dịch", startX, y, paint);
        canvas.drawText("Số tiền", startX + 250, y, paint);
        canvas.drawText("Ngày", startX + 350, y, paint);
        paint.setFakeBoldText(false);
        y += 20;

        for (Transaction t : transactions) {
            canvas.drawText(t.getNote(), startX, y, paint);
            canvas.drawText(String.format(Locale.US, "$%.2f", t.getAmount()), startX + 250, y, paint);
            canvas.drawText(sdf.format(t.getTransactionDate()), startX + 350, y, paint);
            y += 18;
        }
        return y; // Trả về vị trí y mới
    }
}

