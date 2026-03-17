package com.example.courseplatform.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseplatform.R;
import com.example.courseplatform.adapters.StudentLessonAdapter;
import com.example.courseplatform.models.Lesson;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CourseContentActivity extends AppCompatActivity {

    RecyclerView recyclerLessons;
    StudentLessonAdapter adapter;
    List<Lesson> lessonList;

    FirebaseFirestore db;
    String courseId;
    String enrollmentId;

    List<String> completedLessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_content);

        recyclerLessons = findViewById(R.id.recyclerLessons);
        recyclerLessons.setLayoutManager(new LinearLayoutManager(this));

        lessonList = new ArrayList<>();

        db = FirebaseFirestore.getInstance();

        courseId = getIntent().getStringExtra("courseId");
        enrollmentId = getIntent().getStringExtra("enrollmentId");

        adapter = new StudentLessonAdapter(this, lessonList, enrollmentId, completedLessons);
        recyclerLessons.setAdapter(adapter);

        loadCompletedLessons();
        loadLessons();
    }

    private void loadCompletedLessons(){

        db.collection("enrollments")
                .document(enrollmentId)
                .addSnapshotListener((doc, error) -> {

                    if(doc != null && doc.exists()){

                        List<String> list = (List<String>) doc.get("completedLessons");

                        completedLessons.clear();

                        if(list != null){
                            completedLessons.addAll(list);
                        }

                        adapter.setCompletedLessons(completedLessons);
                    }

                });
    }

    private void loadLessons() {

        db.collection("courses")
                .document(courseId)
                .collection("lessons")
                .orderBy("order")
                .addSnapshotListener((value, error) -> {

                    if (value == null) return;

                    lessonList.clear();

                    for(DocumentSnapshot doc : value.getDocuments()) {

                        Lesson lesson = doc.toObject(Lesson.class);

                        if(lesson != null){
                            lesson.setId(doc.getId());
                            lessonList.add(lesson);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}