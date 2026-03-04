package com.example.mono.ui.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserAdminAdapter extends RecyclerView.Adapter<UserAdminAdapter.UserViewHolder> {

    private List<User> users = new ArrayList<>();
    private final OnUserStatusChangedListener listener;

    // Interface dùng để callback khi thay đổi trạng thái người dùng
    public interface OnUserStatusChangedListener {
        void onStatusChanged(User user);
    }

    public UserAdminAdapter(OnUserStatusChangedListener listener) {
        this.listener = listener;
    }

    // Cập nhật danh sách người dùng
    public void setUsers(List<User> newUsers) {
        this.users.clear();
        if (newUsers != null) {
            this.users.addAll(newUsers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_admin, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail;
        SwitchCompat switchIsActive;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tv_user_full_name);
            tvUserEmail = itemView.findViewById(R.id.tv_user_email);
            switchIsActive = itemView.findViewById(R.id.switch_user_active); // ✅ ĐÃ SỬA ĐÚNG ID
        }

        void bind(User user) {
            // Gán dữ liệu hiển thị
            tvUserName.setText(user.getFullName());
            tvUserEmail.setText(user.getEmail());

            // Ngắt listener tạm thời để tránh callback lặp
            switchIsActive.setOnCheckedChangeListener(null);
            switchIsActive.setChecked(user.isActive());

            // Lắng nghe thay đổi
            switchIsActive.setOnCheckedChangeListener((buttonView, isChecked) -> {
                user.setActive(isChecked);
                if (listener != null) {
                    listener.onStatusChanged(user);
                }
            });
        }
    }
}
