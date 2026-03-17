package com.example.courseplatform.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.courseplatform.R;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerTracker;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants;

import android.net.Uri;

public class VideoPlayerActivity extends AppCompatActivity {

    private YouTubePlayerView youtubePlayerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        youtubePlayerView = findViewById(R.id.youtubePlayerView);

        // FIX 1: Add lifecycle observer FIRST, before adding any listeners.
        // This ensures the player is properly managed across pause/resume/destroy.
        getLifecycle().addObserver(youtubePlayerView);

        String videoUrl = getIntent().getStringExtra("videoUrl");

        if (videoUrl == null || videoUrl.isEmpty()) {
            Toast.makeText(this, "Invalid video URL", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String videoId = extractYoutubeId(videoUrl);

        if (videoId.isEmpty()) {
            Toast.makeText(this, "Invalid YouTube link", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Keep a final reference for use inside the listener
        final String finalVideoId = videoId;

        youtubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {

            @Override
            public void onReady(YouTubePlayer youTubePlayer) {
                // Cue instead of autoplay (better UX — user decides when to play)
                youTubePlayer.cueVideo(finalVideoId, 0);
            }

            // FIX 2: Handle player errors and show a message to the user
            @Override
            public void onError(YouTubePlayer youTubePlayer, PlayerConstants.PlayerError error) {
                Toast.makeText(
                        VideoPlayerActivity.this,
                        "Video failed to load: " + error.name(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // FIX 3: Release the player when Activity is destroyed to prevent memory leaks
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (youtubePlayerView != null) {
            youtubePlayerView.release();
        }
    }

    private String extractYoutubeId(String url) {
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();

            if (host == null) return "";

            // FIX 4: youtu.be short links — parse path directly to avoid
            // getLastPathSegment() returning null on trailing slashes
            if (host.equals("youtu.be") || host.equals("www.youtu.be")) {
                String path = uri.getPath(); // e.g. "/abc123"
                if (path != null && path.length() > 1) {
                    return path.substring(1); // strip the leading "/"
                }
                return "";
            }

            // Standard youtube.com/watch?v=ID
            String videoId = uri.getQueryParameter("v");
            if (videoId != null && !videoId.isEmpty()) return videoId;

            // FIX 5: getLastPathSegment() can return null — guard against it
            // Covers: /shorts/ID  and  /embed/ID
            if (url.contains("shorts/") || url.contains("embed/")) {
                String seg = uri.getLastPathSegment();
                return (seg != null) ? seg : "";
            }

        } catch (Exception ignored) {}

        return "";
    }
}