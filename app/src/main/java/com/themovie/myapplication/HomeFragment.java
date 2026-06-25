package com.themovie.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private static final String API_KEY = "33bd4e869c00b25777e2469058881155";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private RecyclerView rvTrending, rvTopRated, rvUpcoming;
    private MovieAdapter adapterTrending, adapterTopRated, adapterUpcoming;
    private List<Movie> listTrending = new ArrayList<>();
    private List<Movie> listTopRated = new ArrayList<>();
    private List<Movie> listUpcoming = new ArrayList<>();
    
    private Movie heroMovie;
    private ImageView ivFeaturedPoster;
    private TextView tvFeaturedTitle;
    private View heroSection, btnPlay;
    private TmdbApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupRetrofit();
        fetchMovies();

        return view;
    }

    private void initViews(View view) {
        rvTrending = view.findViewById(R.id.rvTrending);
        rvTopRated = view.findViewById(R.id.rvTopRated);
        rvUpcoming = view.findViewById(R.id.rvUpcoming);
        ivFeaturedPoster = view.findViewById(R.id.ivFeaturedPoster);
        tvFeaturedTitle = view.findViewById(R.id.tvFeaturedTitle);
        heroSection = view.findViewById(R.id.heroSection);
        btnPlay = view.findViewById(R.id.btnPlay);

        adapterTrending = new MovieAdapter(listTrending);
        adapterTopRated = new MovieAdapter(listTopRated);
        adapterUpcoming = new MovieAdapter(listUpcoming);

        setupHorizontalRecyclerView(rvTrending, adapterTrending);
        setupHorizontalRecyclerView(rvTopRated, adapterTopRated);
        setupHorizontalRecyclerView(rvUpcoming, adapterUpcoming);

        btnPlay.setOnClickListener(v -> {
            if (heroMovie != null) {
                playTrailer(heroMovie.getId());
            }
        });
    }

    private void playTrailer(int movieId) {
        apiService.getMovieVideos(movieId, API_KEY).enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<VideoResponse.Video> videos = response.body().getResults();
                    for (VideoResponse.Video video : videos) {
                        if (video.getSite().equalsIgnoreCase("YouTube") && 
                            video.getType().equalsIgnoreCase("Trailer")) {
                            
                            String videoKey = video.getKey();
                            android.content.Intent intent = new android.content.Intent(
                                android.content.Intent.ACTION_VIEW, 
                                android.net.Uri.parse("https://www.youtube.com/watch?v=" + videoKey)
                            );
                            startActivity(intent);
                            return;
                        }
                    }
                    Toast.makeText(getContext(), "Trailer not available", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load trailer", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupHorizontalRecyclerView(RecyclerView rv, MovieAdapter adapter) {
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(TmdbApiService.class);
    }

    private void fetchMovies() {
        // Fetch Trending
        apiService.getTrendingMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Movie> results = response.body().getResults();
                    if (!results.isEmpty()) {
                        setHeroMovie(results.get(0));
                    }
                    listTrending.clear();
                    listTrending.addAll(results);
                    adapterTrending.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {}
        });

        // Fetch Top Rated
        apiService.getTopRatedMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listTopRated.clear();
                    listTopRated.addAll(response.body().getResults());
                    adapterTopRated.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {}
        });

        // Fetch Upcoming
        apiService.getUpcomingMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listUpcoming.clear();
                    listUpcoming.addAll(response.body().getResults());
                    adapterUpcoming.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {}
        });
    }

    private void setHeroMovie(Movie movie) {
        this.heroMovie = movie;
        if (tvFeaturedTitle != null) tvFeaturedTitle.setText(movie.getTitle());
        String posterUrl = "https://image.tmdb.org/t/p/w500" + movie.getPosterPath();
        if (ivFeaturedPoster != null) {
            Glide.with(this)
                    .load(posterUrl)
                    .placeholder(R.color.surface_variant)
                    .into(ivFeaturedPoster);
            
            // Animation for Hero Section
            heroSection.animate().alpha(1f).setDuration(1000).start();
        }
    }
}
