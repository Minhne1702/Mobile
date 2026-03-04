package com.example.mono.ui.user.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mono.R;
import com.example.mono.data.model.Transaction;
import com.example.mono.databinding.FragmentHomeBinding;
import com.example.mono.ui.user.activity.AddTransactionActivity;
import com.example.mono.ui.user.activity.MainActivity;
import com.example.mono.ui.user.activity.NotificationActivity;
import com.example.mono.ui.user.adapter.TransactionAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding; // Sử dụng ViewBinding
    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private TransactionAdapter transactionAdapter;
    private long currentUserId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();

        if (currentUserId == -1) {
            Toast.makeText(getContext(), R.string.error_user_not_logged_in, Toast.LENGTH_LONG).show();
            // Điều hướng về màn hình đăng nhập (nếu cần)
            return;
        }

        setupViewModel();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại dữ liệu mỗi khi người dùng quay lại màn hình này
        if (currentUserId != -1) {
            loadData();
        }
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Quan sát thông tin người dùng để hiển thị lời chào
        userViewModel.getLoggedInUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.tvGreeting.setText(getGreetingMessage());
                binding.tvUserNameHome.setText(user.getFullName());
            }
        });

        // Quan sát thông tin tài chính tổng quan
        userViewModel.getFinancialSummary().observe(getViewLifecycleOwner(), summary -> {
            if (summary != null) {
                binding.tvTotalBalance.setText(String.format(Locale.US, "$%,.2f", summary.getTotalBalance()));
                binding.tvIncome.setText(String.format(Locale.US, "$%,.2f", summary.getTotalIncome()));
                binding.tvExpense.setText(String.format(Locale.US, "$%,.2f", summary.getTotalExpense()));
            }
        });

        // Quan sát danh sách giao dịch
        userViewModel.getUserTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                // Lấy 5 giao dịch gần nhất
                List<Transaction> recentTransactions = transactions.stream().limit(5).collect(Collectors.toList());
                transactionAdapter.setTransactions(recentTransactions);
            }
        });
    }

    private void loadData() {
        userViewModel.loadUserById(currentUserId);
        userViewModel.loadFinancialSummary(currentUserId);
        userViewModel.loadTransactions(currentUserId);
    }

    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter(getContext());
        binding.rvRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRecentTransactions.setAdapter(transactionAdapter);
        binding.rvRecentTransactions.setNestedScrollingEnabled(false); // Tối ưu cho ScrollView
    }

    private void setupListeners() {
        binding.fabAddTransaction.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddTransactionActivity.class));
        });

        binding.ivNotification.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), NotificationActivity.class));
        });

        // Thêm listener cho "See all" để chuyển sang tab Wallet
        binding.tvSeeAll.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_wallet);
            }
        });
    }

    /**
     * Xác định lời chào dựa trên thời gian trong ngày.
     */
    private String getGreetingMessage() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(Calendar.HOUR_OF_DAY);

        if (timeOfDay >= 0 && timeOfDay < 12) {
            return getString(R.string.greeting_morning);
        } else if (timeOfDay >= 12 && timeOfDay < 18) {
            return getString(R.string.greeting_afternoon);
        } else if (timeOfDay >= 18 && timeOfDay < 24) {
            return getString(R.string.greeting_evening);
        } else {
            return getString(R.string.greeting_afternoon); // Mặc định
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Tránh memory leak
    }
}

