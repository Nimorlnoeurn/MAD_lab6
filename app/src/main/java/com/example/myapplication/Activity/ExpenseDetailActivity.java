package com.example.myapplication.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;
import com.example.myapplication.models.ExpenseData;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiConfig;
import com.example.myapplication.api.ExpenseService;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ExpenseDetailActivity extends AppCompatActivity {

    private ExpenseData expense;
    private TextView tvAmount, tvCategory, tvRemark, tvCreatedBy, tvDate, tvCurrency, tvExpenseId;
    private ExpenseService expenseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        expenseService = ApiClient.getExpenseService();
        initializeViews();
        loadExpenseData();
        setupClickListeners();
    }

    private void initializeViews() {
        tvAmount = findViewById(R.id.tvAmount);
        tvCategory = findViewById(R.id.tvCategory);
        tvRemark = findViewById(R.id.tvRemark);
        tvCreatedBy = findViewById(R.id.tvCreatedBy);
        tvDate = findViewById(R.id.tvDate);
        tvCurrency = findViewById(R.id.tvCurrency);
        tvExpenseId = findViewById(R.id.tvExpenseId);
    }

    private void loadExpenseData() {
        String expenseJson = getIntent().getStringExtra("EXPENSE_DATA");
        if (expenseJson != null) {
            Gson gson = new Gson();
            expense = gson.fromJson(expenseJson, ExpenseData.class);
            displayExpenseDetails();
        } else {
            // Fallback: try to get individual extras (for backward compatibility)
            expense = new ExpenseData();
            expense.setId(getIntent().getStringExtra("expense_id"));
            expense.setAmount(getIntent().getDoubleExtra("expense_amount", 0.0));
            expense.setCategory(getIntent().getStringExtra("expense_category"));
            expense.setRemark(getIntent().getStringExtra("expense_remark"));
            expense.setCurrency(getIntent().getStringExtra("expense_currency"));

            long dateMillis = getIntent().getLongExtra("expense_date", -1);
            if (dateMillis != -1) {
                expense.setCreatedDate(new java.util.Date(dateMillis));
            }

            if (expense.getId() != null) {
                displayExpenseDetails();
            } else {
                Toast.makeText(this, "Error loading expense details", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void displayExpenseDetails() {
        if (expense == null) return;

        String amountText = String.format(Locale.getDefault(), "%.2f", expense.getAmount());
        tvAmount.setText(amountText);
        tvCategory.setText(expense.getCategory() != null ? expense.getCategory() : "No category");
        tvRemark.setText(expense.getRemark() != null ? expense.getRemark() : "No remarks");
        tvCreatedBy.setText(expense.getCreatedBy() != null ? expense.getCreatedBy() : "Unknown");
        tvCurrency.setText(expense.getCurrency() != null ? expense.getCurrency() : "USD");

        if (expense.getCreatedDate() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            tvDate.setText(dateFormat.format(expense.getCreatedDate()));
        } else {
            tvDate.setText("Unknown date");
        }

        tvExpenseId.setText(expense.getId() != null ? expense.getId() : "N/A");
    }

    private void setupClickListeners() {
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        Button btnEdit = findViewById(R.id.btnEdit);
        btnEdit.setOnClickListener(v -> editExpense());

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> deleteExpense());
    }

    private void editExpense() {
        if (expense == null) {
            Toast.makeText(this, "Expense data not available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Navigate to Edit Expense Activity
        Intent intent = new Intent(this, EditExpenseActivity.class);
        intent.putExtra("EXPENSE_DATA", new Gson().toJson(expense));
        startActivityForResult(intent, 1001); // Request code for edit
    }

    private void deleteExpense() {
        if (expense == null || expense.getId() == null) {
            Toast.makeText(this, "Cannot delete: Invalid expense data", Toast.LENGTH_SHORT).show();
            return;
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    performDelete();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performDelete() {
        // Show loading
        Toast.makeText(this, "Deleting expense...", Toast.LENGTH_SHORT).show();

        Call<Void> call = expenseService.deleteExpense(ApiConfig.DB_NAME, expense.getId());
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ExpenseDetailActivity.this, "Expense deleted successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(ExpenseDetailActivity.this, "Failed to delete expense", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ExpenseDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001 && resultCode == RESULT_OK) {
            // Expense was updated, refresh data
            if (data != null && data.hasExtra("UPDATED_EXPENSE")) {
                String updatedExpenseJson = data.getStringExtra("UPDATED_EXPENSE");
                expense = new Gson().fromJson(updatedExpenseJson, ExpenseData.class);
                displayExpenseDetails();
                Toast.makeText(this, "Expense updated successfully", Toast.LENGTH_SHORT).show();
            }
        }
    }
}