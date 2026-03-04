package com.example.mono.ui.user.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build; // Import Build
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.Transaction;
import com.example.mono.data.model.User;
import com.example.mono.ui.user.adapter.TransactionAdapter;
import com.example.mono.utils.PdfGenerator;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class StatisticsFragment extends Fragment {

    private LineChart lineChart;
    private RecyclerView rvTopSpending;
    private ImageView ivDownload;
    private MaterialButtonToggleGroup toggleGroup;
    private TransactionAdapter topSpendingAdapter;

    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private long currentUserId;
    private User currentUser;
    private List<Transaction> allTransactions = new ArrayList<>();

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    exportReport();
                } else {
                    Toast.makeText(getContext(), "Permission denied to write to storage", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();

        initViews(view);
        setupRecyclerView();
        setupViewModel();
        setupChart();

        ivDownload.setOnClickListener(v -> checkPermissionAndExport());
        setupFilterToggle();
    }

    private void initViews(View view) {
        lineChart = view.findViewById(R.id.line_chart);
        rvTopSpending = view.findViewById(R.id.rv_top_spending);
        ivDownload = view.findViewById(R.id.iv_download_report);
        toggleGroup = view.findViewById(R.id.toggle_group_filter);
    }

    private void setupRecyclerView() {
        topSpendingAdapter = new TransactionAdapter(getContext());
        rvTopSpending.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTopSpending.setAdapter(topSpendingAdapter);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        if (currentUserId != -1) {
            userViewModel.loadUserById(currentUserId);
            userViewModel.loadTransactions(currentUserId);
        }

        userViewModel.getLoggedInUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
            }
        });

        userViewModel.getUserTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;
                // Mặc định hiển thị bộ lọc theo tháng
                toggleGroup.check(R.id.btn_filter_month);
                filterAndDisplayData(Calendar.MONTH);
            }
        });
    }

    private void setupChart() {
        // ... (Giữ nguyên logic setupChart của bạn) ...
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setDrawGridBackground(false);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_light));
        xAxis.setValueFormatter(new ValueFormatter() {
            private final SimpleDateFormat mFormat = new SimpleDateFormat("dd MMM", Locale.US);
            @Override
            public String getFormattedValue(float value) {
                long millis = TimeUnit.DAYS.toMillis((long) value);
                return mFormat.format(new Date(millis));
            }
        });

        lineChart.getAxisLeft().setTextColor(ContextCompat.getColor(requireContext(), R.color.text_light));
    }

    private void setupFilterToggle() {
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return; // Chỉ xử lý khi nút được chọn

            if (checkedId == R.id.btn_filter_day) {
                filterAndDisplayData(Calendar.DAY_OF_YEAR);
            } else if (checkedId == R.id.btn_filter_week) {
                filterAndDisplayData(Calendar.WEEK_OF_YEAR);
            } else if (checkedId == R.id.btn_filter_month) {
                filterAndDisplayData(Calendar.MONTH);
            } else if (checkedId == R.id.btn_filter_year) {
                filterAndDisplayData(Calendar.YEAR);
            }
        });
    }

    private void filterAndDisplayData(int timeUnit) {
        Calendar cal = Calendar.getInstance();
        Date now = new Date();
        cal.setTime(now);

        long timeFilter;

        switch (timeUnit) {
            case Calendar.DAY_OF_YEAR:
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                timeFilter = cal.getTimeInMillis();
                break;
            case Calendar.WEEK_OF_YEAR:
                cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                timeFilter = cal.getTimeInMillis();
                break;
            case Calendar.MONTH:
                cal.set(Calendar.DAY_OF_MONTH, 1);
                timeFilter = cal.getTimeInMillis();
                break;
            case Calendar.YEAR:
                cal.set(Calendar.DAY_OF_YEAR, 1);
                timeFilter = cal.getTimeInMillis();
                break;
            default:
                timeFilter = 0;
        }

        List<Transaction> filteredTransactions = allTransactions.stream()
                .filter(t -> t.getTransactionDate().getTime() >= timeFilter)
                .collect(Collectors.toList());

        populateChart(filteredTransactions);

        List<Transaction> topExpenses = filteredTransactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .sorted((t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()))
                .limit(5)
                .collect(Collectors.toList());
        topSpendingAdapter.setTransactions(topExpenses);
    }


    private void populateChart(List<Transaction> transactions) {
        // ... (Giữ nguyên logic populateChart của bạn) ...
        if (transactions == null || transactions.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        Map<Float, Float> dailyExpenses = new TreeMap<>();
        for (Transaction t : transactions) {
            if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                float day = TimeUnit.MILLISECONDS.toDays(t.getTransactionDate().getTime());
                float amount = (float) t.getAmount();
                dailyExpenses.merge(day, amount, Float::sum);
            }
        }

        ArrayList<Entry> expenseEntries = new ArrayList<>();
        for (Map.Entry<Float, Float> mapEntry : dailyExpenses.entrySet()) {
            expenseEntries.add(new Entry(mapEntry.getKey(), mapEntry.getValue()));
        }

        if (expenseEntries.isEmpty()) {
            lineChart.clear();
            lineChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(expenseEntries, "Expenses");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.primary));
        dataSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.primary));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(0f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(ContextCompat.getColor(requireContext(), R.color.primary_light));
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.animateX(1000);
    }


    private void checkPermissionAndExport() {
        // Trên Android 10+ (API 29+), không cần xin quyền để lưu vào Downloads
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            exportReport();
            return;
        }

        // Trên Android 9 (API 28) trở xuống, cần xin quyền
        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED) {
            exportReport();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
    }

    private void exportReport() {
        if (currentUser == null || allTransactions.isEmpty()) {
            Toast.makeText(getContext(), "No data to export", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Transaction> incomes = allTransactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .collect(Collectors.toList());

        List<Transaction> expenses = allTransactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .collect(Collectors.toList());

        PdfGenerator pdfGenerator = new PdfGenerator(requireContext()); // Sửa lại constructor
        try {
            pdfGenerator.createPdf(currentUser, incomes, expenses);
            Toast.makeText(getContext(), "Report saved to Downloads folder", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to create report: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}

