package com.example.courseplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.courseplatform.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    TextView studentName, studentEmail;
    Button logoutBtn, editProfileBtn;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);


        studentName = findViewById(R.id.studentName);
        studentEmail = findViewById(R.id.studentEmail);
        logoutBtn = findViewById(R.id.logoutBtn);
        editProfileBtn = findViewById(R.id.editProfileBtn);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserData();

        editProfileBtn.setOnClickListener(v -> showEditDialog());

        logoutBtn.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

        });
    }

    private void loadUserData() {

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {

            studentEmail.setText(user.getEmail());

            db.collection("users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {

                        if (documentSnapshot.exists()) {

                            String name = documentSnapshot.getString("name");

                            if (name != null) {
                                studentName.setText(name);
                            }

                        }

                    });

        }
    }

    private void showEditDialog() {

        EditText editName = new EditText(this);
        editName.setHint("Enter your name");

        new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(editName)

                .setPositiveButton("Save", (dialog, which) -> {

                    String newName = editName.getText().toString().trim();

                    if (!newName.isEmpty()) {

                        FirebaseUser user = auth.getCurrentUser();

                        if (user != null) {

                            db.collection("users")
                                    .document(user.getUid())
                                    .update("name", newName);

                            studentName.setText(newName);

                        }

                    }

                })

                .setNegativeButton("Cancel", null)
                .show();
    }
}