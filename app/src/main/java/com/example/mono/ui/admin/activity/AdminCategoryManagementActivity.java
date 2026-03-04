package com.example.mono.ui.admin.activity;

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
import com.example.mono.ui.admin.adapter.CategoryAdminAdapter;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class AdminCategoryManagementActivity extends BaseActivity implements CategoryAdminAdapter.OnCategoryActionsListener {

    private RecyclerView rvCategories;
    private FloatingActionButton fabAddCategory;
    private CategoryAdminAdapter adapter;
    private AdminViewModel adminViewModel;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_category_management);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();

        fabAddCategory.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_category_management);
        rvCategories = findViewById(R.id.rv_admin_categories);
        fabAddCategory = findViewById(R.id.fab_add_admin_category);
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
        adapter = new CategoryAdminAdapter(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(adapter);
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        adminViewModel.getDefaultCategories().observe(this, categories -> {
            if (categories != null) {
                adapter.setCategories(categories);
            }
        });
        adminViewModel.loadDefaultCategories();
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
                    adminViewModel.updateCategory(category);
                } else {
                    // SỬA LỖI: Sử dụng hằng số 0L thay vì null
                    Category newCategory = new Category(categoryName, "ic_default", AppDatabase.DEFAULT_CATEGORY_USER_ID);
                    adminViewModel.insertCategory(newCategory);
                }
            } else {
                Toast.makeText(this, R.string.category_name_cannot_be_empty, Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showDeleteConfirmationDialog(final Category category) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_category)
                .setMessage(getString(R.string.delete_category_confirmation, category.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    adminViewModel.deleteCategory(category);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onEditClicked(Category category) {
        showAddEditDialog(category);
    }

    @Override
    public void onDeleteClicked(Category category) {
        showDeleteConfirmationDialog(category);
    }
}

