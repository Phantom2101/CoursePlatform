package com.example.courseplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.courseplatform.R;
import com.example.courseplatform.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginBtn;
    TextView signupText;

    FirebaseAuth auth;
    FirebaseFirestore db;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        signupText = findViewById(R.id.signupText);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sessionManager = new SessionManager(this);

        loginBtn.setOnClickListener(v -> loginUser());

        signupText.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class))
        );
    }

    // ===== Session Auto Login =====

    @Override
    protected void onStart() {
        super.onStart();

        if (auth.getCurrentUser() != null && sessionManager.isLoggedIn()) {

            String role = sessionManager.getRole();

            if ("admin".equals(role)) {

                Intent intent = new Intent(this, AdminDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

            } else {

                Intent intent = new Intent(this, MainStudentActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            finish();
        }
    }

    // ===== Login Logic =====

    private void loginUser() {

        String e = email.getText().toString().trim();
        String p = password.getText().toString().trim();

        if (TextUtils.isEmpty(e) || TextUtils.isEmpty(p)) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(e, p)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {

                                    if (documentSnapshot.exists()) {

                                        String role = documentSnapshot.getString("role");

                                        if (role == null) {
                                            Toast.makeText(LoginActivity.this,
                                                    "User role not found",
                                                    Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        // Save session
                                        sessionManager.saveLogin(uid, role);

                                        if ("admin".equals(role)) {

                                            Intent intent = new Intent(LoginActivity.this,
                                                    AdminDashboardActivity.class);

                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);

                                        } else {

                                            Intent intent = new Intent(LoginActivity.this,
                                                    MainStudentActivity.class);

                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                        }

                                        finish();

                                    } else {

                                        Toast.makeText(LoginActivity.this,
                                                "User data not found",
                                                Toast.LENGTH_SHORT).show();
                                    }

                                })
                                .addOnFailureListener(e1 ->
                                        Toast.makeText(LoginActivity.this,
                                                e1.getMessage(),
                                                Toast.LENGTH_LONG).show());

                    } else {

                        Toast.makeText(LoginActivity.this,
                                task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }

                });
    }
}