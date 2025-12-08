package com.example.myapplication.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.adapters.ExpenseAdapter;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.ApiConfig;
import com.example.myapplication.api.ExpenseService;
import com.example.myapplication.models.ExpenseData;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;

public class MainActivity extends AppCompatActivity {
    private RecyclerView rvExpenses;
    private ExpenseAdapter adapter;
    private List<ExpenseData> expenses = new ArrayList<>();
    private Button btnLogout;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, SignIn_Activity.class));
            finish();
            return;
        }

        initializeViews();
        setupRecyclerView();
        loadExpenses();
    }

    private void initializeViews() {
        rvExpenses = findViewById(R.id.rvExpenses);
        btnLogout = findViewById(R.id.btnLogout);

        // Set up logout button
        btnLogout.setOnClickListener(v -> logoutUser());

        FloatingActionButton fabAdd = findViewById(R.id.Add);
        fabAdd.setOnClickListener(v -> {
            Log.d("MainActivity", "FAB clicked - starting AddExpenseActivity");
            try {
                Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
                startActivity(intent);
                Log.d("MainActivity", "Intent started successfully");
            } catch (Exception e) {
                Log.e("MainActivity", "Error starting activity: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    private void logoutUser() {
        mAuth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate to login activity
        Intent intent = new Intent(MainActivity.this, SignIn_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(expenses, this::onExpenseClicked);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);
    }

    private void onExpenseClicked(ExpenseData expense) {
        // Navigate to ExpenseDetailActivity with expense data
        Log.d("MainActivity", "Expense clicked: " + expense.getCategory());

        Intent intent = new Intent(MainActivity.this, ExpenseDetailActivity.class);

        // Pass the complete expense object as JSON
        Gson gson = new Gson();
        String expenseJson = gson.toJson(expense);
        intent.putExtra("EXPENSE_DATA", expenseJson);

        startActivity(intent);
    }

    private void loadExpenses() {
        ExpenseService service = ApiClient.getExpenseService();
        Call<List<ExpenseData>> call = service.getExpenses(ApiConfig.DB_NAME);

        call.enqueue(new Callback<List<ExpenseData>>() {
            @Override
            public void onResponse(Call<List<ExpenseData>> call, Response<List<ExpenseData>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    expenses.clear();
                    expenses.addAll(response.body());
                    adapter.updateData(expenses);
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load expenses: " + response.code(), Toast.LENGTH_SHORT).show();
                    Log.e("MainActivity", "Response error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<ExpenseData>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("MainActivity", "API call failed: " + t.getMessage());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }
}