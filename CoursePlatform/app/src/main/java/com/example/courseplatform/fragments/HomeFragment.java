package com.example.courseplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseplatform.R;
import com.example.courseplatform.activities.ProfileActivity;
import com.example.courseplatform.adapters.StudentCourseAdapter;
import com.example.courseplatform.models.Course;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    StudentCourseAdapter adapter;
    List<Course> courseList;

    FirebaseFirestore db;

    public HomeFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerCourses);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        courseList = new ArrayList<>();
        adapter = new StudentCourseAdapter(getContext(), courseList);

        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        ImageView profileIcon = view.findViewById(R.id.profileIcon);
        profileIcon.setOnClickListener(v -> {

            Intent intent = new Intent(getActivity(), ProfileActivity.class);
            startActivity(intent);

        });
        loadCourses();

        return view;
    }

    private void loadCourses() {

        db.collection("courses")
                .addSnapshotListener((value, error) -> {

                    if (value == null) return;

                    courseList.clear();

                    for (DocumentSnapshot doc : value.getDocuments()) {

                        Course course = doc.toObject(Course.class);

                        if (course != null) {
                            course.setId(doc.getId());
                            courseList.add(course);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}