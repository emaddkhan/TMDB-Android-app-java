# TMDB Android App (Java)

An Android movie app built in **Java** as a university project by [Emad Khan](https://github.com/emaddkhan), powered by [The Movie Database (TMDB) API](https://www.themoviedb.org/). It was my first Java Android app.

## Features
- Splash screen, sign-up and login screens
- Home, Popular and TV sections (fragments with bottom navigation style flow)
- Movie lists with posters via RecyclerView adapters
- Movie detail screen with cast and video/trailer data
- TMDB API integration through a dedicated API service layer (`TmdbApiService`) with typed response models (`MovieResponse`, `CreditsResponse`, `VideoResponse`)

## Tech stack
| Layer | Technology |
|---|---|
| Language | Java |
| Platform | Android (Gradle Kotlin DSL build) |
| UI | XML layouts, fragments, RecyclerView |
| Data | TMDB API |
| Tests | JUnit unit test + instrumented test scaffolding |

## Project structure
```
app/src/main/java/com/themovie/myapplication/
  SplashActivity, LoginActivity, SignUpActivity, MainActivity
  HomeFragment, PopularFragment, TvFragment
  MovieDetailActivity
  MovieAdapter, CastAdapter
  TmdbApiService, Movie, MovieResponse, CreditsResponse, VideoResponse
app/src/main/res/        Layouts, drawables and resources
```

## Getting started
1. Open the project in Android Studio.
2. Add your own TMDB API key where the API service expects it (get a free key from [themoviedb.org](https://www.themoviedb.org/settings/api)) — never commit real keys.
3. Run on an emulator or device with the standard Run button, or build an APK via **Build > Build APK(s)**.

## Author
**Emad Khan** — Software Engineering student & developer
- GitHub: [@emaddkhan](https://github.com/emaddkhan)
- LinkedIn: [emad-khan-38046329b](https://www.linkedin.com/in/emad-khan-38046329b/)

---
**Portfolio:** [emaddkhan.vercel.app](https://emaddkhan.vercel.app) — Emad Khan, Frontend & React Developer
