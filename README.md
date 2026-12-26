# Blooket Toolbox (Android)

A mobile companion shell with a built-in Blooket WebView and a locally stored reward log.

## Features in this starter
- Opens Blooket inside the app.
- Best-effort mode detection based on visible page text.
- Manually logged reward history saved on the device.
- Compact bottom companion panel.

## Build
The GitHub Actions workflow builds a debug APK automatically on pushes to `main` and can also be started manually.

Download the APK from the workflow run's **Artifacts** section.

## Limitations
- Mode detection is best-effort and may not identify every mode.
- Reward logging is manual; the app does not reveal hidden server data or unreleased rewards.
- Blooket login and gameplay compatibility inside Android WebView can vary. If Blooket blocks or does not support embedded WebView, use a supported browser.
- This is a starter app, not a full game-integrated ESP or answer automation tool.
