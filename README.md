# Distance Calculator by Venkat (Android)

Free Android learning app. Detects device location, geocodes a destination using Android's built-in Geocoder, calculates straight-line distance, and opens Google Maps for driving, transit or walking directions.

## Build in Android Studio
1. Install Android Studio from https://developer.android.com/studio
2. Unzip this project. In Android Studio choose **Open** and select the unzipped `DistanceCalculatorByVenkat` folder.
3. Let Android Studio install Gradle/Android SDK components and sync the project. Use JDK 17 (Android Studio bundled JDK).
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Find `app/build/outputs/apk/debug/app-debug.apk` and transfer it to your phone.
6. On your Android phone, open the APK using Files and approve installation from that source when prompted. Turn on Location, launch the app and allow location access.
7. Enter a destination such as `Marina Beach, Chennai`, tap **Calculate distance**, then try Car/Bus/Walking directions.

## Notes
- The phone's built-in Geocoder may need network access and may not work on all devices; Google Maps directions buttons work independently of geocoding.
- The app shows straight-line distance only. Actual road routes and transit availability are provided by Google Maps.
- No Maps SDK, Places API or Routes API key is used. No Play Store account is required for direct APK testing.
- The generated debug APK is suitable for personal testing, not public store release. For public distribution, generate a signed release APK or AAB and keep the signing key safe.
- This source project has not been compiled in this environment because Android SDK/Gradle are not installed here.
