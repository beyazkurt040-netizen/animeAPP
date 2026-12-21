# AniJW

AniJW is an Android anime catalog and video player built with Kotlin, Jetpack Compose, and AndroidX Media3.

## Data source

The Android app reads only published records from the Supabase Data API:

- `animes`: requires `id` and `is_published`; title, description, poster, and genre fields are read when available.
- `episodes`: requires `anime_id`, `video_url`, and `is_published`; `season_number`, `episode_number`, and `episode_title` are optional.

The app accepts common title and poster field alternatives, caches the last successful catalog, and falls back to its bundled sample catalog when Supabase is empty or unavailable.

Keep Row Level Security enabled. Public read policies should expose only rows where `is_published = true`.

## Video playback

The player uses AndroidX Media3 with HLS support. Store only video URLs that you own or are authorized to distribute.

## Release builds

GitHub Actions builds the signed release APK. The signing keystore and passwords must remain in GitHub Actions Secrets and must never be committed to the repository.

The Supabase publishable key is intended for client apps. Never put a Supabase secret or service-role key in the Android app.
