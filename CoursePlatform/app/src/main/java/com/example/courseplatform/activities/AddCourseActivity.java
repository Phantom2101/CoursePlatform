package com.example.courseplatform.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.courseplatform.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddCourseActivity extends AppCompatActivity {

    EditText etTitle, etInstructor, etDescription, etThumbnailUrl;
    Button btnCreateCourse;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        etTitle = findViewById(R.id.etTitle);
        etInstructor = findViewById(R.id.etInstructor);
        etDescription = findViewById(R.id.etDescription);
        etThumbnailUrl = findViewById(R.id.etThumbnailUrl);
        btnCreateCourse = findViewById(R.id.btnCreateCourse);

        db = FirebaseFirestore.getInstance();

        btnCreateCourse.setOnClickListener(v -> createCourse());
    }

    private void createCourse(){

        String title = etTitle.getText().toString().trim();
        String instructor = etInstructor.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String thumbnailUrl = etThumbnailUrl.getText().toString().trim();

        if(TextUtils.isEmpty(title) || TextUtils.isEmpty(instructor)){
            Toast.makeText(this,"Enter required fields",Toast.LENGTH_SHORT).show();
            return;
        }

        // Default thumbnail if empty
        if(TextUtils.isEmpty(thumbnailUrl)){
            thumbnailUrl = "default";
        }

        Map<String,Object> course = new HashMap<>();

        course.put("title",title);
        course.put("instructor",instructor);
        course.put("description",description);
        course.put("thumbnailUrl",thumbnailUrl);
        course.put("lessonCount",0);
        course.put("totalStudents",0);
        course.put("createdAt", FieldValue.serverTimestamp());

        db.collection("courses")
                .add(course)
                .addOnSuccessListener(doc -> {

                    Toast.makeText(this,"Course Created",Toast.LENGTH_SHORT).show();
                    finish();

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,"Error creating course",Toast.LENGTH_SHORT).show()
                );
    }
}
