package com.example.myfinance.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfinance.R;
import com.example.myfinance.data.Expense;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseHolder> {

    private List<Expense> expenses = new ArrayList<>();
    private OnDeleteClickListener deleteListener;
    private OnItemClickListener itemClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Expense expense);
    }

    public interface OnItemClickListener {
        void onItemClick(Expense expense);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public ExpenseHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseHolder holder, int position) {
        Expense current = expenses.get(position);

        holder.txtCategory.setText(current.getCategory());
        holder.txtNote.setText(current.getNote());

        int iconRes = getCategoryIcon(current.getCategory(), current.isIncome());
        holder.imgCategory.setImageResource(iconRes);

        String amountText;
        if (current.isIncome()) {
            amountText = String.format(Locale.getDefault(), "+$%.2f", current.getAmount());
        } else {
            amountText = String.format(Locale.getDefault(), "-$%.2f", current.getAmount());
        }
        holder.txtAmount.setText(amountText);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String dateStr = dateFormat.format(new Date(current.getDate()));
        holder.txtDate.setText(dateStr);

        int colorId;
        String typeText;
        if (current.isIncome()) {
            colorId = R.color.income_green;
            typeText = "INCOME";
        } else {
            colorId = R.color.expense_red;
            typeText = "EXPENSE";
        }

        int color = ContextCompat.getColor(holder.itemView.getContext(), colorId);

        holder.typeIndicator.setBackgroundColor(color);
        holder.txtAmount.setTextColor(color);
        holder.imgCategory.setColorFilter(color);

        holder.txtType.getBackground().setTint(color);
        holder.txtType.setText(typeText);

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(current);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(current);
            }
        });
    }

    private int getCategoryIcon(String category, boolean isIncome) {
        if (isIncome) {
            return R.drawable.ic_money;
        }

        if (category == null) {
            return R.drawable.ic_category;
        }

        String cat = category.toLowerCase();

        if (cat.equals("food")) {
            return R.drawable.ic_food;
        } else if (cat.equals("transport")) {
            return R.drawable.ic_transport;
        } else if (cat.equals("bills")) {
            return R.drawable.ic_bills;
        } else if (cat.equals("entertainment")) {
            return R.drawable.ic_entertainment;
        } else if (cat.equals("shopping")) {
            return R.drawable.ic_shopping;
        } else if (cat.equals("health")) {
            return R.drawable.ic_health;
        } else {
            return R.drawable.ic_category;
        }
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
        notifyDataSetChanged();
    }

    class ExpenseHolder extends RecyclerView.ViewHolder {
        View typeIndicator;
        ImageView imgCategory;
        TextView txtCategory;
        TextView txtType;
        TextView txtNote;
        TextView txtAmount;
        TextView txtDate;
        ImageButton btnDelete;

        public ExpenseHolder(@NonNull View itemView) {
            super(itemView);
            typeIndicator = itemView.findViewById(R.id.view_type_indicator);
            imgCategory = itemView.findViewById(R.id.image_category);
            txtCategory = itemView.findViewById(R.id.text_view_category);
            txtType = itemView.findViewById(R.id.text_view_type);
            txtNote = itemView.findViewById(R.id.text_view_note);
            txtAmount = itemView.findViewById(R.id.text_view_amount);
            txtDate = itemView.findViewById(R.id.text_view_date);
            btnDelete = itemView.findViewById(R.id.button_delete);
        }
    }
}
