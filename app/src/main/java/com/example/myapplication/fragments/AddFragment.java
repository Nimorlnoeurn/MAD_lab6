package com.example.myapplication.fragments;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.Activity.NewCategoryActivity;
import com.example.myapplication.R;
import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.models.Category;
import com.example.myapplication.models.ExpenseData;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiConfig;
import com.example.myapplication.api.ExpenseService;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddFragment extends Fragment {

    private TextInputEditText etAmount, etRemark;
    private Spinner spinnerCategory;
    private Button btnDate, btnAddExpense;
    private ImageButton btnAddCategory;

    private final Calendar calendar = Calendar.getInstance();
    private Date selectedDate;

    private ActivityResultLauncher<Intent> addCategoryLauncher;
    private static final String[] KHMER_MONTHS = {
            "មករា", "កុម្ភៈ", "មីនា", "មេសា",
            "ឧសភា", "មិថុនា", "កក្កដា", "សីហា",
            "កញ្ញា", "តុលា", "វិច្ឆិកា", "ធ្នូ"
    };

    private String toKhmerNumber(int number) {
        String[] khmerDigits = {"០","១","២","៣","៤","៥","៦","៧","៨","៩"};
        StringBuilder result = new StringBuilder();
        for (char c : String.valueOf(number).toCharArray()) {
            result.append(khmerDigits[c - '0']);
        }
        return result.toString();
    }

    private String formatKhmerDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);

        String day = toKhmerNumber(cal.get(Calendar.DAY_OF_MONTH));
        String month = KHMER_MONTHS[cal.get(Calendar.MONTH)];
        String year = toKhmerNumber(cal.get(Calendar.YEAR));

        return day + " " + month + " " + year;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_expense, container, false);

        // Bind views
        etAmount = view.findViewById(R.id.etAmount);
        etRemark = view.findViewById(R.id.etRemark);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        btnDate = view.findViewById(R.id.btnDate);
        btnAddExpense = view.findViewById(R.id.btnAddExpense);
        btnAddCategory = view.findViewById(R.id.btnAddCategory);

        setupCategoryLauncher();
        loadCategoriesFromDb();
        setupDatePicker();
        setupAddButton();

        btnAddCategory.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), NewCategoryActivity.class);
            addCategoryLauncher.launch(intent);
        });

        return view;
    }

    // Launcher to get new category result
    // In AddFragment.java
    private void setupCategoryLauncher() {
        addCategoryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String newCategory = result.getData().getStringExtra("category_name");
                        if (newCategory != null && !newCategory.isEmpty()) {
                            // Refresh the spinner with all categories from database
                            loadCategoriesFromDb();

                            // Optionally select the new category
                            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();
                            if (adapter != null) {
                                int position = adapter.getPosition(newCategory);
                                if (position >= 0) {
                                    spinnerCategory.setSelection(position);
                                }
                            }
                        }
                    }
                }
        );
    }

    // Load categories from Room database
    private void loadCategoriesFromDb() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        List<Category> categories = db.categoryDao().getAllCategories();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories.stream().map(Category::getName).collect(Collectors.toList())
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    // Refresh spinner after adding new category
    private void refreshSpinner(String newCategory) {
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();
        adapter.add(newCategory);
        adapter.notifyDataSetChanged();
        spinnerCategory.setSelection(adapter.getPosition(newCategory));
    }

    private void setupDatePicker() {
        selectedDate = new Date();
        updateDateText();

        btnDate.setOnClickListener(v -> new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    selectedDate = calendar.getTime();
                    updateDateText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show());
    }

    private void updateDateText() {
        String lang = getCurrentLanguage();

        if ("km".equals(lang)) {
            btnDate.setText(formatKhmerDate(selectedDate));
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            btnDate.setText(sdf.format(selectedDate));
        }
    }


    private String getCurrentLanguage() {
        // Correct method to get language
        return requireContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
    }



    private void setupAddButton() {
        btnAddExpense.setOnClickListener(v -> addExpense());
    }
    @Override
    public void onResume() {
        super.onResume();
        updateDateText(); // refresh date when fragment resumes
    }



    private void addExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem() != null
                ? spinnerCategory.getSelectedItem().toString() : "";

        if (amountStr.isEmpty()) {
            etAmount.setError("Amount is required");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        ExpenseData expense = new ExpenseData();
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setRemark(remark);
        expense.setCreatedDate(selectedDate);

        ExpenseService service = ApiClient.getExpenseService();
        service.addExpense(ApiConfig.DB_NAME, expense).enqueue(new Callback<ExpenseData>() {
            @Override
            public void onResponse(Call<ExpenseData> call, Response<ExpenseData> response) {
                if (!isAdded()) return;

                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Expense added successfully", Toast.LENGTH_SHORT).show();
                    etAmount.setText("");
                    etRemark.setText("");
                    spinnerCategory.setSelection(0);
                    selectedDate = new Date();
                    updateDateText();
                } else {
                    Toast.makeText(requireContext(), "Failed to add expense", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ExpenseData> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
