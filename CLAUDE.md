# Immich Swipe (fork)

Android app for sorting an Immich photo library by swiping. Kotlin, Jetpack Compose (Material 3), Room, DataStore, Retrofit/Gson, Coil, Media3. Single `app` module, package `com.minos2020.immichswipe`.

`origin` is the friven-dev fork and `upstream` is Minos2020. Feature work goes on `feature/*` branches; the main branch is `master`. Push only when asked.

## Build and test

Needs JDK 17+; Android Studio's bundled `jbr` works as `JAVA_HOME`.

```
./gradlew testDebugUnitTest
./gradlew testDebugUnitTest --tests "*SwipeViewModelTest"
./gradlew assembleBeta        # app/build/outputs/apk/beta/app-beta.apk
```

- **If the checkout is in OneDrive, Gradle fails** because OneDrive locks `app/build`. Copy the project (without `build`, `.gradle`, `.git`) to a folder outside OneDrive and build there. Edit and commit in the original.
- **Test on a phone with `beta`, not `debug`.** Debug builds visibly lag while swiping. Beta runs at release speed and shares debug's app ID (`.debug`) and signing key, so `adb install -r` over either keeps the login and swipes. The release app installs separately under the same name and icon.
- The phone can be in use by its owner: check before sending taps over adb, and never confirm a sync or delete there.

## Layout

Under `app/src/main/java/com/minos2020/immichswipe/`:

- `feature/{auth,home,swipe,settings}`: one Screen, ViewModel, UiState and factory each. The Screen files are very large, so grep before reading.
- `data/repository`: all data access. `data/api`: Retrofit. `data/local`: Room. `data/datastore`: preferences.
- `core`: session, logging, enums, `CameraFilter`. `domain/model`: Immich models.

There is no DI framework or navigation library. `MainActivity` builds the repositories and passes them down; a new ViewModel dependency means updating its factory and `SwipeViewModelTest`/`HomeViewModelTest`. The current API client lives in the `SessionManager` singleton.

A new preference touches `SessionDataStore`, `SessionRepository`, the UiState and ViewModel that use it, and `SettingsScreen`.

## How sorting works

- A swipe only writes a `swipe_decisions` row with `isSynced = false`. Immich changes when the user syncs: per album in `SwipeViewModel`, or everything in `HomeViewModel.syncAll()`. Keep the two consistent.
- KEEP and SKIP never call the server. DELETE goes to Immich's trash (`force = false`); never make it permanent. ARCHIVE and LOCK set `visibility`.
- Adding to or removing from an album is the exception: it calls Immich immediately.
- Decisions are keyed by `(assetId, userId)`, so one photo has one decision across all albums. The row's `albumId` is informational; use the `album_assets` table for membership.
- `wasSyncedSkip` marks a photo that was already a synced SKIP. Preserve it when rewriting a decision.
- All local queries are per `userId`; never leak one account's state into another.
- "All", "Orphans" and "Skipped" are virtual albums (`Album.VIRTUAL_*_ID`), not Immich IDs. Don't send them to the API.

In `SwipeViewModel.loadAssetsAndDecisions`, a `combine` rebuilds the photo list and re-emits on every swipe:

- Keep expensive work there cached, as the camera filter does, or swiping stutters.
- To drop a photo from the list, filter `allAssetsFoundFlow`. Editing `uiState.assets` alone is overwritten on the next emission.

## Pitfalls

- **Room:** a schema change needs a version bump and a `Migration` registered in `AppDatabase`. Destructive fallback is on, so a missing migration silently wipes the user's unsynced decisions.
- **Large ID lists:** batch them in chunks of `DB_BATCH_SIZE`, as `SwipeDecisionRepository` does.
- **DELETE with a body** needs `@HTTP(method = "DELETE", hasBody = true)`; `@DELETE` won't work.
- **HTTP logging stays at `BASIC`.** `BODY` logs the API key and slows swiping.
- **Never log, commit or enter the user's Immich API key.** This fork is public: keep server URLs and device addresses out too.
- **New Immich endpoints** may need another API key permission. Update the list in `README.md` and `README.fr.md`.

## Conventions

- User-facing text goes in string resources: `values` (English default), `values-en`, `values-fr` and `values-es`. Add each new string to all four. Escape apostrophes as `\'`; `sed` tends to eat the backslash.
- Most existing comments and log messages are in French; either language is fine. Log through `AppLogger`, not `android.util.Log`.
- In coroutines, rethrow `CancellationException` before handling a caught `Exception`.
- ViewModel tests use MockK with `MainDispatcherRule`; database tests use Robolectric with in-memory Room.
