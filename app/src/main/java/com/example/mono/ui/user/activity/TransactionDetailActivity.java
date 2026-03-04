package com.example.mono.ui.user.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.data.model.Transaction;
import com.example.mono.ui.BaseActivity;
import com.example.mono.utils.BitmapUtil; // Import BitmapUtil
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView; // Import CardView

import java.text.SimpleDateFormat;
import java.util.Locale;

public class TransactionDetailActivity extends BaseActivity {

    public static final String EXTRA_TRANSACTION_ID = "extra_transaction_id";

    private MaterialToolbar toolbar;
    private TextView tvTransactionType, tvTransactionAmount, tvTransactionCategory, tvTransactionDate, tvTransactionNote;
    private MaterialButton btnDownloadReceipt;
    private MaterialCardView cardTransactionReceipt; // View để chụp ảnh
    private UserViewModel userViewModel;
    private long transactionId;
    private Transaction currentTransaction;

    // Trình khởi chạy để xin quyền
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    saveReceiptAsImage();
                } else {
                    Toast.makeText(this, "Permission denied to write to storage", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);
        if (transactionId == -1) {
            Toast.makeText(this, "Error: Invalid transaction ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_transaction_detail);
        tvTransactionType = findViewById(R.id.tv_detail_type);
        tvTransactionAmount = findViewById(R.id.tv_detail_amount);
        tvTransactionCategory = findViewById(R.id.tv_detail_category);
        tvTransactionDate = findViewById(R.id.tv_detail_date);
        tvTransactionNote = findViewById(R.id.tv_detail_note);
        btnDownloadReceipt = findViewById(R.id.btn_download_receipt);
        cardTransactionReceipt = findViewById(R.id.card_transaction_receipt); // Khởi tạo CardView
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Quan sát Giao dịch
        userViewModel.getSelectedTransaction().observe(this, transaction -> {
            if (transaction != null) {
                currentTransaction = transaction;
                populateTransactionData(transaction);

                if (transaction.getCategoryId() != null) {
                    userViewModel.loadCategoryById(transaction.getCategoryId());
                } else {
                    tvTransactionCategory.setText(R.string.uncategorized);
                }

                // Luôn hiển thị nút Download và gán logic mới
                btnDownloadReceipt.setVisibility(View.VISIBLE);
                btnDownloadReceipt.setOnClickListener(v -> {
                    checkPermissionAndSaveReceipt();
                });
            }
        });

        // Quan sát Danh mục
        userViewModel.getSelectedCategory().observe(this, category -> {
            if (category != null) {
                tvTransactionCategory.setText(category.getName());
            } else {
                tvTransactionCategory.setText(R.string.uncategorized);
            }
        });

        // Tải dữ liệu
        userViewModel.getTransactionById(transactionId);
    }

    private void populateTransactionData(Transaction transaction) {
        tvTransactionType.setText(transaction.getType());
        tvTransactionNote.setText(transaction.getNote());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        tvTransactionDate.setText(sdf.format(transaction.getTransactionDate()));

        String formattedAmount;
        int colorRes;

        if ("INCOME".equalsIgnoreCase(transaction.getType())) {
            formattedAmount = String.format(Locale.US, "+ $%,.2f", transaction.getAmount());
            colorRes = R.color.green;
        } else {
            formattedAmount = String.format(Locale.US, "- $%,.2f", transaction.getAmount());
            colorRes = R.color.red;
        }
        tvTransactionAmount.setText(formattedAmount);
        tvTransactionAmount.setTextColor(getResources().getColor(colorRes));
    }

    private void checkPermissionAndSaveReceipt() {
        // Trên Android 10+ (API 29+), không cần xin quyền để lưu vào Downloads
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveReceiptAsImage();
            return;
        }

        // Trên Android 9 (API 28) trở xuống, cần xin quyền
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED) {
            saveReceiptAsImage();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
    }

    private void saveReceiptAsImage() {
        if (currentTransaction == null) return;

        try {
            Bitmap bitmap = BitmapUtil.captureViewAsBitmap(cardTransactionReceipt);
            String fileName = "Mono_Receipt_" + currentTransaction.getId() + ".jpg";
            BitmapUtil.saveBitmapToDownloads(this, bitmap, fileName);
        } catch (Exception e) {
            Toast.makeText(this, "Error saving receipt: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.transaction_detail_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_edit_transaction) {
            openEditActivity();
            return true;
        } else if (itemId == R.id.action_delete_transaction) {
            showDeleteConfirmationDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openEditActivity() {
        if (currentTransaction != null) {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID_TO_EDIT, currentTransaction.getId());
            startActivity(intent);
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_transaction)
                .setMessage(R.string.delete_transaction_confirmation)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (currentTransaction != null) {
                        userViewModel.deleteTransaction(currentTransaction);
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

