package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
public class HomeFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.activity_fragment_home, container, false);
        TextView tvLastExpense = root.findViewById(R.id.tvLastExpense);

        if (!ExpenseData.getDummyExpenses().isEmpty()) {
            Expense last = ExpenseData.getDummyExpenses().get(0);
            tvLastExpense.setText(last.getAmount() + " " + last.getCurrency());
        } else {
            tvLastExpense.setText("0 KHR");
        }

        return root;
    }
}
