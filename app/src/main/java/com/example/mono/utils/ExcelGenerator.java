package com.example.mono.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.example.mono.data.model.User;
import com.opencsv.CSVWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExcelGenerator {

    private Context context;

    public ExcelGenerator(Context context) {
        this.context = context;
    }

    /**
     * Tạo báo cáo cho danh sách User được chọn.
     * Cần một lớp lồng tĩnh hoặc lớp riêng để chứa dữ liệu tổng hợp.
     */
    public static class UserReportData {
        public User user;
        public int incomeTxnCount;
        public int expenseTxnCount;
        public int totalTxnCount;
        public int customCategoryCount;
        public int savingGoalCount;
        // Thêm các trường khác nếu cần

        public UserReportData(User user) {
            this.user = user;
        }
    }

    public void createUserReport(List<UserReportData> reportDataList, String startDate, String endDate) throws IOException {
        String fileName = "Mono_User_Report_" + System.currentTimeMillis() + ".csv";
        OutputStream fos = getFileOutputStream(fileName);
        if (fos == null) throw new IOException("Failed to create file output stream.");

        CSVWriter writer = new CSVWriter(new OutputStreamWriter(fos));

        // 1. Viết tiêu đề báo cáo
        writer.writeNext(new String[]{"Báo cáo Người dùng Mono"});
        writer.writeNext(new String[]{"Từ ngày:", startDate, "Đến ngày:", endDate});
        writer.writeNext(new String[]{}); // Dòng trống

        // 2. Viết tiêu đề cột (Headers)
        String[] headers = {
                "UserID",
                "Email",
                "TrangThai",
                "NgayThamGia",
                "LanDangNhapCuoi",
                "SoGiaoDichThu",
                "SoGiaoDichChi",
                "TongSoGiaoDich",
                "SoDanhMucTuyChinh",
                "SoMucTieuTietKiem"
        };
        writer.writeNext(headers);

        // 3. Viết dữ liệu
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        for (UserReportData data : reportDataList) {
            User user = data.user;
            List<String> row = new ArrayList<>();
            row.add(String.valueOf(user.getId()));
            row.add(user.getEmail());
            row.add(user.isActive() ? "Active" : "Locked");
            row.add(user.getJoinDate() != null ? sdf.format(user.getJoinDate()) : "N/A");
            row.add("N/A"); // Placeholder for Last Login
            row.add(String.valueOf(data.incomeTxnCount));
            row.add(String.valueOf(data.expenseTxnCount));
            row.add(String.valueOf(data.totalTxnCount));
            row.add(String.valueOf(data.customCategoryCount));
            row.add(String.valueOf(data.savingGoalCount));
            writer.writeNext(row.toArray(new String[0]));
        }

        writer.close();
        fos.close();
    }

    /**
     * Tạo báo cáo tổng thể.
     * Cần một lớp lồng tĩnh hoặc lớp riêng để chứa dữ liệu.
     */
    public static class DailySummaryReportData {
        public String date;
        public int newUsers;
        public int activeUsers;
        public int incomeTxns;
        public int expenseTxns;
        public int totalTxns;
        public int newFeedbacks;

        public DailySummaryReportData(String date) {
            this.date = date;
        }
    }


    public void createDailySummaryReport(List<DailySummaryReportData> summaryList, String startDate, String endDate) throws IOException {
        String fileName = "Mono_Daily_Summary_" + System.currentTimeMillis() + ".csv";
        OutputStream fos = getFileOutputStream(fileName);
        if (fos == null) throw new IOException("Failed to create file output stream.");

        CSVWriter writer = new CSVWriter(new OutputStreamWriter(fos));

        // 1. Viết tiêu đề báo cáo
        writer.writeNext(new String[]{"Báo cáo Tổng quan Hoạt động Mono"});
        writer.writeNext(new String[]{"Từ ngày:", startDate, "Đến ngày:", endDate});
        writer.writeNext(new String[]{}); // Dòng trống

        // 2. Viết tiêu đề cột (Headers)
        String[] headers = {
                "Ngay",
                "SoNguoiDungMoi",
                "SoNguoiDungHoatDong",
                "SoGiaoDichThu",
                "SoGiaoDichChi",
                "TongSoGiaoDich",
                "SoPhanHoiMoi"
        };
        writer.writeNext(headers);

        // 3. Viết dữ liệu
        for (DailySummaryReportData data : summaryList) {
            String[] row = {
                    data.date,
                    String.valueOf(data.newUsers),
                    String.valueOf(data.activeUsers),
                    String.valueOf(data.incomeTxns),
                    String.valueOf(data.expenseTxns),
                    String.valueOf(data.totalTxns),
                    String.valueOf(data.newFeedbacks)
            };
            writer.writeNext(row);
        }

        writer.close();
        fos.close();
    }


    /**
     * Sử dụng MediaStore API (cho Android 10+) hoặc bộ nhớ ngoài cũ (cho Android 9-)
     * để lấy một OutputStream có thể ghi file vào thư mục Downloads.
     */
    private OutputStream getFileOutputStream(String fileName) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        OutputStream fos;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (uri == null) {
                throw new IOException("Failed to create new MediaStore entry.");
            }
            fos = resolver.openOutputStream(uri);
        } else {
            // Android 9 trở xuống (Cần quyền WRITE_EXTERNAL_STORAGE)
            java.io.File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            java.io.File file = new java.io.File(downloadsDir, fileName);
            fos = new java.io.FileOutputStream(file);
        }
        return fos;
    }
}
