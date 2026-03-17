package com.example.courseplatform.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.courseplatform.R;
import com.example.courseplatform.activities.CourseLessonsActivity;
import com.example.courseplatform.models.Course;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bumptech.glide.Glide;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {


    Context context;
    List<Course> courseList;
    ImageView thumbnail;


    public CourseAdapter(Context context, List<Course> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_course, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Course course = courseList.get(position);

        holder.title.setText(course.getTitle() != null ? course.getTitle() : "");
        holder.instructor.setText(course.getInstructor() != null ? course.getInstructor() : "");
        Glide.with(context)
                .load(course.getThumbnailUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.thumbnail);


        // Tap course → open lessons
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(context, CourseLessonsActivity.class);
            intent.putExtra("courseId", course.getId());
            context.startActivity(intent);

        });

        holder.menu.setOnClickListener(v -> {

            PopupMenu popup = new PopupMenu(context, holder.menu);
            popup.inflate(R.menu.course_menu);

            popup.setOnMenuItemClickListener(item -> {

                int id = item.getItemId();

                // COURSE DETAILS
                if(id == R.id.menu_details){

                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                    db.collection("courses")
                            .document(course.getId())
                            .collection("lessons")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {

                                int lessonCount = queryDocumentSnapshots.size();

                                String message =
                                        "Title: " + course.getTitle() +
                                                "\nInstructor: " + course.getInstructor() +
                                                "\nLessons: " + lessonCount +
                                                "\n\nDescription:\n" + course.getDescription();

                                new AlertDialog.Builder(context)
                                        .setTitle("Course Details")
                                        .setMessage(message)
                                        .setPositiveButton("Close", null)
                                        .show();
                            });

                    return true;
                }

                // DELETE COURSE
                else if(id == R.id.menu_delete){

                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                    db.collection("courses")
                            .document(course.getId())
                            .collection("lessons")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {

                                int lessonCount = queryDocumentSnapshots.size();

                                new AlertDialog.Builder(context)
                                        .setTitle("Delete Course")
                                        .setMessage(
                                                "Course: " + course.getTitle() +
                                                        "\nLessons: " + lessonCount +
                                                        "\n\nThis will permanently delete the course and all lessons."
                                        )
                                        .setPositiveButton("Delete",(dialog,which)->{

                                            for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                                                doc.getReference().delete();
                                            }

                                            db.collection("courses")
                                                    .document(course.getId())
                                                    .delete()
                                                    .addOnSuccessListener(unused ->
                                                            Toast.makeText(context,"Course Deleted",Toast.LENGTH_SHORT).show());

                                        })
                                        .setNegativeButton("Cancel",null)
                                        .show();
                            });

                    return true;
                }

                // EDIT COURSE
                else if(id == R.id.menu_edit){

                    View dialogView = LayoutInflater.from(context)
                            .inflate(R.layout.dialog_edit_course,null);

                    EditText etTitle = dialogView.findViewById(R.id.etCourseTitle);
                    EditText etInstructor = dialogView.findViewById(R.id.etInstructor);
                    EditText etDescription = dialogView.findViewById(R.id.etDescription);

                    etTitle.setText(course.getTitle());
                    etInstructor.setText(course.getInstructor());
                    etDescription.setText(course.getDescription());

                    new AlertDialog.Builder(context)
                            .setTitle("Edit Course")
                            .setView(dialogView)
                            .setPositiveButton("Update",(dialog,which)->{

                                String title = etTitle.getText().toString().trim();
                                String instructor = etInstructor.getText().toString().trim();
                                String description = etDescription.getText().toString().trim();
                                EditText etThumbnail = dialogView.findViewById(R.id.etThumbnailUrl);


                                Map<String,Object> update = new HashMap<>();
                                update.put("title", title);
                                update.put("instructor", instructor);
                                update.put("description", description);
                                update.put("thumbnailUrl", etThumbnail.getText().toString().trim());


                                FirebaseFirestore.getInstance()
                                        .collection("courses")
                                        .document(course.getId())
                                        .update(update)
                                        .addOnSuccessListener(unused ->
                                                Toast.makeText(context,"Course Updated",Toast.LENGTH_SHORT).show());

                            })
                            .setNegativeButton("Cancel",null)
                            .show();

                    return true;
                }

                // STUDENT INFO (future feature)
                else if(id == R.id.menu_students){

                    Toast.makeText(context,"Student List (coming next)",Toast.LENGTH_SHORT).show();
                    return true;
                }

                return false;
            });

            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, instructor;
        ImageView menu, thumbnail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.courseTitle);
            instructor = itemView.findViewById(R.id.instructorName);
            menu = itemView.findViewById(R.id.menuButton);
            thumbnail = itemView.findViewById(R.id.courseThumbnail);
        }
    }

}

