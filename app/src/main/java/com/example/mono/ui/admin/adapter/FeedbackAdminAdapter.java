package com.example.mono.ui.admin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.Feedback;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FeedbackAdminAdapter extends RecyclerView.Adapter<FeedbackAdminAdapter.FeedbackViewHolder> {

    private List<Feedback> feedbacks = new ArrayList<>();
    private Map<Long, String> userEmailMap = new HashMap<>();
    private final OnFeedbackClickListener listener;

    public interface OnFeedbackClickListener {
        void onFeedbackClick(Feedback feedback);
    }

    public FeedbackAdminAdapter(OnFeedbackClickListener listener) {
        this.listener = listener;
    }

    public void setFeedbacks(List<Feedback> feedbacks) {
        this.feedbacks = feedbacks;
        notifyDataSetChanged();
    }

    public void setUserEmailMap(Map<Long, String> userEmailMap) {
        this.userEmailMap = userEmailMap;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feedback_admin, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        holder.bind(feedbacks.get(position));
    }

    @Override
    public int getItemCount() {
        return feedbacks.size();
    }

    class FeedbackViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle, tvMessage, tvUserEmail, tvDate, tvStatus;
        private final Context context;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            tvTitle = itemView.findViewById(R.id.tv_feedback_title);
            tvMessage = itemView.findViewById(R.id.tv_feedback_message);
            tvUserEmail = itemView.findViewById(R.id.tv_feedback_user);
            tvDate = itemView.findViewById(R.id.tv_feedback_date);
            tvStatus = itemView.findViewById(R.id.tv_feedback_status);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onFeedbackClick(feedbacks.get(position));
                }
            });
        }

        void bind(Feedback feedback) {
            tvTitle.setText(feedback.getTitle());
            tvMessage.setText(feedback.getMessage());

            String userEmail = userEmailMap.get(feedback.getUserId());
            if (userEmail != null) {
                tvUserEmail.setText(context.getString(R.string.from_user, userEmail));
            } else { 
                tvUserEmail.setText("From User ID: " + feedback.getUserId());
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            if (feedback.getCreatedAt() != null) {
                String formattedDate = sdf.format(feedback.getCreatedAt());
                tvDate.setText(formattedDate);
            }

            tvStatus.setText(feedback.getStatus());
            if ("New".equals(feedback.getStatus())) {
                tvStatus.setBackgroundResource(R.drawable.background_status_new);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.white));
            } else {
                tvStatus.setBackgroundResource(R.drawable.background_status_read);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            }
        }
    }
}

