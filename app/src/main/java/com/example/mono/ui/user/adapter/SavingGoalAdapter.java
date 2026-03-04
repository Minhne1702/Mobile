package com.example.mono.ui.user.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.SavingGoal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SavingGoalAdapter extends RecyclerView.Adapter<SavingGoalAdapter.SavingGoalViewHolder> {

    private List<SavingGoal> goals = new ArrayList<>();

    public void setGoals(List<SavingGoal> goals) {
        this.goals.clear();
        if (goals != null) {
            this.goals.addAll(goals);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SavingGoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saving_goal, parent, false);
        return new SavingGoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavingGoalViewHolder holder, int position) {
        holder.bind(goals.get(position));
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    static class SavingGoalViewHolder extends RecyclerView.ViewHolder {
        TextView tvGoalName, tvCurrentAmount, tvTargetAmount;
        ProgressBar progressBar;

        public SavingGoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGoalName = itemView.findViewById(R.id.tv_goal_name);
            tvCurrentAmount = itemView.findViewById(R.id.tv_current_amount);
            tvTargetAmount = itemView.findViewById(R.id.tv_target_amount);
            progressBar = itemView.findViewById(R.id.progress_bar_goal);
        }

        void bind(SavingGoal goal) {
            tvGoalName.setText(goal.getGoalName());
            tvCurrentAmount.setText(String.format(Locale.US, "$%.2f", goal.getCurrentAmount()));
            tvTargetAmount.setText(String.format(Locale.US, "$%.2f", goal.getTargetAmount()));

            // Sửa lỗi logic hiển thị tiến độ
            if (goal.getTargetAmount() > 0 && goal.getCurrentAmount() > 0) {
                int progress = (int) ((goal.getCurrentAmount() / goal.getTargetAmount()) * 100);
                // Đảm bảo progress không vượt quá 100
                progressBar.setProgress(Math.min(progress, 100));
            } else {
                progressBar.setProgress(0); // Hiển thị 0% nếu số tiền <= 0
            }
        }
    }
}

