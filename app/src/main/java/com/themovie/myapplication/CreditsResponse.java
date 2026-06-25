package com.themovie.myapplication;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreditsResponse {
    @SerializedName("cast")
    private List<Cast> cast;

    public List<Cast> getCast() { return cast; }

    public static class Cast {
        @SerializedName("name")
        private String name;
        @SerializedName("character")
        private String character;
        @SerializedName("profile_path")
        private String profilePath;

        public String getName() { return name; }
        public String getCharacter() { return character; }
        public String getProfilePath() {
            if (profilePath == null || profilePath.isEmpty()) return null;
            return "https://image.tmdb.org/t/p/w200" + profilePath;
        }
    }
}
