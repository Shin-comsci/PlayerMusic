package com.example.mymusicplayer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.ViewHolder> {

    private final List<String> items;
    private final LayoutInflater inflater;
    private final Context ctx;

    public PlaylistAdapter(Context context, List<String> items) {
        this.items = items;
        this.inflater = LayoutInflater.from(context);
        this.ctx = context;
    }

    @Override
    public PlaylistAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_playlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(PlaylistAdapter.ViewHolder holder, int position) {
        String name = items.get(position);
        holder.name.setText(name);

        // If you have cover URLs for playlists, replace with real URL list and load here.
        Picasso.get()
                .load("") // no cover URL by default
                .placeholder(R.mipmap.ic_launcher_round)
                .error(R.mipmap.ic_launcher_round)
                .into(holder.cover);

        holder.itemView.setOnClickListener(v -> {
            // handle playlist click
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView cover;
        final TextView name;

        ViewHolder(View view) {
            super(view);
            cover = view.findViewById(R.id.ivPlaylistCover);
            name = view.findViewById(R.id.tvPlaylistName);
        }
    }
}
