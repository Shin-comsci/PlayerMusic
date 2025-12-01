package com.example.mymusicplayer;

import androidx.appcompat.app.AppCompatActivity;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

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
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        Fragment musicListFragment = new MusicList();
        Fragment searchMusicFragment = new SearchMusic();
        Fragment profileFragment = new Profile();

        setCurrentFragment(musicListFragment);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.musicList) {
                setCurrentFragment(musicListFragment);
            } else if (itemId == R.id.search_music) {
                setCurrentFragment(searchMusicFragment);
            } else if (itemId == R.id.profile) {
                setCurrentFragment(profileFragment);
            }

            return true;
        });

//        btnPlay = findViewById(R.id.btnPlay);
//        btnDownload = findViewById(R.id.btnDownload);
//        tvAudioDuration = findViewById(R.id.tvAudioDuration);
//        seekBar = findViewById(R.id.seekBar);
//        spSpeed = findViewById(R.id.spSpeed);
//
//        setupSpeedSpinner();
//        setupListeners();

        // Fetch default song
    }

    private void setCurrentFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
//
//    // =======================
//    // PREPARE AUDIO PLAYER
//    // =======================
//    private void prepareAudio(String url) {
//        releasePlayer();
//
//        mediaPlayer = new MediaPlayer();
//
//        try {
//            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
//                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
//                    .build());
//
//            mediaPlayer.setDataSource(url);
//
//            mediaPlayer.setOnPreparedListener(mp -> {
//                isPrepared = true;
//                seekBar.setMax(mediaPlayer.getDuration());
//                tvAudioDuration.setText(formatTime(mediaPlayer.getDuration()));
//
//                mediaPlayer.start();
//                btnPlay.setImageResource(R.drawable.pause);
//                updateSeekBar();
//            });
//
//            mediaPlayer.prepareAsync();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    // =======================
//    // SEEKBAR UPDATE
//    // =======================
//    private void updateSeekBar() {
//        handler.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
//                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
//                    handler.postDelayed(this, 500);
//                }
//            }
//        }, 500);
//    }
//
//    // =======================
//    // SETUP LISTENERS
//    // =======================
//    private void setupListeners() {
//
//        btnPlay.setOnClickListener(v -> {
//            if (!isPrepared) return;
//
//            if (mediaPlayer.isPlaying()) {
//                mediaPlayer.pause();
//                btnPlay.setImageResource(R.drawable.play);
//            } else {
//                mediaPlayer.start();
//                btnPlay.setImageResource(R.drawable.pause);
//            }
//        });
//
//        btnDownload.setOnClickListener(v -> {
//            Toast.makeText(this, "Download feature coming soon", Toast.LENGTH_SHORT).show();
//        });
//
//        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                if (fromUser && mediaPlayer != null && isPrepared) {
//                    mediaPlayer.seekTo(progress);
//                }
//            }
//
//            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
//            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
//        });
//    }
//
//    // =======================
//    // SPEED SPINNER
//    // =======================
//    private void setupSpeedSpinner() {
//        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
//                this,
//                R.array.speed_options,
//                android.R.layout.simple_spinner_item
//        );
//
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        spSpeed.setAdapter(adapter);
//
//        spSpeed.setSelection(1); // default 1.0x
//
//        spSpeed.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
//                if (mediaPlayer == null || !isPrepared) return;
//
//                float speed;
//
//                switch (pos) {
//                    case 0: speed = 0.5f; break;
//                    case 1: speed = 1.0f; break;
//                    case 2: speed = 1.5f; break;
//                    case 3: speed = 2.0f; break;
//                    default: speed = 1.0f;
//                }
//
//                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
//                    mediaPlayer.setPlaybackParams(mediaPlayer.getPlaybackParams().setSpeed(speed));
//                }
//            }
//
//            @Override public void onNothingSelected(AdapterView<?> parent) {}
//        });
//    }
//
//    // =======================
//    // FORMAT TIME
//    // =======================
//    private String formatTime(int ms) {
//        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms);
//        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60;
//        return String.format("%02d:%02d", minutes, seconds);
//    }
//
//    private void releasePlayer() {
//        if (mediaPlayer != null) {
//            mediaPlayer.release();
//            mediaPlayer = null;
//            isPrepared = false;
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        releasePlayer();
//    }
}
