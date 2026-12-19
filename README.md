# AYAH STUDIO

Android starter project for creating Quran verse videos.

## Current starter features
- Arabic-first home screen.
- Select a background image or video from the device.
- Choose a surah and enter a verse range (initial UI scaffold).
- GitHub Actions workflow builds a debug APK.

## Important
This is the first buildable foundation, not the completed video editor yet.
The Quran text/audio catalogue, verified reciter assets, synchronized captions,
video composition/export, and licensing checks are subsequent implementation
steps. Quranic text must come from a verified source and must never be generated
or paraphrased by an AI model.

## Build
Open this project in Android Studio, allow Gradle sync, then run the `app`
configuration.

GitHub Actions also builds the debug APK on every push to `main` or `master`.
Download it from the workflow run's **Artifacts** section.
