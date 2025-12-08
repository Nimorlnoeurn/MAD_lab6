package com.example.myapplication.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class EditExpenseActivity extends AppCompatActivity {

    private ExpenseData expense;
    private EditText etAmount, etRemark;
    private Spinner spinnerCategory, spinnerCurrency;
    private TextView tvCreatedBy, tvCreatedDate;
    private ExpenseService expenseService;

    // Predefined categories and currencies
    private final List<String> categories = Arrays.asList(
            "Food & Dining",
            "Transportation",
            "Shopping",
            "Entertainment",
            "Bills & Utilities",
            "Healthcare",
            "Education",
            "Travel",
            "Groceries",
            "Personal Care",
            "Gifts & Donations",
            "Business",
            "Other"
    );

    private final List<String> currencies = Arrays.asList(
            "USD", "EUR", "GBP", "JPY", "INR", "CAD", "AUD"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        expenseService = ApiClient.getExpenseService();
        initializeViews();
        loadExpenseData();
        setupSpinners();
        setupClickListeners();
    }

    private void initializeViews() {
        etAmount = findViewById(R.id.etAmount);
        etRemark = findViewById(R.id.etRemark);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerCurrency = findViewById(R.id.spinnerCurrency);
        tvCreatedBy = findViewById(R.id.tvCreatedBy);
        tvCreatedDate = findViewById(R.id.tvCreatedDate);
    }

    private void loadExpenseData() {
        String expenseJson = getIntent().getStringExtra("EXPENSE_DATA");
        if (expenseJson != null) {
            Gson gson = new Gson();
            expense = gson.fromJson(expenseJson, ExpenseData.class);
            populateForm();
        } else {
            Toast.makeText(this, "Error loading expense data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupSpinners() {
        // Category spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Currency spinner
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, currencies);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCurrency.setAdapter(currencyAdapter);
    }

    private void populateForm() {
        if (expense == null) return;

        // Set amount
        etAmount.setText(String.valueOf(expense.getAmount()));

        // Set category
        if (expense.getCategory() != null) {
            int categoryPosition = categories.indexOf(expense.getCategory());
            if (categoryPosition >= 0) {
                spinnerCategory.setSelection(categoryPosition);
            }
        }

        // Set currency
        if (expense.getCurrency() != null) {
            int currencyPosition = currencies.indexOf(expense.getCurrency());
            if (currencyPosition >= 0) {
                spinnerCurrency.setSelection(currencyPosition);
            }
        }

        // Set remark
        etRemark.setText(expense.getRemark());

        // Set read-only fields
        tvCreatedBy.setText(expense.getCreatedBy() != null ? expense.getCreatedBy() : "Unknown");

        if (expense.getCreatedDate() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            tvCreatedDate.setText(dateFormat.format(expense.getCreatedDate()));
        } else {
            tvCreatedDate.setText("Unknown date");
        }
    }

    private void setupClickListeners() {
        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> finish());

        Button btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(v -> updateExpense());
    }

    private void updateExpense() {
        if (!validateForm()) {
            return;
        }

        // Get updated values
        double amount = Double.parseDouble(etAmount.getText().toString().trim());
        String category = spinnerCategory.getSelectedItem().toString();
        String currency = spinnerCurrency.getSelectedItem().toString();
        String remark = etRemark.getText().toString().trim();

        // Update expense object
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setCurrency(currency);
        expense.setRemark(remark);

        // Show loading
        Toast.makeText(this, "Updating expense...", Toast.LENGTH_SHORT).show();

        // API call to update expense
        Call<ExpenseData> call = expenseService.updateExpense(ApiConfig.DB_NAME, expense.getId(), expense);
        call.enqueue(new Callback<ExpenseData>() {
            @Override
            public void onResponse(Call<ExpenseData> call, Response<ExpenseData> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ExpenseData updatedExpense = response.body();
                    Toast.makeText(EditExpenseActivity.this, "Expense updated successfully", Toast.LENGTH_SHORT).show();

                    // Return updated expense to detail activity
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("UPDATED_EXPENSE", new Gson().toJson(updatedExpense));
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else {
                    Toast.makeText(EditExpenseActivity.this, "Failed to update expense", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ExpenseData> call, Throwable t) {
                Toast.makeText(EditExpenseActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        String amountStr = etAmount.getText().toString().trim();

        if (amountStr.isEmpty()) {
            etAmount.setError("Amount is required");
            return false;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                return false;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount format");
            return false;
        }

        return true;
    }
}