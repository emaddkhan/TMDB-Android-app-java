package com.themovie.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovieDetailActivity extends AppCompatActivity {

    private static final String API_KEY = "33bd4e869c00b25777e2469058881155";
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    private ImageView ivBackdrop;
    private TextView tvTitle, tvRating, tvReleaseDate, tvOverview;
    private MaterialButton btnPlay, btnDownload;
    private RecyclerView rvCast, rvSimilar;
    
    private CastAdapter castAdapter;
    private MovieAdapter similarAdapter;
    
    private List<CreditsResponse.Cast> castList = new ArrayList<>();
    private List<Movie> similarList = new ArrayList<>();
    
    private TmdbApiService apiService;
    private Movie movie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        movie = (Movie) getIntent().getSerializableExtra("movie");
        if (movie == null) {
            finish();
            return;
        }

        initViews();
        setupRetrofit();
        populateData();
        
        fetchCast();
        fetchTrailer();
        fetchSimilarMovies();
    }

    private void initViews() {
        ivBackdrop = findViewById(R.id.ivBackdrop);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvRating = findViewById(R.id.tvDetailRating);
        tvReleaseDate = findViewById(R.id.tvDetailReleaseDate);
        tvOverview = findViewById(R.id.tvOverview);
        btnPlay = findViewById(R.id.btnPlayDetail);
        btnDownload = findViewById(R.id.btnDownloadDetail);
        rvCast = findViewById(R.id.rvCast);
        rvSimilar = findViewById(R.id.rvSimilar);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        castAdapter = new CastAdapter(castList);
        rvCast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCast.setAdapter(castAdapter);

        similarAdapter = new MovieAdapter(similarList);
        rvSimilar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSimilar.setAdapter(similarAdapter);
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(TmdbApiService.class);
    }

    private void populateData() {
        tvTitle.setText(movie.getTitle());
        
        // Simulating Netflix "Match" style
        double vote = movie.getVoteAverage();
        int match = (int) (vote * 10);
        tvRating.setText(match + "% Match");
        
        if (movie.getReleaseDate() != null && movie.getReleaseDate().length() >= 4) {
            tvReleaseDate.setText(movie.getReleaseDate().substring(0, 4));
        } else {
            tvReleaseDate.setText(movie.getReleaseDate());
        }
        
        tvOverview.setText(movie.getOverview());

        Glide.with(this)
                .load(movie.getFullBackdropPath())
                .into(ivBackdrop);
    }

    private void fetchCast() {
        apiService.getMovieCredits(movie.getId(), API_KEY).enqueue(new Callback<CreditsResponse>() {
            @Override
            public void onResponse(Call<CreditsResponse> call, Response<CreditsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    castList.clear();
                    castList.addAll(response.body().getCast());
                    castAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<CreditsResponse> call, Throwable t) {}
        });
    }

    private void fetchTrailer() {
        apiService.getMovieVideos(movie.getId(), API_KEY).enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (VideoResponse.Video video : response.body().getResults()) {
                        if (video.getType().equals("Trailer") && video.getSite().equals("YouTube")) {
                            btnPlay.setOnClickListener(v -> {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + video.getKey()));
                                startActivity(intent);
                            });
                            return;
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {}
        });
    }

    private void fetchSimilarMovies() {
        apiService.getSimilarMovies(movie.getId(), API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    similarList.clear();
                    similarList.addAll(response.body().getResults());
                    similarAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {}
        });
    }
}
