package com.example.mymusicplayer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.util.List;

public class ApiParser {

    private final Gson gson = new Gson();

    public JsonObject parse(String json) {
        return gson.fromJson(json, JsonObject.class);
    }

    public List<Music> parseSongs(String json) {
        JsonObject response = parse(json);
        return gson.fromJson(response.getAsJsonArray("results"), new TypeToken<List<Music>>(){}.getType());
    }

}
