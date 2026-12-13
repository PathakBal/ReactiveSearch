# ReactiveSearch

A Kotlin Android app for exploring how a search screen responds to typing, slow results, and retries. It searches five sample users by name using Jetpack Compose, Material 3, and Kotlin Flow. All data lives in memory, so you can run the demo without a backend or API key.

## Try it

The app waits for a 300 ms pause in typing before searching. The fake repository adds a two-second delay so you can see the loading state and cancel a search.

| Action | Expected result |
| --- | --- |
| Enter `alex` | Alex Morgan and Alex Chen appear. Matching ignores case. |
| Enter `john` | The first completed attempt per repository instance shows a simulated connection error. Tap **Retry** to see John Smith and John Davis. |
| Enter `xyz` | The screen shows “No users found”. |
| Clear the field | The screen returns to “Enter a name to search”. |

To see cancellation, enter `alex`, wait for the loading indicator, then quickly replace the text with `sarah`. Filter Logcat by `tag:ReactiveSearch` to see the first request get cancelled and the second finish.

## Build and run

Use Android Studio with Android SDK Platform 36 and JDK 21. Java and Kotlin both target JVM 17. The app supports Android 8.0 (API 26) and newer.

Open the project root, sync Gradle, select an emulator or connected device, and run the **app** configuration. The first build needs internet access to download dependencies.

From the project root on macOS or Linux, use the included Gradle wrapper.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

On Windows, use `gradlew.bat`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## How search works

1. [SearchScreen](app/src/main/java/com/example/reactivesearch/ui/search/SearchScreen.kt) sends text changes and retry taps to the ViewModel.
2. [SearchViewModel](app/src/main/java/com/example/reactivesearch/ui/search/SearchViewModel.kt) merges debounced queries with retry events. Retry uses the current text immediately.
3. When a new trigger arrives, `flatMapLatest` cancels the previous search. Blank input returns the UI to idle.
4. [FakeSearchRepository](app/src/main/java/com/example/reactivesearch/data/repository/FakeSearchRepository.kt) filters the sample users. The ViewModel exposes idle, loading, success, empty, and error states through a `StateFlow`.

## Tests

[SearchViewModelTest](app/src/test/java/com/example/reactivesearch/ui/search/SearchViewModelTest.kt) uses JUnit and Kotlin Coroutines Test to check the initial state, matching and empty results, debounce timing, cancellation, failure, and retry. These tests run locally without an emulator.
