package com.example.myapplication.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Activity.ExpenseDetailActivity;
import com.example.myapplication.R;
import com.example.myapplication.adapters.ExpenseAdapter;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiConfig;
import com.example.myapplication.api.ExpenseService;
import com.example.myapplication.models.ExpenseData;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private RecyclerView rvExpenses;
    private ExpenseAdapter adapter;
    private List<ExpenseData> expenses = new ArrayList<>();
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initializeViews(view);
        setupRecyclerView();
        setupFragmentResultListener();
        loadExpenses();

        return view;
    }

    private void initializeViews(View view) {
        rvExpenses = view.findViewById(R.id.rvExpenses);
        tvEmpty = view.findViewById(R.id.tvEmpty);
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(expenses, this::onExpenseClicked);
        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        rvExpenses.setAdapter(adapter);
    }

    // LISTEN FOR REFRESH EVENTS
    private void setupFragmentResultListener() {
        try {
            // Use getParentFragmentManager() consistently
            getParentFragmentManager().setFragmentResultListener(
                    "refresh_expenses",
                    getViewLifecycleOwner(),
                    (requestKey, bundle) -> {
                        if (requestKey.equals("refresh_expenses")) {
                            Log.d("HomeFragment", "Refresh received! Loading expenses...");
                            loadExpenses();
                        }
                    }
            );
        } catch (Exception e) {
            Log.e("HomeFragment", "Error setting up listener: " + e.getMessage());
        }
    }

    private void onExpenseClicked(ExpenseData expense) {
        Intent intent = new Intent(getActivity(), ExpenseDetailActivity.class);
        Gson gson = new Gson();
        String expenseJson = gson.toJson(expense);
        intent.putExtra("EXPENSE_DATA", expenseJson);
        startActivity(intent);
    }

    private void loadExpenses() {
        if (!isAdded() || getContext() == null) return;

        ExpenseService service = ApiClient.getExpenseService();
        Call<List<ExpenseData>> call = service.getExpenses(ApiConfig.DB_NAME);

        call.enqueue(new Callback<List<ExpenseData>>() {
            @Override
            public void onResponse(Call<List<ExpenseData>> call, Response<List<ExpenseData>> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    expenses.clear();
                    expenses.addAll(response.body());

                    // Update UI on main thread
                    requireActivity().runOnUiThread(() -> {
                        adapter.updateData(expenses);

                        // Show/hide empty state
                        if (expenses.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvExpenses.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvExpenses.setVisibility(View.VISIBLE);
                        }
                    });
                } else {
                    Toast.makeText(getContext(), "Failed to load expenses", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ExpenseData>> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up listener
        getParentFragmentManager().clearFragmentResultListener("refresh_expenses");
    }

    @Override
    public void onResume() {
        super.onResume();
        loadExpenses(); // Always reload when fragment becomes visible
    }
}