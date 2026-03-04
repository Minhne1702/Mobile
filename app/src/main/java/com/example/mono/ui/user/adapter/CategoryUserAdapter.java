package com.example.mono.ui.user.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.local.db.AppDatabase; // Import AppDatabase
import com.example.mono.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryUserAdapter extends RecyclerView.Adapter<CategoryUserAdapter.CategoryViewHolder> {

    private List<Category> categories = new ArrayList<>();
    private final OnCategoryActionsListener listener;

    public interface OnCategoryActionsListener {
        void onEditCategory(Category category);
        void onDeleteCategory(Category category);
    }

    public CategoryUserAdapter(OnCategoryActionsListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<Category> categories) {
        this.categories.clear();
        if (categories != null) {
            this.categories.addAll(categories);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_user, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.bind(category);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        ImageView btnEdit;
        ImageView btnDelete;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tv_user_category_name);
            btnEdit = itemView.findViewById(R.id.btn_edit_user_category);
            btnDelete = itemView.findViewById(R.id.btn_delete_user_category);

            btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                // Chỉ cho phép sửa nếu không phải danh mục mặc định
                if (position != RecyclerView.NO_POSITION && listener != null && categories.get(position).getUserId() != AppDatabase.DEFAULT_CATEGORY_USER_ID) {
                    listener.onEditCategory(categories.get(position));
                }
            });

            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                // Chỉ cho phép xóa nếu không phải danh mục mặc định
                if (position != RecyclerView.NO_POSITION && listener != null && categories.get(position).getUserId() != AppDatabase.DEFAULT_CATEGORY_USER_ID) {
                    listener.onDeleteCategory(categories.get(position));
                }
            });
        }

        void bind(Category category) {
            tvCategoryName.setText(category.getName());

            // Chỉ hiển thị nút sửa/xóa cho danh mục do người dùng tạo (userId != 0)
            if (category.getUserId() != AppDatabase.DEFAULT_CATEGORY_USER_ID) {
                btnEdit.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);
            } else {
                // Ẩn các nút hành động cho danh mục mặc định (userId == 0)
                btnEdit.setVisibility(View.GONE);
                btnDelete.setVisibility(View.GONE);
            }
        }
    }
}

