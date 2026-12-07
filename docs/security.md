# Security

**Threat model:** a home screen app sees the list of installed apps and, if allowed, location and calendar. The risk is leaking that data or crashing the home screen.

- **Data stays on the phone.** App list, pins, calendar events: never sent anywhere. No analytics, no ads, no accounts.
- **Only network call:** weather, over HTTPS, with location rounded to about 10 km. Nothing else is sent.
- **Permissions:** location and calendar are optional and asked only when you tap the tile. `SET_WALLPAPER` is used only when you pick the Soft background and turn on lock screen sync; with your own wallpaper Soft never changes it. `REQUEST_DELETE_PACKAGES` only opens Android's own uninstall prompt from the icon menu.
- **Signing:** release APKs are signed with a private key in `keystore/` (git-ignored, random password in `keystore/keystore.properties`). Back it up: without it you can't ship updates that install over the old version.
- **Sideloading:** installing needs "Install unknown apps" for the app you open the APK with. Only install APKs you built or got from this project.
- **Reliability:** every external call is wrapped so a failure shows a quiet message instead of crashing the launcher.
