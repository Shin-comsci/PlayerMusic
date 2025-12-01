package com.example.mymusicplayer;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicList extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private MusicAdapter adapter;
    private ExecutorService executor;
    private final MusicClient musicClient = new MusicClient();

    private static final int PAGE_SIZE = 25;
    private int currentOffset = 0;
    private boolean isLoading = false;
    private boolean hasMore = true;
    private LinearLayoutManager layoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        executor = Executors.newSingleThreadExecutor();

        View view = inflater.inflate(R.layout.fragment_music_list, container, false);
        recyclerView = view.findViewById(R.id.rvMusic);
        progressBar = view.findViewById(R.id.pbLoading);

        layoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(layoutManager);
        adapter = new MusicAdapter(new ArrayList<Music>(), music -> {
            ArrayList<String> urls = new ArrayList<>();
            ArrayList<String> titles = new ArrayList<>();
            ArrayList<String> artists = new ArrayList<>();
            ArrayList<String> artworks = new ArrayList<>();

            urls.add(music.UrlLagu != null ? music.UrlLagu : "");
            titles.add(music.JudulLagu != null ? music.JudulLagu : "");
            artists.add(music.Penyenanyi != null ? music.Penyenanyi : "");
            artworks.add(music.FotoAlbum != null ? music.FotoAlbum : "");

            PlayerFragment pf = PlayerFragment.newInstance(urls, titles, artists, artworks, 0);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.flFragment, pf)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerView.setAdapter(adapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (dy <= 0) return;
                int total = adapter.getItemCount();
                int lastVisible = layoutManager.findLastVisibleItemPosition();
                // trigger when 5 items remain
                if (!isLoading && hasMore && lastVisible >= total - 5) {
                    loadMore();
                }
            }
        });

        loadMore();
        return view;
    }

    private void loadMore() {
        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);
        int offsetToLoad = currentOffset;

        // ensure executor is available (recreate if it was shutdown)
        if (executor == null || executor.isShutdown() || executor.isTerminated()) {
            executor = Executors.newSingleThreadExecutor();
        }

        executor.execute(() -> {
            try {
                String json = musicClient.searchSongs("a", PAGE_SIZE, offsetToLoad);
                List<Music> list = parseSongs(json);
                requireActivity().runOnUiThread(() -> {
                    if (offsetToLoad == 0) {
                        adapter.setData(list);
                    } else {
                        adapter.appendData(list);
                    }
                    currentOffset += list.size();
                    if (list.size() < PAGE_SIZE) {
                        hasMore = false;
                    }
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                });
            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() -> {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "Failed to load songs", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private List<Music> parseSongs(String json) throws Exception {
        List<Music> list = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray results = root.optJSONArray("results");
        if (results == null) return list;

        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.getJSONObject(i);
            String trackName = item.optString("trackName", "");
            String artistName = item.optString("artistName", "");
            String genre = item.optString("primaryGenreName", "");
            String releaseDate = item.optString("releaseDate", "");
            String artwork = item.optString("artworkUrl100", "");
            String previewUrl = item.optString("previewUrl", "");

            String year = "";
            if (!releaseDate.isEmpty() && releaseDate.length() >= 4) {
                year = releaseDate.substring(0, 4);
            }

            Music music = new Music(trackName, genre, artistName, year, artwork, previewUrl);
            list.add(music);
        }
        return list;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
        executor = null;
    }
}
