package com.example.mono.ui.user.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.RecurringTransaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecurringAdapter extends RecyclerView.Adapter<RecurringAdapter.RecurringViewHolder> {

    private List<RecurringTransaction> recurrings = new ArrayList<>();
    private final OnRecurringInteractionListener listener;
    private Context context;

    public interface OnRecurringInteractionListener {
        void onEditRecurring(RecurringTransaction recurring);
        void onDeleteRecurring(RecurringTransaction recurring);
    }

    public RecurringAdapter(OnRecurringInteractionListener listener) {
        this.listener = listener;
    }

    public void setRecurrings(List<RecurringTransaction> recurrings) {
        this.recurrings.clear();
        if (recurrings != null) {
            this.recurrings.addAll(recurrings);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecurringViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_recurring, parent, false);
        return new RecurringViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecurringViewHolder holder, int position) {
        holder.bind(recurrings.get(position));
    }

    @Override
    public int getItemCount() {
        return recurrings.size();
    }

    class RecurringViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvDetails;

        public RecurringViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_recurring_name);
            tvAmount = itemView.findViewById(R.id.tv_recurring_amount);
            tvDetails = itemView.findViewById(R.id.tv_recurring_details);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onEditRecurring(recurrings.get(pos));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onDeleteRecurring(recurrings.get(pos));
                    return true;
                }
                return false;
            });
        }

        void bind(RecurringTransaction recurring) {
            tvName.setText(recurring.getName());

            String formattedAmount;
            int colorRes;
            if ("INCOME".equalsIgnoreCase(recurring.getType())) {
                formattedAmount = String.format(Locale.US, "+ $%.2f", recurring.getAmount());
                colorRes = R.color.green;
            } else {
                formattedAmount = String.format(Locale.US, "- $%.2f", recurring.getAmount());
                colorRes = R.color.red;
            }
            tvAmount.setText(formattedAmount);
            tvAmount.setTextColor(ContextCompat.getColor(context, colorRes));

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            String details = recurring.getFrequency() + " | Next due: " + sdf.format(recurring.getNextDueDate());
            tvDetails.setText(details);
        }
    }
}
