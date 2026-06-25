package com.themovie.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText nameET, emailET, passwordET;
    private MaterialButton signUpBtn;
    private TextView signInTxt;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        nameET = findViewById(R.id.nameEditText);
        emailET = findViewById(R.id.emailEditText);
        passwordET = findViewById(R.id.passwordEditText);
        signUpBtn = findViewById(R.id.signUpButton);
        signInTxt = findViewById(R.id.signInText);

        signUpBtn.setOnClickListener(v -> registerUser());

        signInTxt.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = nameET.getText().toString().trim();
        String email = emailET.getText().toString().trim();
        String password = passwordET.getText().toString().trim();

        // 1. Validation
        if (TextUtils.isEmpty(name)) {
            nameET.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailET.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordET.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            passwordET.setError("Password must be at least 6 characters");
            return;
        }

        // Show loading state
        signUpBtn.setEnabled(false);
        signUpBtn.setText("Creating Account...");

        // 2. Firebase Registration
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Update display name
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();
                            user.updateProfile(profileUpdates);
                        }
                        
                        Toast.makeText(SignUpActivity.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                        
                        // Go to MainActivity
                        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                        startActivity(intent);
                        finishAffinity(); // Close all previous activities
                    } else {
                        // Registration failed
                        signUpBtn.setEnabled(true);
                        signUpBtn.setText("Sign Up");
                        String error = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                        Toast.makeText(SignUpActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
