# Build and release

Debug APK (testing): Android Studio > Build > Build APK(s)  (or `./gradlew assembleDebug`)
Output: app/build/outputs/apk/debug/app-debug.apk

Release for Google Play:
1. Build > Generate Signed Bundle / APK > Android App Bundle > create a keystore (back it up, never commit it).
2. Choose the `release` variant and finish. Upload the .aab in Play Console.
3. Before publishing: host a real privacy policy URL, fill Play's Data safety form (AdMob advertising ID, Pexels network use), add the AdMob app-ads.txt if asked.

AdMob safety: do NOT tap your own ads. To test safely on your phone, add its test-device ID to local.properties:
ADMOB_TEST_DEVICES=YOUR_DEVICE_ID   (the ID is printed in Logcat when an ad loads)
