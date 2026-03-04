package com.example.mono.ui.admin.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.Feedback;
import com.example.mono.data.model.User;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.admin.adapter.FeedbackAdminAdapter;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.HashMap;
import java.util.Map;

public class AdminFeedbackActivity extends BaseActivity implements FeedbackAdminAdapter.OnFeedbackClickListener {

    private RecyclerView rvFeedbacks;
    private FeedbackAdminAdapter adapter;
    private AdminViewModel adminViewModel;
    private MaterialToolbar toolbar;
    private Map<Long, String> userEmailMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_feedback);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_admin_feedback);
        rvFeedbacks = findViewById(R.id.rv_feedbacks);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        adapter = new FeedbackAdminAdapter(this);
        rvFeedbacks.setLayoutManager(new LinearLayoutManager(this));
        rvFeedbacks.setAdapter(adapter);
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);

        // Lấy danh sách người dùng để tra cứu email
        adminViewModel.getAllUsers().observe(this, users -> {
            if (users != null) {
                userEmailMap.clear();
                for (User user : users) {
                    userEmailMap.put(user.getId(), user.getEmail());
                }
                adapter.setUserEmailMap(userEmailMap);
            }
        });

        // Lấy danh sách phản hồi
        adminViewModel.getAllFeedbacks().observe(this, feedbacks -> {
            if (feedbacks != null) {
                adapter.setFeedbacks(feedbacks);
            }
        });

        // Kích hoạt việc tải dữ liệu
        adminViewModel.loadAllUsers();
        adminViewModel.loadAllFeedbacks();
    }

    @Override
    public void onFeedbackClick(Feedback feedback) {
        // Mark as read, the ViewModel will automatically reload the list
        adminViewModel.markFeedbackAsRead(feedback);

        // Open reply activity
        Intent intent = new Intent(this, AdminReplyFeedbackActivity.class);
        intent.putExtra(AdminReplyFeedbackActivity.EXTRA_FEEDBACK_ID, feedback.getId());
        intent.putExtra(AdminReplyFeedbackActivity.EXTRA_USER_ID, feedback.getUserId());
        intent.putExtra(AdminReplyFeedbackActivity.EXTRA_ORIGINAL_MESSAGE, feedback.getMessage());
        startActivity(intent);
    }
}

