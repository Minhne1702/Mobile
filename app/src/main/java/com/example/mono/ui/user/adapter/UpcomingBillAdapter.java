package com.example.mono.ui.user.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.RecurringTransaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class UpcomingBillAdapter extends RecyclerView.Adapter<UpcomingBillAdapter.UpcomingBillViewHolder> {

    private List<RecurringTransaction> upcomingBills = new ArrayList<>();
    private final OnPayButtonClickListener listener;
    private Context context;

    public interface OnPayButtonClickListener {
        void onPayClick(RecurringTransaction recurring);
    }

    public UpcomingBillAdapter(OnPayButtonClickListener listener) {
        this.listener = listener;
    }

    public void setUpcomingBills(List<RecurringTransaction> bills) {
        this.upcomingBills.clear();
        if (bills != null) {
            this.upcomingBills.addAll(bills);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UpcomingBillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_upcoming_bill, parent, false);
        return new UpcomingBillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UpcomingBillViewHolder holder, int position) {
        holder.bind(upcomingBills.get(position));
    }

    @Override
    public int getItemCount() {
        return upcomingBills.size();
    }

    class UpcomingBillViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvStatus;
        Button btnPay;

        public UpcomingBillViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_upcoming_name);
            tvAmount = itemView.findViewById(R.id.tv_upcoming_amount);
            tvStatus = itemView.findViewById(R.id.tv_upcoming_status);
            btnPay = itemView.findViewById(R.id.btn_pay_upcoming);

            btnPay.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onPayClick(upcomingBills.get(pos));
                }
            });
        }

        void bind(RecurringTransaction recurring) {
            tvName.setText(recurring.getName());

            String formattedAmount;
            int amountColorRes;
            if ("INCOME".equalsIgnoreCase(recurring.getType())) {
                formattedAmount = String.format(Locale.US, "+ $%.2f", recurring.getAmount());
                amountColorRes = R.color.green;
            } else {
                formattedAmount = String.format(Locale.US, "- $%.2f", recurring.getAmount());
                amountColorRes = R.color.red;
            }
            tvAmount.setText(formattedAmount);
            tvAmount.setTextColor(ContextCompat.getColor(context, amountColorRes));

            if (recurring.isPaidForCurrentPeriod()) {
                tvStatus.setText(R.string.paid);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green));
                btnPay.setVisibility(View.GONE);
            } else {
                long diffInMillis = recurring.getNextDueDate().getTime() - System.currentTimeMillis();
                long daysUntilDue = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                if (daysUntilDue < 0) { // Overdue
                    tvStatus.setText(R.string.overdue);
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.red_error));
                } else if (daysUntilDue <= 7) { // Due soon
                    String dueText = context.getString(R.string.due_in_days, daysUntilDue);
                    tvStatus.setText(dueText);
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.red_error));
                    // TODO: Implement notification logic here or in ViewModel/Service
                } else { // Due later
                    String dueText = context.getString(R.string.due_in_days, daysUntilDue);
                    tvStatus.setText(dueText);
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
                }
                btnPay.setVisibility(View.VISIBLE);
            }
        }
    }
}
