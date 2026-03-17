package com.example.courseplatform.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseplatform.R;
import com.example.courseplatform.adapters.StudentDashboardAdapter;
import com.example.courseplatform.models.MyCourse;
import com.example.courseplatform.models.Course;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LearningFragment extends Fragment {

    RecyclerView recyclerMyCourses;
    StudentDashboardAdapter adapter;
    List<MyCourse> courseList;

    FirebaseFirestore db;

    public LearningFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_learning, container, false);

        recyclerMyCourses = view.findViewById(R.id.recyclerMyCourses);
        recyclerMyCourses.setLayoutManager(new LinearLayoutManager(requireContext()));

        courseList = new ArrayList<>();
        adapter = new StudentDashboardAdapter(requireContext(), courseList);
        recyclerMyCourses.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadMyCourses();

        return view;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadMyCourses() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("enrollments")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((query, error) -> {

                    if (error != null || query == null || !isAdded()) return;

                    courseList.clear();

                    for (DocumentSnapshot doc : query.getDocuments()) {

                        String enrollmentId = doc.getId();
                        String courseId = doc.getString("courseId");

                        Long progressLong = doc.getLong("progress");
                        int progress = progressLong != null ? progressLong.intValue() : 0;

                        String status = doc.getString("status");

                        if (progress == 0) continue;

                        loadCourseDetails(courseId, enrollmentId, progress, status);
                    }
                });
    }

    private void loadCourseDetails(String courseId,
                                   String enrollmentId,
                                   int progress,
                                   String status) {

        db.collection("courses")
                .document(courseId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!isAdded() || !doc.exists()) return;

                    Course course = doc.toObject(Course.class);

                    if (course == null) return;

                    // Check if course already exists
                    for (MyCourse c : courseList) {

                        if (c.getCourseId().equals(courseId)) {

                            // Update progress instead of adding duplicate
                            c.setProgress(progress);
                            c.setStatus(status);

                            adapter.notifyDataSetChanged();
                            return;
                        }
                    }

                    // Add new course
                    MyCourse myCourse = new MyCourse();

                    myCourse.setCourseId(courseId);
                    myCourse.setEnrollmentId(enrollmentId);
                    myCourse.setTitle(course.getTitle());
                    myCourse.setInstructor(course.getInstructor());

                    String thumbnail = course.getThumbnailUrl();
                    if (TextUtils.isEmpty(thumbnail)) {
                        thumbnail = "default";
                    }

                    myCourse.setThumbnailUrl(thumbnail);
                    myCourse.setProgress(progress);
                    myCourse.setStatus(status);

                    courseList.add(myCourse);

                    adapter.notifyDataSetChanged();
                });
    }
}