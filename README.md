# Gallery

A native Android gallery app built with **Kotlin + Jetpack Compose + Media3/ExoPlayer**.

## Features

| Feature | Details |
|---|---|
| **Browse media** | Samsung-like *Pictures* tab (3-col grid, date headers) + *Albums* tab (grouped by folder) |
| **Image viewer** | Fullscreen, pinch-to-zoom (1×–5×), pan, swipe left/right between photos/videos |
| **Video player** | ExoPlayer playback, auto-hide controls, standard seek slider |
| **Timeline scrubbing** | Thumbnail strip with draggable handle — drag to step frame-by-frame (like Samsung Gallery) |
| **Permissions** | Android 13 `READ_MEDIA_IMAGES` + `READ_MEDIA_VIDEO`, rationale screen, Settings deeplink |

## Requirements

| Tool | Version |
|---|---|
| Android Studio | Hedgehog (2023.1.1) or newer |
| JDK | 17+ |
| Android SDK | API 33 (Android 13) platform installed |
| Target device / emulator | Android 13+ (API 33+) |

---

## Local Testing

### 1 — Clone and open the project

```bash
git clone <your-repo-url>
cd gallery
git checkout jetski-dev
```

Open the `gallery/` folder in **Android Studio** (*File → Open*).

---

### 2 — Install SDK & sync

1. In Android Studio go to **SDK Manager** → install **Android 13 (API 33)** platform + build tools.
2. Let Gradle sync complete (it downloads all dependencies automatically via the Gradle wrapper).
3. If prompted about the JDK, select **JDK 17** (embedded Studio JDK works).

---

### 3 — Run JVM unit tests (no device needed)

These tests cover pure Kotlin logic and run entirely on the JVM:

```bash
./gradlew :app:testDebugUnitTest
```

Or from Android Studio: right-click `app/src/test/` → **Run 'All Tests'**.

**What is tested (32 tests across 4 suites):**

| Suite | Tests | Covers |
|---|---|---|
| `FormatUtilsTest` | 8 | `formatDurationMs` — zero, negative, seconds, minutes, hours |
| `ThumbnailStripStateTest` | 10 | `FrameCountCalculator.frameCount` — all duration thresholds, min/max bounds, monotonic increase |
| `GalleryViewModelGroupingTest` | 8 | Date-grouping logic — Today/Yesterday/old labels, dedup headers, item order |
| `MediaItemTest` | 6 | `MediaItem` defaults, video duration, `Album` fields, bucket grouping, cover selection |

Expected output:
```
BUILD SUCCESSFUL
32 tests completed, 0 failures
```

---

### 4 — Run on a physical device (recommended)

1. Enable **Developer Options** on your Android 13+ phone.
2. Enable **USB Debugging**.
3. Connect via USB and accept the RSA fingerprint prompt.
4. In Android Studio select your device in the toolbar → click **Run ▶**.

The app will request `READ_MEDIA_IMAGES` and `READ_MEDIA_VIDEO` on first launch — grant both to browse your library.

---

### 5 — Run on an emulator

1. In Android Studio open **Device Manager** → **Create Device**.
2. Choose a Phone hardware profile (e.g. *Pixel 7*).
3. Select **API 33** system image (download if needed).
4. Start the emulator → click **Run ▶**.

> **Note:** The emulator has no media files by default. Push some test images/videos:
> ```bash
> adb push ~/Pictures/test.jpg /sdcard/Pictures/
> adb push ~/Videos/test.mp4  /sdcard/Movies/
> # trigger MediaStore rescan
> adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE \
>     -d file:///sdcard/Pictures/test.jpg
> ```

---

### 6 — Build a debug APK

```bash
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

Install on a connected device:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

### 7 — Manual test checklist

- [ ] Permissions screen appears on first launch; tapping *Grant Permission* shows system dialog
- [ ] **Pictures tab**: grid loads all images + videos sorted newest-first with day headers
- [ ] **Albums tab**: albums show cover image, name, item count
- [ ] Tapping an album opens *Album Detail* screen with its media
- [ ] Tapping an image opens fullscreen viewer; swipe left/right navigates between items
- [ ] Pinch-to-zoom and pan works in the image viewer
- [ ] Tapping a video in the grid or viewer opens the video player
- [ ] Video plays with audio; pause/play button works
- [ ] Seek slider scrubs the video position
- [ ] Timeline thumbnail strip appears and updates during playback
- [ ] Dragging the strip handle seeks to the correct position frame-by-frame
- [ ] Back button/gesture returns to the previous screen in all cases
- [ ] Rotating the device does not crash (Compose handles configuration changes)
- [ ] Adding a new photo/video to the device (e.g. via camera) updates the gallery without restart

---

## Project Structure

```
app/src/main/java/com/nechi/gallery/
├── MainActivity.kt                   # Entry point, permission flow, NavHost
├── data/
│   ├── model/MediaItem.kt            # MediaItem, Album data classes
│   └── repository/MediaRepository.kt # MediaStore queries + ContentObserver Flows
├── ui/
│   ├── common/
│   │   ├── Theme.kt                  # Dark Material 3 color scheme
│   │   ├── Navigation.kt             # Sealed Screen route definitions
│   │   ├── MediaGrid.kt              # Reusable 3-col grid (video badges, duration)
│   │   └── PermissionScreen.kt       # Permission rationale + Settings deeplink
│   ├── gallery/
│   │   ├── GalleryListItem.kt        # Sealed interface: Header | Media
│   │   ├── GalleryViewModel.kt       # allMedia StateFlow + date-grouping logic
│   │   ├── PicturesScreen.kt         # Pictures tab UI
│   │   └── MainScreen.kt             # TabRow scaffold (Pictures / Albums)
│   ├── albums/
│   │   ├── AlbumsViewModel.kt        # albums + per-bucket media StateFlows
│   │   ├── AlbumsScreen.kt           # 2-col album grid
│   │   └── AlbumDetailScreen.kt      # Per-album media grid
│   ├── viewer/
│   │   └── ImageViewerScreen.kt      # HorizontalPager, pinch-zoom, video thumbnail
│   └── player/
│       ├── FrameCountCalculator.kt   # Pure adaptive frame-count logic
│       ├── ThumbnailStripState.kt    # Background MMR frame extraction
│       ├── TimelineStrip.kt          # Canvas thumbnail strip + draggable handle
│       └── VideoPlayerScreen.kt      # ExoPlayer + controls + timeline
└── util/
    └── FormatUtils.kt                # formatDurationMs (h:mm:ss / m:ss)
```
