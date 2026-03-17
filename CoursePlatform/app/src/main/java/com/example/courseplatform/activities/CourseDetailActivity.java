package com.example.courseplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.courseplatform.R;
import com.example.courseplatform.models.Course;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CourseDetailActivity extends AppCompatActivity {

    ImageView courseThumbnail;
    TextView title, instructor, description;
    Button enrollButton;

    FirebaseFirestore db;

    String courseId;
    String enrollmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        courseThumbnail = findViewById(R.id.courseThumbnail);
        title = findViewById(R.id.courseTitle);
        instructor = findViewById(R.id.courseInstructor);
        description = findViewById(R.id.courseDescription);
        enrollButton = findViewById(R.id.enrollButton);

        db = FirebaseFirestore.getInstance();

        courseId = getIntent().getStringExtra("courseId");
        if (courseId == null) finish();

        enrollButton.setVisibility(View.INVISIBLE);

        loadCourse();
        checkEnrollment();

        enrollButton.setOnClickListener(v -> enrollUser());
    }

    private void loadCourse() {

        db.collection("courses")
                .document(courseId)
                .get()
                .addOnSuccessListener(doc -> {

                    Course course = doc.toObject(Course.class);

                    if (course != null) {

                        title.setText(course.getTitle());
                        instructor.setText(course.getInstructor());
                        description.setText(course.getDescription());

                        String thumbnailUrl = course.getThumbnailUrl();

                        if (thumbnailUrl == null || thumbnailUrl.equals("default")) {

                            courseThumbnail.setImageResource(R.drawable.default_thumbnail);

                        } else {

                            Glide.with(this)
                                    .load(thumbnailUrl)
                                    .placeholder(R.drawable.default_thumbnail)
                                    .error(R.drawable.default_thumbnail)
                                    .centerCrop()
                                    .into(courseThumbnail);
                        }
                    }
                });
    }

    // Check if enrollment already exists
    private void checkEnrollment() {

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        enrollmentId = userId + "_" + courseId;

        db.collection("enrollments")
                .document(enrollmentId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists()) {

                        enrollButton.setText("Continue Learning");

                    } else {

                        enrollButton.setText("Enroll");
                    }

                    enrollButton.setVisibility(View.VISIBLE);
                });
    }

    private void enrollUser() {

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        enrollmentId = userId + "_" + courseId;

        // Already enrolled → open lessons
        db.collection("enrollments")
                .document(enrollmentId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists()) {

                        Intent intent = new Intent(this, CourseContentActivity.class);
                        intent.putExtra("courseId", courseId);
                        intent.putExtra("enrollmentId", enrollmentId);
                        startActivity(intent);

                        return;
                    }

                    // Create enrollment
                    Map<String, Object> enrollment = new HashMap<>();
                    enrollment.put("userId", userId);
                    enrollment.put("courseId", courseId);
                    enrollment.put("completedLessons", new ArrayList<>());
                    enrollment.put("progress", 0);
                    enrollment.put("status", "in_progress");
                    enrollment.put("enrolledAt", FieldValue.serverTimestamp());

                    db.collection("enrollments")
                            .document(enrollmentId)
                            .set(enrollment)
                            .addOnSuccessListener(aVoid -> {

                                Intent intent = new Intent(this, CourseContentActivity.class);
                                intent.putExtra("courseId", courseId);
                                intent.putExtra("enrollmentId", enrollmentId);
                                startActivity(intent);

                            });
                });
    }
}