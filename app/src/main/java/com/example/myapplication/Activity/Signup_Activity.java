package com.example.myapplication.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import android.util.Log;

public class Signup_Activity extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText etFullName;
    private EditText etEmailSignUp;
    private EditText etPasswordSignUp;
    private EditText etConfirmPassword;
    private Button btnSignUp;
    private TextView tvSignInRedirect;
    private ProgressBar progressBarSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        // Initialize Firebase Auth with debug logging
        auth = FirebaseAuth.getInstance();
        Log.d("FIREBASE_DEBUG", "FirebaseAuth instance created: " + (auth != null));

        initializeViews();
        setupClickListener();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etEmailSignUp = findViewById(R.id.etEmailSignUp);
        etPasswordSignUp = findViewById(R.id.etPasswordSignUp);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvSignInRedirect = findViewById(R.id.tvSignInRedirect);
        progressBarSignUp = findViewById(R.id.progressBarSignUp);
    }

    private void setupClickListener() {
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fullName = etFullName.getText().toString().trim();
                String email = etEmailSignUp.getText().toString().trim();
                String password = etPasswordSignUp.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();

                Log.d("SIGNUP_DEBUG", "Signup attempt - Email: " + email + ", Password length: " + password.length());

                if (validateInput(fullName, email, password, confirmPassword)) {
                    signUpWithEmail(email, password);
                }
            }
        });

        tvSignInRedirect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to SignInActivity
            }
        });
    }

    private boolean validateInput(String fullName, String email, String password, String confirmPassword) {
        if (fullName.isEmpty()) {
            etFullName.setError("FullName is required");
            return false;
        }
        if (email.isEmpty()) {
            etEmailSignUp.setError("Email is required");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailSignUp.setError("Enter a valid email address");
            return false;
        }
        if (password.isEmpty()) {
            etPasswordSignUp.setError("Password is required");
            return false;
        }
        if (password.length() < 6) {
            etPasswordSignUp.setError("Password must be at least 6 characters");
            return false;
        }
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return false;
        }
        return true;
    }

    private void signUpWithEmail(String email, String password) {
        showLoading(true);

        Log.d("SIGNUP_DEBUG", "Starting Firebase signup for: " + email);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);

                    if (task.isSuccessful()) {
                        // Sign up success
                        FirebaseUser user = auth.getCurrentUser();
                        Log.d("SIGNUP_DEBUG", "createUserWithEmail:success - User ID: " + (user != null ? user.getUid() : "null"));

                        Toast.makeText(Signup_Activity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Signup_Activity.this, MainActivity.class));
                        finish();

                    } else {
                        // Sign up failed - Enhanced error handling
                        Exception exception = task.getException();
                        String errorMessage = "Sign up failed: ";

                        if (exception != null) {
                            String exceptionMessage = exception.getMessage();
                            Log.e("SIGNUP_ERROR", "Firebase error: " + exceptionMessage);

                            // Provide user-friendly error messages
                            if (exceptionMessage.contains("EMAIL_EXISTS")) {
                                errorMessage = "This email is already registered. Please use a different email or login.";
                            } else if (exceptionMessage.contains("INVALID_EMAIL")) {
                                errorMessage = "Invalid email address format. Please check your email.";
                            } else if (exceptionMessage.contains("WEAK_PASSWORD")) {
                                errorMessage = "Password is too weak. Use at least 6 characters with letters and numbers.";
                            } else if (exceptionMessage.contains("NETWORK_ERROR")) {
                                errorMessage = "Network error. Please check your internet connection.";
                            } else if (exceptionMessage.contains("TOO_MANY_REQUESTS")) {
                                errorMessage = "Too many attempts. Please try again later.";
                            } else {
                                errorMessage += exceptionMessage;
                            }
                        } else {
                            errorMessage += "Unknown error occurred.";
                            Log.e("SIGNUP_ERROR", "Unknown error during signup");
                        }

                        Toast.makeText(Signup_Activity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(this, e -> {
                    showLoading(false);
                    Log.e("SIGNUP_ERROR", "Signup failed with exception: ", e);
                    Toast.makeText(Signup_Activity.this, "Signup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean show) {
        progressBarSignUp.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSignUp.setEnabled(!show);
        tvSignInRedirect.setEnabled(!show);
    }
}