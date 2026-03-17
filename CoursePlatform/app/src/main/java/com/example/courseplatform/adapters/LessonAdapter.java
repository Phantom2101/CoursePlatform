package com.example.courseplatform.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.courseplatform.R;
import com.example.courseplatform.models.Lesson;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.ViewHolder> {

    List<Lesson> lessonList;
    String courseId;

    public LessonAdapter(List<Lesson> lessonList, String courseId) {
        this.lessonList = lessonList;
        this.courseId = courseId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Lesson lesson = lessonList.get(position);

        holder.title.setText(lesson.getTitle() != null ? lesson.getTitle() : "");
        holder.description.setText(lesson.getDescription() != null ? lesson.getDescription() : "");
        holder.order.setText("Order: " + lesson.getOrder());

        // Load lesson thumbnail
        Glide.with(holder.itemView.getContext())
                .load(lesson.getThumbnailUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.thumbnail);

        holder.menu.setOnClickListener(v -> {

            PopupMenu popup = new PopupMenu(v.getContext(), holder.menu);
            popup.inflate(R.menu.lesson_menu);

            popup.setOnMenuItemClickListener(item -> {

                if(item.getItemId() == R.id.menu_delete_lesson){

                    FirebaseFirestore.getInstance()
                            .collection("courses")
                            .document(courseId)
                            .collection("lessons")
                            .document(lesson.getId())
                            .delete();

                    return true;
                }

                else if(item.getItemId() == R.id.menu_edit_lesson){

                    showEditDialog(v, lesson);
                    return true;
                }

                return false;
            });

            popup.show();
        });
    }

    private void showEditDialog(View view, Lesson lesson){

        View dialogView = LayoutInflater.from(view.getContext())
                .inflate(R.layout.dialog_add_lesson,null);

        EditText etTitle = dialogView.findViewById(R.id.etLessonTitle);
        EditText etDescription = dialogView.findViewById(R.id.etLessonDescription);
        EditText etVideo = dialogView.findViewById(R.id.etVideoUrl);
        EditText etThumbnail = dialogView.findViewById(R.id.etLessonThumbnail);

        etTitle.setText(lesson.getTitle());
        etDescription.setText(lesson.getDescription());
        etVideo.setText(lesson.getVideoUrl());
        etThumbnail.setText(lesson.getThumbnailUrl());

        new AlertDialog.Builder(view.getContext())
                .setTitle("Edit Lesson")
                .setView(dialogView)
                .setPositiveButton("Update",(dialog,which)->{

                    String title = etTitle.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    String video = etVideo.getText().toString().trim();
                    String thumbnail = etThumbnail.getText().toString().trim();

                    // Auto generate thumbnail if empty
                    if(thumbnail.isEmpty()){
                        thumbnail = generateYoutubeThumbnail(video);
                    }

                    Map<String,Object> update = new HashMap<>();
                    update.put("title",title);
                    update.put("description",description);
                    update.put("videoUrl",video);
                    update.put("thumbnailUrl",thumbnail);

                    FirebaseFirestore.getInstance()
                            .collection("courses")
                            .document(courseId)
                            .collection("lessons")
                            .document(lesson.getId())
                            .update(update);

                })
                .setNegativeButton("Cancel",null)
                .show();
    }

    @Override
    public int getItemCount() {
        return lessonList.size();
    }

    public void moveItem(int fromPosition, int toPosition){

        Lesson fromLesson = lessonList.get(fromPosition);
        lessonList.remove(fromPosition);
        lessonList.add(toPosition, fromLesson);

        notifyItemMoved(fromPosition, toPosition);
    }

    private String generateYoutubeThumbnail(String videoUrl){

        try {

            if(videoUrl.contains("youtube.com/watch?v=")){
                String id = videoUrl.split("v=")[1];
                int ampIndex = id.indexOf('&');
                if(ampIndex != -1){
                    id = id.substring(0, ampIndex);
                }
                return "https://img.youtube.com/vi/" + id + "/0.jpg";
            }

            if(videoUrl.contains("youtu.be/")){
                String id = videoUrl.split("youtu.be/")[1];
                int qIndex = id.indexOf('?');
                if(qIndex != -1){
                    id = id.substring(0, qIndex);
                }
                return "https://img.youtube.com/vi/" + id + "/0.jpg";
            }

        } catch(Exception ignored){}

        return "";
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, description, order;
        ImageView menu, thumbnail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.lessonTitle);
            description = itemView.findViewById(R.id.lessonDescription);
            order = itemView.findViewById(R.id.lessonOrder);
            menu = itemView.findViewById(R.id.menuLesson);
            thumbnail = itemView.findViewById(R.id.lessonThumbnail);
        }
    }


}
