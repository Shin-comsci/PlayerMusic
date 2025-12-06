package com.example.mymusicplayer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class Profile extends Fragment {

    private static final String ARG_USERNAME = "arg_username";
    private static final String ARG_PHOTO = "arg_photo";
    private static final String ARG_PLAYLISTS = "arg_playlists";

    private String userName;
    private String photoUrl;
    private ArrayList<String> playlists;

    public Profile() { }

    public static Profile newInstance(String username, String photoUrl, ArrayList<String> playlists) {
        Profile fragment = new Profile();
        Bundle args = new Bundle();
        args.putString(ARG_USERNAME, username);
        args.putString(ARG_PHOTO, photoUrl);
        args.putStringArrayList(ARG_PLAYLISTS, playlists);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userName = getArguments().getString(ARG_USERNAME);
            photoUrl = getArguments().getString(ARG_PHOTO);
            playlists = getArguments().getStringArrayList(ARG_PLAYLISTS);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        ImageView ivProfile = v.findViewById(R.id.ivProfile);
        TextView tvUserName = v.findViewById(R.id.tvUserName);
        Button btnLogin = v.findViewById(R.id.btnLogin);
        RecyclerView rvPlaylists = v.findViewById(R.id.rvPlaylists);

        tvUserName.setText(userName != null ? userName : "Unknown");
        // Picasso dependency required: implementation 'com.squareup.picasso:picasso:2.8'
        if (photoUrl != null && !photoUrl.isEmpty()) {
            Picasso.get()
                    .load(photoUrl)
                    .placeholder(R.mipmap.ic_launcher_round)
                    .error(R.mipmap.ic_launcher_round)
                    .into(ivProfile);
        } else {
            ivProfile.setImageResource(R.mipmap.ic_launcher_round);
        }

        if (playlists == null) playlists = new ArrayList<>();

        PlaylistAdapter adapter = new PlaylistAdapter(getContext(), playlists);
        rvPlaylists.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPlaylists.setAdapter(adapter);

        btnLogin.setOnClickListener(view -> {
            // implement edit profile flow (open dialog / activity) as needed
        });

        return v;
    }
}
