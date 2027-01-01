# Android Platform References

These are the official platform contracts used for feasibility decisions. Re-check them before each release because platform behavior and target-SDK requirements evolve.

## Quick Settings tiles
- Guide: https://developer.android.com/develop/ui/views/quicksettings-tiles
- API: https://developer.android.com/reference/android/service/quicksettings/TileService
- `TileService` is an extension point for an app-provided tile. The user must add the tile to Quick Settings; it does not replace the OEM panel. Tile lifecycle callbacks must be treated as system-controlled and transient.

## Notification access
- API: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- The listener receives notification posted/removed/ranking callbacks. Declare the service with the platform binding permission and require the user to enable notification access in system settings. Keep content local and do not log sensitive payloads.

## Rendering and blur
- API: https://developer.android.com/reference/android/graphics/RenderEffect
- `RenderEffect` was added in API 31. Therefore blur must be an optional rendering capability with a non-blurred translucent fallback for older devices or unsupported rendering paths. Do not set minSdk based on this API alone.

## Photo selection
- Guide: https://developer.android.com/training/data-storage/shared/photo-picker
- Prefer the system Photo Picker or Storage Access Framework so users select only the images they intend to share with the app. Avoid broad media-library permissions for the wallpaper workflow.

## Permissions and privacy
- Request permissions only when the associated feature is activated.
- Provide an explanation before directing users to sensitive access settings.
- Re-check permission state at runtime; users can revoke access at any time.
- Never treat a granted permission as consent to upload content.

## Implications for the product
The project can provide a custom app-owned control center, app widgets, wallpaper composition and official Quick Settings tiles. It cannot replace OEM SystemUI or promise that all OEM quick toggles are controllable by a third-party app. The system lock screen remains under OS control.
