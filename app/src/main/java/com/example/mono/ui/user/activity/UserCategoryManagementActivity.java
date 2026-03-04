package com.example.mono.ui.user.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.local.db.AppDatabase; // Import AppDatabase
import com.example.mono.data.model.Category;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.adapter.CategoryUserAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class UserCategoryManagementActivity extends BaseActivity implements CategoryUserAdapter.OnCategoryActionsListener {

    private RecyclerView rvCategories;
    private FloatingActionButton fabAddCategory;
    private CategoryUserAdapter adapter;
    private UserViewModel userViewModel;
    private MaterialToolbar toolbar;
    private SessionManager sessionManager;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_category_management);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        if (currentUserId == -1) {
            Toast.makeText(this, R.string.error_user_not_logged_in, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();

        fabAddCategory.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_user_category);
        rvCategories = findViewById(R.id.rv_user_categories);
        fabAddCategory = findViewById(R.id.fab_add_user_category);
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
        adapter = new CategoryUserAdapter(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(adapter);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getUserCategories().observe(this, categories -> {
            if (categories != null) {
                adapter.setCategories(categories);
            }
        });

        userViewModel.getCategoryDeletionWarning().observe(this, category -> {
            if (category != null) {
                showInUseDeleteConfirmationDialog(category);
            }
        });

        userViewModel.loadUserCreatedCategories(currentUserId);
    }

    private void showAddEditDialog(final Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_category, null);
        builder.setView(dialogView);

        final EditText etCategoryName = dialogView.findViewById(R.id.et_category_name_dialog);

        if (category != null) {
            builder.setTitle(getString(R.string.edit_category));
            etCategoryName.setText(category.getName());
        } else {
            builder.setTitle(getString(R.string.add_new_category));
        }

        builder.setPositiveButton(getString(R.string.save), (dialog, which) -> {
            String categoryName = etCategoryName.getText().toString().trim();
            if (!TextUtils.isEmpty(categoryName)) {
                if (category != null) {
                    category.setName(categoryName);
                    userViewModel.updateCategory(category);
                } else {
                    Category newCategory = new Category(categoryName, "ic_custom", currentUserId);
                    userViewModel.insertCategory(newCategory);
                }
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showSimpleDeleteConfirmationDialog(final Category category) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_category)
                .setMessage(getString(R.string.delete_category_confirmation, category.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    userViewModel.deleteCategory(category);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showInUseDeleteConfirmationDialog(final Category category) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_category)
                .setMessage(R.string.delete_category_in_use_confirmation)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    userViewModel.forceDeleteCategory(category);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    @Override
    public void onEditCategory(Category category) {
        showAddEditDialog(category);
    }

    @Override
    public void onDeleteCategory(Category category) {
        // SỬA LỖI: Kiểm tra với hằng số 0L thay vì null
        if (category.getUserId() != AppDatabase.DEFAULT_CATEGORY_USER_ID && category.getUserId() == currentUserId) {
            showSimpleDeleteConfirmationDialog(category);
        } else {
            Toast.makeText(this, "Cannot delete default categories.", Toast.LENGTH_SHORT).show();
        }
    }
}

