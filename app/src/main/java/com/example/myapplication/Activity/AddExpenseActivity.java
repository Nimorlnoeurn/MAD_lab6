package com.example.myapplication.Activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiConfig;
import com.example.myapplication.api.ExpenseService;
import com.example.myapplication.models.ExpenseData;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private TextInputEditText etAmount, etRemark;
    private Spinner spinnerCategory;
    private Button btnDate, btnAddExpense;
    private Date selectedDate;
    private final Calendar calendar = Calendar.getInstance();
    private FirebaseAuth mAuth;

    // Predefined categories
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        mAuth = FirebaseAuth.getInstance();
        initializeViews();
        setupCategorySpinner();
        setupDatePicker();
        setupAddButton();
    }

    private void initializeViews() {
        etAmount = findViewById(R.id.etAmount);
        etRemark = findViewById(R.id.etRemark);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnDate = findViewById(R.id.btnDate);
        btnAddExpense = findViewById(R.id.btnAddExpense);

        selectedDate = new Date();
        updateDateButtonText();
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void setupDatePicker() {
        btnDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    selectedDate = calendar.getTime();
                    updateDateButtonText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void updateDateButtonText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        btnDate.setText(sdf.format(selectedDate));
    }

    private void setupAddButton() {
        btnAddExpense.setOnClickListener(v -> addExpense());
    }

    private void addExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String remark = etRemark.getText().toString().trim();

        // Validation
        if (amountStr.isEmpty()) {
            etAmount.setError("Amount is required");
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                return;
            }

            ExpenseData expense = new ExpenseData();
            expense.setAmount(amount);
            expense.setCurrency("USD");
            expense.setCategory(category);
            expense.setRemark(remark);
            expense.setCreatedBy(currentUser.getEmail() != null ? currentUser.getEmail() : currentUser.getUid());
            expense.setCreatedDate(selectedDate);

            // Show loading
            Toast.makeText(this, "Adding expense...", Toast.LENGTH_SHORT).show();

            // API call to add expense
            ExpenseService service = ApiClient.getExpenseService();
            Call<ExpenseData> call = service.addExpense(ApiConfig.DB_NAME, expense);

            call.enqueue(new Callback<ExpenseData>() {
                @Override
                public void onResponse(Call<ExpenseData> call, Response<ExpenseData> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(AddExpenseActivity.this, "Expense added successfully!", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(AddExpenseActivity.this, "Failed to add expense. Code: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ExpenseData> call, Throwable t) {
                    Toast.makeText(AddExpenseActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount format");
        }
    }
}