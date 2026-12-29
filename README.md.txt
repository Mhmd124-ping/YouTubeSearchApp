# YouTube Video Search App

Android application built with Java, XML, and View Binding that searches YouTube videos using the YouTube Data API v3 and displays results in a RecyclerView.

## Features
- Search input using `EditText` with button and keyboard search action (`IME_ACTION_SEARCH`)
- Network requests via `HttpURLConnection` on a background thread
- Results list in `RecyclerView` displaying title, description, publish time, channel title, and thumbnail loaded with Glide
- `ProgressBar` loading indicator and error handling for empty input, network failure, no results, and invalid/missing API key

## Setup Steps
1. Clone the repository.
2. Open the project in Android Studio.
3. Allow Gradle sync to finish and ensure internet access is enabled.
4. Run the app on an emulator or physical Android device.