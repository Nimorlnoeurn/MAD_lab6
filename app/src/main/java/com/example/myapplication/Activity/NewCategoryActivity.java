package com.example.myapplication.Activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.db.AppDatabase;
import com.example.myapplication.models.Category;

public class NewCategoryActivity extends AppCompatActivity {

    EditText etCategoryName;
    Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);  // Fixed typo: savedInstaneState -> savedInstanceState
        setContentView(R.layout.activity_new_category);

        etCategoryName = findViewById(R.id.etCategoryName);
        btnAdd = findViewById(R.id.btnAddCategory);

        btnAdd.setOnClickListener(v -> {
            String name = etCategoryName.getText().toString().trim();

            if (name.isEmpty()) {
                etCategoryName.setError("Required");
                return;
            }

            // Insert into database
            AppDatabase db = AppDatabase.getInstance(this);
            db.categoryDao().insert(new Category(name));

            // Prepare intent to return result
            Intent resultIntent = new Intent();
            resultIntent.putExtra("category_name", name);

            // Set result and finish activity
            setResult(Activity.RESULT_OK, resultIntent);
            finish();
        });
    }
}