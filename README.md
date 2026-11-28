# Irish Radio

A simple, free and open-source Android app for listening to Irish radio stations.
No ads, no tracking, no accounts.

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Station list" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Map of local stations" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Favourites" />
</p>

## Features

- **24 stations**: 6 national (RTÉ Radio 1, 2FM, lyric fm, Raidió na Gaeltachta, Today FM, Newstalk) and 18 regional and local
- **Plays in the background**, with controls on the lock screen and in the notification
- **Search** by station name or county
- **Favourites**: tick a station to keep it on the Favourites tab
- **Map** of local stations: pinch to zoom, tap a logo to play
- Works on Android 8.0 and newer

## Privacy

The app has no analytics, no crash reporting and no Google services. It only connects to:

- each **radio station's own streaming server**, when you press play
- **[irish-radio-logos](https://github.com/pau1fitz/irish-radio-logos)** on GitHub Pages, to load station logos

Favourites are stored only on your phone.

## Install

Coming soon to [F-Droid](https://f-droid.org).

Until then, you can build it yourself (see below).

## Building from source

Requirements: JDK 17 or newer and the Android SDK (API 37). Android Studio includes both.

```sh
git clone https://github.com/pau1fitz/irish-radio.git
cd irish-radio
./gradlew :app:installDebug   # build and install on a connected phone
```

## Adding or fixing a station

Stations are listed in
[`app/src/main/java/io/github/pau1fitz/irishradio/data/Stations.kt`](app/src/main/java/io/github/pau1fitz/irishradio/data/Stations.kt).
Each entry has a name, location, map coordinates, stream URL and logo URL.

If a stream has stopped working or a station is missing, please
[open an issue](https://github.com/pau1fitz/irish-radio/issues) or a pull request.

## Built with

Kotlin, Jetpack Compose, [Media3 / ExoPlayer](https://developer.android.com/media/media3),
[Coil](https://coil-kt.github.io/coil/) and Jetpack DataStore.

## Disclaimer

This app is not affiliated with, or endorsed by, any of the radio stations it lists.
It plays the stations' own public internet streams. Station names, logos and
broadcasts belong to their respective owners.

## Licence

Irish Radio is free software, licensed under the
[GNU General Public License v3.0](LICENSE).

The map outline of Ireland comes from [Natural Earth](https://www.naturalearthdata.com/)
(public domain).
