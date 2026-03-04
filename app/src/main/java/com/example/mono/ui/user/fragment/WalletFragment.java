package com.example.mono.ui.user.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.data.model.Transaction;
import com.example.mono.ui.user.adapter.TransactionAdapter;
import com.example.mono.ui.user.adapter.UpcomingBillAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class WalletFragment extends Fragment implements UpcomingBillAdapter.OnPayButtonClickListener {

    private TextView tvTotalBalance;
    private RecyclerView rvContent;
    private TransactionAdapter transactionAdapter;
    private UpcomingBillAdapter upcomingBillAdapter;
    private TabLayout tabLayout;
    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private long currentUserId;
    private List<Transaction> allTransactions = new ArrayList<>();
    private List<RecurringTransaction> allRecurring = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();

        initViews(view);
        setupAdapters();
        setupRecyclerView();
        setupViewModel();
        setupTabs();
    }

    private void initViews(View view) {
        tvTotalBalance = view.findViewById(R.id.tv_total_balance_wallet);
        rvContent = view.findViewById(R.id.rv_content_wallet);
        tabLayout = view.findViewById(R.id.tab_layout_wallet);
    }

    private void setupAdapters() {
        transactionAdapter = new TransactionAdapter(getContext());
        upcomingBillAdapter = new UpcomingBillAdapter(this);
    }


    private void setupRecyclerView() {
        rvContent.setLayoutManager(new LinearLayoutManager(getContext()));
        // Adapter will be set in setupTabs()
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        if (currentUserId != -1) {
            userViewModel.loadFinancialSummary(currentUserId);
            userViewModel.loadTransactions(currentUserId);
            userViewModel.loadRecurringTransactions(currentUserId);
        }

        userViewModel.getFinancialSummary().observe(getViewLifecycleOwner(), summary -> {
            // THÊM KIỂM TRA NULL Ở ĐÂY
            if (summary != null && tvTotalBalance != null) {
                String balanceText = String.format(Locale.US, "$%,.2f", summary.getTotalBalance());
                tvTotalBalance.setText(balanceText);
            }
        });

        userViewModel.getUserTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;
                if (tabLayout.getSelectedTabPosition() == 0) {
                    displayTransactions();
                }
            }
        });

        userViewModel.getRecurringTransactions().observe(getViewLifecycleOwner(), recurrings -> {
            if (recurrings != null) {
                allRecurring = recurrings;
                if (tabLayout.getSelectedTabPosition() == 1) {
                    displayUpcomingBills();
                }
            }
        });
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    displayTransactions();
                } else {
                    displayUpcomingBills();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        // Display default tab
        displayTransactions();
    }

    private void displayTransactions() {
        rvContent.setAdapter(transactionAdapter);
        transactionAdapter.setTransactions(allTransactions);
    }

    private void displayUpcomingBills() {
        rvContent.setAdapter(upcomingBillAdapter);
        upcomingBillAdapter.setUpcomingBills(allRecurring);
    }

    @Override
    public void onPayClick(RecurringTransaction recurring) {
        userViewModel.markRecurringAsPaid(recurring);
    }
}

