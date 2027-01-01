# Theme Engine MVP

## First milestone
- Built-in iOS-inspired, Liquid Glass, Pixel Minimal and Midnight presets.
- Persist selected preset locally and apply its palette, app-grid density and icon-container geometry to the app-owned launcher.
- Expose a public Android HOME activity which the user explicitly selects as the default launcher.
- Query launcher activities only; no broad package permission is requested.

## Platform boundaries
- This is a third-party launcher, not an OEM theme package. It does not replace HyperOS SystemUI, secure lock screen, notification shade, status bar or system dialogs.
- App icons are the installed apps' existing launcher icons placed in theme-shaped containers. This MVP does not install icon packs or rewrite app resources.
- Wallpapers, widgets, notification presentation, gestures, search and manual icon assignment remain later milestones.
- The user can restore the previous launcher through Android Home app settings.

## Next steps
1. Validate launcher behavior on API 26–37 and HyperOS.
2. Add searchable app drawer, dock pinning, wallpaper integration and editable grid.
3. Add icon-pack import through supported launcher/icon-pack contracts.
4. Add optional notification and widget surfaces with explicit consent.


## Opt-in notification center

- An app-owned notification inbox is available through `ThemeNotificationCenterActivity`.
- Reading notifications requires the user to explicitly enable the listener from Android's Notification Access settings; the app does not grant itself access.
- The listener excludes ongoing notifications and keeps a minimal in-memory snapshot (app label, title, text, timestamp, notification key). It does not persist notification content to disk.
- Access can be revoked at any time from system settings. OEM restrictions may affect listener delivery.
- This is an app-owned view, not a replacement for the system notification shade or lock-screen notifications.


## Launcher app search

The home launcher includes a live, case-insensitive app-label filter over launchable activities. It filters the visible grid locally and does not transmit installed-app names or search terms. Android package visibility remains limited to launcher activities declared by the manifest query.


## Android home-screen widgets

The launcher now hosts Android App Widgets using `AppWidgetHost` and the system widget picker. The user chooses each widget through the Android-provided picker; selected widget IDs are stored locally in app preferences. Widgets are rendered inside the launcher and can be removed from the launcher. Provider configuration and rendering remain controlled by the widget provider and Android host APIs. This does not create widgets on the OEM HyperOS home screen; it hosts them only while Universal Launcher is the active home app.


## Editable favorite dock

Users can pin up to five installed launcher apps from the app grid. Pins are stored locally as package names and shown in a dedicated dock row; selecting a pinned item launches that package. Pins can be removed from the same grid action. The dock is part of Universal Launcher only and does not modify the OEM launcher layout.


## Installed icon packs

Theme Studio can discover installed icon pack activities advertising common ADW, Nova, or Tesla theme actions. The selected pack package is stored locally. The launcher reads the pack's `appfilter.xml` component-to-drawable mappings and uses matching drawable resources for app icons, falling back to the app's original icon when the pack has no mapping or cannot be read. Only the three declared package-visibility intent actions are queried; no broad package inventory permission is requested. Compatibility depends on the icon pack's metadata and resource layout, so not every pack is guaranteed to work.
