# Turbo Browser (Android)

Premium dark Android browser built with Kotlin + Jetpack Compose.

## Features (implemented)
- Home dashboard (search/URL bar, voice search, search engine selector, quick sites, recent/bookmarks/download shortcuts)
- WebView browser (tabs, back/forward/refresh, desktop mode toggle, find in page, share, bookmark, download listener)
- Incognito browsing session (separate tabs, not saved to history; session cleared on close)
- Authorized downloads via Android DownloadManager (progress/status refresh, open/share/retry/cancel/remove)
- Download categories (Videos/Music/Documents/Images/Other + status filters)
- Built-in video/audio player (Media3/ExoPlayer)
- Video/Music library from device media store
- File manager for `Downloads/TurboBrowser`
- Bookmarks and history (Room)
- Settings (DataStore): theme, search engine, homepage, desktop mode, JS/cookies/popup/HTTPS-first flags, text size, download prefs, media player prefs, clear history/cookies/cache
- About screen

## Tech
- Kotlin, Jetpack Compose, Material 3
- WebView, Media3, Room, DataStore, DownloadManager
- MVVM-style `TurboViewModel` + repositories

## Build (local PC/CI)
```bash
gradle assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions
Workflow: `.github/workflows/build-apk.yml` builds debug APK and uploads artifact `TurboBrowser-debug-apk`.

## Notes / Safety
- Supports user-initiated/authorized downloads (direct URLs / browser-downloadable files).
- Does **not** bypass DRM, encrypted streams, login/paywall restrictions, or site protections.
- Some sites block direct downloads; Turbo Browser will only download what Android/WebView/URL can legitimately access.
