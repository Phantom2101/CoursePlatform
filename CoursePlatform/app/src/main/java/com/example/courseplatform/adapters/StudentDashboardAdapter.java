package com.example.courseplatform.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.courseplatform.R;
import com.example.courseplatform.activities.CourseContentActivity;
import com.example.courseplatform.activities.CourseDetailActivity;
import com.example.courseplatform.models.MyCourse;

import java.util.List;

public class StudentDashboardAdapter
        extends RecyclerView.Adapter<StudentDashboardAdapter.ViewHolder> {

    private Context context;
    private List<MyCourse> courseList;

    public StudentDashboardAdapter(Context context, List<MyCourse> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_course, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        MyCourse course = courseList.get(position);

        // Title
        holder.title.setText(course.getTitle() != null ? course.getTitle() : "");

        // Instructor
        holder.instructor.setText(course.getInstructor() != null ? course.getInstructor() : "");

        int progressValue = course.getProgress();

        // Progress Logic

        if (progressValue >= 100) {

            holder.progress.setText("✓ Completed");
            holder.progress.setTextColor(Color.parseColor("#2E7D32"));
            holder.progressBar.setVisibility(View.GONE);

        } else {

            holder.progress.setText(progressValue + "% Completed");
            holder.progress.setTextColor(Color.BLACK);

            holder.progressBar.setVisibility(View.VISIBLE);
            holder.progressBar.setProgress(progressValue, true); // smooth animation
        }

        // Thumbnail
        String thumbnailUrl = course.getThumbnailUrl();

        if (thumbnailUrl == null || thumbnailUrl.equals("default") || thumbnailUrl.isEmpty()) {

            holder.thumbnail.setImageResource(R.drawable.default_thumbnail);

        } else {

            Glide.with(holder.thumbnail.getContext())
                    .load(thumbnailUrl)
                    .placeholder(R.drawable.default_thumbnail)
                    .error(R.drawable.default_thumbnail)
                    .centerCrop()
                    .into(holder.thumbnail);
        }

        // Click behavior
        holder.itemView.setOnClickListener(v -> {

            Intent intent;

            if (course.getEnrollmentId() == null) {

                intent = new Intent(context, CourseDetailActivity.class);
                intent.putExtra("courseId", course.getCourseId());

            } else {

                intent = new Intent(context, CourseContentActivity.class);
                intent.putExtra("courseId", course.getCourseId());
                intent.putExtra("enrollmentId", course.getEnrollmentId());
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return courseList != null ? courseList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, instructor, progress;
        ImageView thumbnail;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.courseTitle);
            instructor = itemView.findViewById(R.id.instructorName);
            progress = itemView.findViewById(R.id.courseProgress);
            thumbnail = itemView.findViewById(R.id.courseThumbnail);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}