package com.example.mono.ui.user.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.Transaction;
import com.example.mono.ui.user.activity.TransactionDetailActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();
    private final Context context;

    public TransactionAdapter(Context context) {
        this.context = context;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions.clear();
        if (transactions != null) {
            this.transactions.addAll(transactions);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(transactions.get(position));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTransactionName, tvTransactionDate, tvTransactionAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTransactionName = itemView.findViewById(R.id.tv_transaction_name);
            tvTransactionDate = itemView.findViewById(R.id.tv_transaction_date);
            tvTransactionAmount = itemView.findViewById(R.id.tv_transaction_amount);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Transaction clickedTransaction = transactions.get(position);
                    Intent intent = new Intent(context, TransactionDetailActivity.class);
                    intent.putExtra(TransactionDetailActivity.EXTRA_TRANSACTION_ID, clickedTransaction.getId());
                    context.startActivity(intent);
                }
            });
        }

        void bind(Transaction transaction) {
            // Hiển thị "Không xác định" nếu categoryId là null
            if (transaction.getCategoryId() == null) {
                tvTransactionName.setText(R.string.uncategorized);
            } else {
                // Tạm thời hiển thị Note, cần có cơ chế tra cứu tên Category
                tvTransactionName.setText(transaction.getNote());
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            tvTransactionDate.setText(sdf.format(transaction.getTransactionDate()));

            String formattedAmount;
            if ("INCOME".equalsIgnoreCase(transaction.getType())) {
                formattedAmount = String.format(Locale.US, "+ $%.2f", transaction.getAmount());
                tvTransactionAmount.setTextColor(ContextCompat.getColor(context, R.color.green));
            } else {
                formattedAmount = String.format(Locale.US, "- $%.2f", transaction.getAmount());
                tvTransactionAmount.setTextColor(ContextCompat.getColor(context, R.color.red));
            }
            tvTransactionAmount.setText(formattedAmount);
        }
    }
}

