package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddExpenseFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_add_expense, container, false);

        EditText etRemark = root.findViewById(R.id.etRemark);
        EditText etAmount = root.findViewById(R.id.etAmount);
        EditText etCurrency = root.findViewById(R.id.etCurrency);
        EditText etCategory = root.findViewById(R.id.etCategory);
        Button btnSubmit = root.findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String remark = etRemark.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String currency = etCurrency.getText().toString().trim();
            String category = etCategory.getText().toString().trim();

            if (TextUtils.isEmpty(remark) || TextUtils.isEmpty(amountStr)
                    || TextUtils.isEmpty(currency) || TextUtils.isEmpty(category)) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            Expense newExpense = new Expense(
                    remark,
                    amount,
                    currency,
                    category,
                    new Date() // today's date
            );

            ExpenseData.addExpense(newExpense);
            Toast.makeText(getContext(), "Expense added!", Toast.LENGTH_SHORT).show();

            // Clear inputs
            etRemark.setText("");
            etAmount.setText("");
            etCurrency.setText("");
            etCategory.setText("");
        });

        return root;
    }
}
