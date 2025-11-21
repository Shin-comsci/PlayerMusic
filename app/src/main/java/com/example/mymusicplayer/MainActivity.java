package com.example.mymusicplayer;

import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private ImageView btnPlay, btnDownload;
    private TextView tvAudioDuration;
    private SeekBar seekBar;
    private Spinner spSpeed;

    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler(Looper.getMainLooper());

    private boolean isPrepared = false;
    private boolean isPlaying = false;

    private String mp3Url = "";
    private static final int PERMISSION_CODE = 101;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlay = findViewById(R.id.btnPlay);
        btnDownload = findViewById(R.id.btnDownload);
        tvAudioDuration = findViewById(R.id.tvAudioDuration);
        seekBar = findViewById(R.id.seekBar);
        spSpeed = findViewById(R.id.spSpeed);

        setupSpeedSpinner();
        setupListeners();

        // Fetch default song
        fetchSong("jack harlow");
    }

    // =======================
    // FETCH SONG FROM ITUNES
    // =======================
    private void fetchSong(String query) {
        OkHttpClient client = new OkHttpClient();
        String url = "https://itunes.apple.com/search?term=" + query + "&media=music";

        Request request = new Request.Builder().url(url).build();

        Toast.makeText(this, "Fetching music...", Toast.LENGTH_SHORT).show();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Failed to connect", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String json = response.body().string();
                    JSONObject obj = new JSONObject(json);
                    JSONArray arr = obj.getJSONArray("results");

                    if (arr.length() > 0) {
                        JSONObject music = arr.getJSONObject(0);
                        mp3Url = music.getString("previewUrl");

                        runOnUiThread(() -> prepareAudio(mp3Url));
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // =======================
    // PREPARE AUDIO PLAYER
    // =======================
    private void prepareAudio(String url) {
        releasePlayer();

        mediaPlayer = new MediaPlayer();

        try {
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());

            mediaPlayer.setDataSource(url);

            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                seekBar.setMax(mediaPlayer.getDuration());
                tvAudioDuration.setText(formatTime(mediaPlayer.getDuration()));

                mediaPlayer.start();
                btnPlay.setImageResource(R.drawable.pause);
                updateSeekBar();
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =======================
    // SEEKBAR UPDATE
    // =======================
    private void updateSeekBar() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                    handler.postDelayed(this, 500);
                }
            }
        }, 500);
    }

    // =======================
    // SETUP LISTENERS
    // =======================
    private void setupListeners() {

        btnPlay.setOnClickListener(v -> {
            if (!isPrepared) return;

            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                btnPlay.setImageResource(R.drawable.play);
            } else {
                mediaPlayer.start();
                btnPlay.setImageResource(R.drawable.pause);
            }
        });

        btnDownload.setOnClickListener(v -> {
            Toast.makeText(this, "Download feature coming soon", Toast.LENGTH_SHORT).show();
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null && isPrepared) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // =======================
    // SPEED SPINNER
    // =======================
    private void setupSpeedSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.speed_options,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSpeed.setAdapter(adapter);

        spSpeed.setSelection(1); // default 1.0x

        spSpeed.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (mediaPlayer == null || !isPrepared) return;

                float speed;

                switch (pos) {
                    case 0: speed = 0.5f; break;
                    case 1: speed = 1.0f; break;
                    case 2: speed = 1.5f; break;
                    case 3: speed = 2.0f; break;
                    default: speed = 1.0f;
                }

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    mediaPlayer.setPlaybackParams(mediaPlayer.getPlaybackParams().setSpeed(speed));
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // =======================
    // FORMAT TIME
    // =======================
    private String formatTime(int ms) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
            isPrepared = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }
}
