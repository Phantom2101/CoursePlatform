package com.example.courseplatform.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseplatform.R;
import com.example.courseplatform.adapters.CourseAdapter;
import com.example.courseplatform.models.Course;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class AdminDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerCourses;
    FloatingActionButton btnAddCourse;
    Toolbar toolbar;

    FirebaseFirestore db;

    ArrayList<Course> courseList;
    CourseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Toolbar setup
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerCourses = findViewById(R.id.recyclerCourses);
        btnAddCourse = findViewById(R.id.btnAddCourse);

        db = FirebaseFirestore.getInstance();

        courseList = new ArrayList<>();
        adapter = new CourseAdapter(this, courseList);

        recyclerCourses.setLayoutManager(new LinearLayoutManager(this));
        recyclerCourses.setAdapter(adapter);

        loadCourses();

        btnAddCourse.setOnClickListener(v -> {
            startActivity(new Intent(this, AddCourseActivity.class));
        });
    }

    private void loadCourses(){

        db.collection("courses")
                .addSnapshotListener((value, error) -> {

                    if(error != null || value == null) return;

                    courseList.clear();

                    for(DocumentSnapshot doc : value.getDocuments()){

                        Course course = doc.toObject(Course.class);

                        if(course != null){
                            course.setId(doc.getId());
                            courseList.add(course);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    // ===== Admin Menu =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_menu, menu);
        return true;
    }

    // ===== Menu Click =====

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if(item.getItemId() == R.id.menu_logout){
            logoutAdmin();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ===== Logout Function =====

    private void logoutAdmin(){

        FirebaseAuth.getInstance().signOut();

        SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}