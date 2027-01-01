# Android Platform References

These are the official platform contracts used for feasibility decisions. Re-check them before each release because platform behavior and target-SDK requirements evolve.

## Quick Settings tiles
- Guide: https://developer.android.com/develop/ui/views/quicksettings-tiles
- API: https://developer.android.com/reference/android/service/quicksettings/TileService
- `TileService` is an extension point for an app-provided tile. The user must add the tile to Quick Settings; it does not replace the OEM panel. Tile lifecycle callbacks must be treated as system-controlled and transient.
- Android 13 / API 33+: `StatusBarManager.requestAddTileService` can show the system's user-confirmation prompt. Older versions require manual addition from the Quick Settings editor.
- API reference: https://developer.android.com/reference/android/app/StatusBarManager#requestAddTileService(android.content.ComponentName,java.lang.CharSequence,android.graphics.drawable.Icon,java.util.concurrent.Executor,java.util.function.Consumer)

## Notification access
- API: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- The listener receives notification posted/removed/ranking callbacks. Declare the service with the platform binding permission and require the user to enable notification access in system settings. Keep content local and do not log sensitive payloads.

## Rendering and blur
- API: https://developer.android.com/reference/android/graphics/RenderEffect
- `RenderEffect` was added in API 31. Therefore blur must be an optional rendering capability with a non-blurred translucent fallback for older devices or unsupported rendering paths. Do not set minSdk based on this API alone.

## Photo selection
- Guide: https://developer.android.com/training/data-storage/shared/photo-picker
- Contract: https://developer.android.com/reference/androidx/activity/result/contract/ActivityResultContracts.PickVisualMedia
- The app uses `ActivityResultContracts.PickVisualMedia` for a single image. It prefers the system Photo Picker and falls back to `ACTION_OPEN_DOCUMENT` when needed. The returned URI is read-only; decode through `ContentResolver` and do not assume it is writable.
- Prefer the system Photo Picker or Storage Access Framework so users select only the images they intend to share with the app. Avoid broad media-library permissions for the wallpaper workflow.

## Applying a wallpaper
- API: https://developer.android.com/reference/android/app/WallpaperManager
- The prototype applies the user's selected image with `WallpaperManager.setBitmap` and declares the normal `SET_WALLPAPER` permission. The current implementation targets the system wallpaper only; lock-screen-only targeting is not implemented.
- The image is decoded to a bounded preview bitmap before use to limit memory pressure. The user explicitly triggers the wallpaper change from the app.

## Permissions and privacy
- Request permissions only when the associated feature is activated.
- Provide an explanation before directing users to sensitive access settings.
- Re-check permission state at runtime; users can revoke access at any time.
- Never treat a granted permission as consent to upload content.

## Implications for the product
The project can provide a custom app-owned control center, app widgets, wallpaper composition and official Quick Settings tiles. It cannot replace OEM SystemUI or promise that all OEM quick toggles are controllable by a third-party app. The system lock screen remains under OS control.


## On-device subject segmentation
- Official guide: https://developers.google.com/ml-kit/vision/subject-segmentation/android
- API reference: https://developers.google.com/android/reference/com/google/mlkit/vision/segmentation/subject/SubjectSegmenter
- The app uses `com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1` with the foreground bitmap output. This API requires Android API 24+ (the app minimum is API 26), is currently beta, and is delivered as an unbundled model through Google Play services.
- The model may need to download on first use. The UI must surface initialization/model failures and allow retry. Segmentation is performed on-device after model delivery; selected images are not uploaded by this workflow.
- Current implementation produces a static depth-style composite (softened background + crisp foreground). It is not a live parallax wallpaper and does not replace the OEM lock-screen depth feature.
