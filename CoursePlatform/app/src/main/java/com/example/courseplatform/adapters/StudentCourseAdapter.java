package com.example.courseplatform.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.courseplatform.R;
import com.example.courseplatform.activities.CourseDetailActivity;
import com.example.courseplatform.models.Course;

import java.util.List;

public class StudentCourseAdapter extends RecyclerView.Adapter<StudentCourseAdapter.ViewHolder> {

    private Context context;
    private List<Course> courseList;

    public StudentCourseAdapter(Context context, List<Course> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course_student, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Course course = courseList.get(position);

        holder.title.setText(course.getTitle() != null ? course.getTitle() : "");
        holder.instructor.setText(course.getInstructor() != null ? course.getInstructor() : "");

        String thumbnailUrl = course.getThumbnailUrl();

        // Handle default thumbnail
        if (thumbnailUrl != null && thumbnailUrl.equals("default")) {

            holder.thumbnail.setImageResource(R.drawable.default_thumbnail);

        } else {

            Glide.with(context)
                    .load(thumbnailUrl)
                    .placeholder(R.drawable.default_thumbnail)
                    .error(R.drawable.default_thumbnail)
                    .into(holder.thumbnail);
        }

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(context, CourseDetailActivity.class);
            intent.putExtra("courseId", course.getId());
            context.startActivity(intent);

        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, instructor;
        ImageView thumbnail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.courseTitle);
            instructor = itemView.findViewById(R.id.instructorName);
            thumbnail = itemView.findViewById(R.id.courseThumbnail);
        }
    }
}
