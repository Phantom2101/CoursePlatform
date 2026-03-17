package com.example.courseplatform.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.courseplatform.R;
import com.example.courseplatform.models.Lesson;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.List;

public class StudentLessonAdapter extends RecyclerView.Adapter<StudentLessonAdapter.ViewHolder> {

    private Context context;
    private List<Lesson> lessonList;
    private String enrollmentId;
    private List<String> completedLessons;

    public StudentLessonAdapter(Context context, List<Lesson> lessonList,
                                String enrollmentId, List<String> completedLessons) {

        this.context = context;
        this.lessonList = lessonList;
        this.enrollmentId = enrollmentId;
        this.completedLessons = completedLessons;
    }

    public void setCompletedLessons(List<String> completedLessons){
        this.completedLessons = completedLessons;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson_student, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Lesson lesson = lessonList.get(position);

        holder.title.setText(lesson.getTitle() != null ? lesson.getTitle() : "");
        holder.description.setText(lesson.getDescription() != null ? lesson.getDescription() : "");

        Glide.with(context)
                .load(lesson.getThumbnailUrl())
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(holder.thumbnail);

        boolean isCompleted = completedLessons != null &&
                completedLessons.contains(lesson.getId());

        // Show check icon only for completed lessons
        if(isCompleted){
            holder.statusIcon.setVisibility(View.VISIBLE);
        } else {
            holder.statusIcon.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {

            markLessonCompleted(lesson.getId());

            String videoUrl = lesson.getVideoUrl();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl));
            context.startActivity(intent);

        });
    }

    private void markLessonCompleted(String lessonId){

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("enrollments")
                .document(enrollmentId)
                .get()
                .addOnSuccessListener(doc -> {

                    if(doc.exists()){

                        List<String> completed =
                                (List<String>) doc.get("completedLessons");

                        if(completed != null && completed.contains(lessonId)){
                            return;
                        }

                        db.collection("enrollments")
                                .document(enrollmentId)
                                .update("completedLessons", FieldValue.arrayUnion(lessonId))
                                .addOnSuccessListener(unused -> {

                                    int completedCount =
                                            completed == null ? 1 : completed.size() + 1;

                                    int totalLessons = lessonList.size();

                                    int progress =
                                            (int)((completedCount * 100.0) / totalLessons);

                                    String status =
                                            progress == 100 ? "completed" : "in_progress";

                                    db.collection("enrollments")
                                            .document(enrollmentId)
                                            .update(
                                                    "progress", progress,
                                                    "status", status
                                            );
                                });
                    }

                });
    }

    @Override
    public int getItemCount() {
        return lessonList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, description;
        ImageView thumbnail, statusIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.lessonTitle);
            description = itemView.findViewById(R.id.lessonDescription);
            thumbnail = itemView.findViewById(R.id.lessonThumbnail);
            statusIcon = itemView.findViewById(R.id.lessonStatusIcon);
        }
    }
}