package com.example.mono.ui.admin.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.User;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.admin.adapter.UserAdminAdapter;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AdminUserListActivity extends BaseActivity {

    private RecyclerView rvUsers;
    private UserAdminAdapter adapter;
    private AdminViewModel adminViewModel;
    private MaterialToolbar toolbar;
    private SearchView searchView;
    private List<User> allUsers = new ArrayList<>();
    private List<User> filteredUsers = new ArrayList<>(); // Danh sách user đã lọc

    private Date startDate, endDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_list);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();
        setupSearch();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_user_list);
        rvUsers = findViewById(R.id.rv_users);
        searchView = findViewById(R.id.search_view_users);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_user_list_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_export_users) {
            showDatePickerDialogs();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupRecyclerView() {
        adapter = new UserAdminAdapter(user -> {
            adminViewModel.updateUser(user);
        });
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        adminViewModel.getAllUsers().observe(this, users -> {
            if (users != null) {
                allUsers = users;
                filteredUsers = new ArrayList<>(users);
                adapter.setUsers(filteredUsers);
            }
        });
        adminViewModel.loadAllUsers();

        // Lắng nghe kết quả tạo báo cáo
        adminViewModel.getReportGeneratedPath().observe(this, message -> {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });
    }

    private void filterUsers(String text) {
        if (text == null || text.isEmpty()) {
            filteredUsers = new ArrayList<>(allUsers);
        } else {
            String lowerCaseQuery = text.toLowerCase();
            filteredUsers = allUsers.stream()
                    .filter(user -> user.getFullName().toLowerCase().contains(lowerCaseQuery) ||
                            user.getEmail().toLowerCase().contains(lowerCaseQuery))
                    .collect(Collectors.toList());
        }
        adapter.setUsers(filteredUsers);
    }

    // --- Logic Xuất Báo cáo ---

    private void showDatePickerDialogs() {
        Calendar cal = Calendar.getInstance();

        // 1. Chọn ngày bắt đầu
        DatePickerDialog startDatePicker = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar startCal = Calendar.getInstance();
            startCal.set(year, month, day, 0, 0, 0);
            startDate = startCal.getTime();

            // 2. Chọn ngày kết thúc
            DatePickerDialog endDatePicker = new DatePickerDialog(this, (view2, year2, month2, day2) -> {
                Calendar endCal = Calendar.getInstance();
                endCal.set(year2, month2, day2, 23, 59, 59);
                endDate = endCal.getTime();

                // 3. Thực hiện xuất báo cáo
                exportFilteredUsersReport();

            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            endDatePicker.setTitle("Chọn Ngày Kết Thúc");
            endDatePicker.show();

        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        startDatePicker.setTitle("Chọn Ngày Bắt Đầu");
        startDatePicker.show();
    }

    private void exportFilteredUsersReport() {
        if (startDate == null || endDate == null) {
            Toast.makeText(this, "Please select a valid date range", Toast.LENGTH_SHORT).show();
            return;
        }
        if (filteredUsers.isEmpty()) {
            Toast.makeText(this, "No users in the filtered list to report", Toast.LENGTH_SHORT).show();
            return;
        }

        // Gọi ViewModel để tạo báo cáo
        adminViewModel.generateUserReport(filteredUsers, startDate, endDate);
    }
}

