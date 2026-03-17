package com.example.courseplatform.activities;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.example.courseplatform.R;
import com.example.courseplatform.adapters.LessonAdapter;
import com.example.courseplatform.models.Lesson;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CourseLessonsActivity extends AppCompatActivity {

    RecyclerView recyclerLessons;
    FloatingActionButton btnAddLesson;

    FirebaseFirestore db;
    String courseId;

    ArrayList<Lesson> lessonList;
    LessonAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_lessons);

        recyclerLessons = findViewById(R.id.recyclerLessons);
        btnAddLesson = findViewById(R.id.btnAddLesson);

        db = FirebaseFirestore.getInstance();
        courseId = getIntent().getStringExtra("courseId");

        lessonList = new ArrayList<>();
        adapter = new LessonAdapter(lessonList, courseId);

        recyclerLessons.setLayoutManager(new LinearLayoutManager(this));
        recyclerLessons.setAdapter(adapter);

        ItemTouchHelper helper = new ItemTouchHelper(
                new ItemTouchHelper.SimpleCallback(
                        ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {

                    @Override
                    public boolean onMove(RecyclerView recyclerView,
                                          RecyclerView.ViewHolder viewHolder,
                                          RecyclerView.ViewHolder target) {

                        int from = viewHolder.getAdapterPosition();
                        int to = target.getAdapterPosition();

                        adapter.moveItem(from, to);
                        updateOrderInFirestore();

                        return true;
                    }

                    @Override
                    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {}
                });

        helper.attachToRecyclerView(recyclerLessons);

        loadLessons();

        btnAddLesson.setOnClickListener(v -> showAddLessonDialog());
    }

    private void showAddLessonDialog(){

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_lesson,null);

        EditText etTitle = view.findViewById(R.id.etLessonTitle);
        EditText etVideo = view.findViewById(R.id.etVideoUrl);
        EditText etDescription = view.findViewById(R.id.etLessonDescription);
        EditText etThumbnail = view.findViewById(R.id.etLessonThumbnail);

        new AlertDialog.Builder(this)
                .setTitle("Add Lesson")
                .setView(view)
                .setPositiveButton("Save",(dialog,which)->{

                    String title = etTitle.getText().toString().trim();
                    String videoUrl = etVideo.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    String thumbnailUrl = etThumbnail.getText().toString().trim();

                    if(title.isEmpty()){
                        Toast.makeText(this,"Lesson title required",Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if(videoUrl.isEmpty()){
                        Toast.makeText(this,"Video URL required",Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Auto-generate thumbnail if not provided
                    if(thumbnailUrl.isEmpty()){
                        thumbnailUrl = generateYoutubeThumbnail(videoUrl);
                    }

                    int order = lessonList.size() + 1;

                    Map<String,Object> lesson = new HashMap<>();
                    lesson.put("title",title);
                    lesson.put("videoUrl",videoUrl);
                    lesson.put("description",description);
                    lesson.put("thumbnailUrl",thumbnailUrl);
                    lesson.put("order",order);
                    lesson.put("createdAt", FieldValue.serverTimestamp());

                    db.collection("courses")
                            .document(courseId)
                            .collection("lessons")
                            .add(lesson)
                            .addOnSuccessListener(doc ->
                                    Toast.makeText(this,"Lesson Added",Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,"Failed to add lesson",Toast.LENGTH_SHORT).show());

                })
                .setNegativeButton("Cancel",null)
                .show();
    }

    private void loadLessons(){

        db.collection("courses")
                .document(courseId)
                .collection("lessons")
                .orderBy("order")
                .addSnapshotListener((value, error) -> {

                    if(error != null || value == null) return;

                    lessonList.clear();

                    for(DocumentSnapshot doc : value.getDocuments()){

                        Lesson lesson = doc.toObject(Lesson.class);

                        if(lesson != null){
                            lesson.setId(doc.getId());
                            lessonList.add(lesson);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    private void updateOrderInFirestore(){

        for(int i=0;i<lessonList.size();i++){

            Lesson lesson = lessonList.get(i);

            db.collection("courses")
                    .document(courseId)
                    .collection("lessons")
                    .document(lesson.getId())
                    .update("order", i+1);
        }
    }

    // Generate YouTube thumbnail automatically
    // Generate YouTube thumbnail automatically
    // Generate YouTube thumbnail automatically
    private String generateYoutubeThumbnail(String videoUrl) {

        try {

            Uri uri = Uri.parse(videoUrl);

            // Normal youtube.com/watch?v=
            String videoId = uri.getQueryParameter("v");
            if(videoId != null){
                return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
            }

            // youtu.be
            if(videoUrl.contains("youtu.be/")){
                videoId = uri.getLastPathSegment();
                return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
            }

            // shorts
            if(videoUrl.contains("shorts/")){
                videoId = uri.getLastPathSegment();
                return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
            }

            // embed
            if(videoUrl.contains("embed/")){
                videoId = uri.getLastPathSegment();
                return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
            }

        } catch(Exception ignored){}

        return "";
    }
}
