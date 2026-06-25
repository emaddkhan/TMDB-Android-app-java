package com.themovie.myapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApiService {
    @GET("movie/popular")
    Call<MovieResponse> getPopularMovies(
        @Query("api_key") String apiKey
    );

    @GET("trending/movie/day")
    Call<MovieResponse> getTrendingMovies(
        @Query("api_key") String apiKey
    );

    @GET("tv/on_the_air")
    Call<MovieResponse> getOnTvShows(
        @Query("api_key") String apiKey
    );

    @GET("movie/now_playing")
    Call<MovieResponse> getNowPlayingMovies(
        @Query("api_key") String apiKey
    );

    @GET("movie/top_rated")
    Call<MovieResponse> getTopRatedMovies(@Query("api_key") String apiKey);

    @GET("movie/upcoming")
    Call<MovieResponse> getUpcomingMovies(@Query("api_key") String apiKey);

    @GET("movie/{movie_id}/credits")
    Call<CreditsResponse> getMovieCredits(
        @Path("movie_id") int movieId,
        @Query("api_key") String apiKey
    );

    @GET("movie/{movie_id}/videos")
    Call<VideoResponse> getMovieVideos(
        @Path("movie_id") int movieId,
        @Query("api_key") String apiKey
    );

    @GET("movie/{movie_id}/similar")
    Call<MovieResponse> getSimilarMovies(
        @Path("movie_id") int movieId,
        @Query("api_key") String apiKey
    );
}
