# Get the APK without Android Studio (GitHub builds it for you, free)

1. Create a free account at github.com and make a NEW repository (private is fine).
2. Upload ALL files of this project to it, keeping the folders. From a computer: unzip, open the repo page,
   Add file > Upload files, drag the contents of the `nebulix` folder in (include the hidden `.github` folder).
3. Repo > Settings > Secrets and variables > Actions > New repository secret
   Name: PEXELS_API_KEY   Value: your free key from pexels.com/api
4. Repo > Actions > "Build NEBULIX APK" > Run workflow (it also runs on every upload). Wait about 5-10 minutes.
5. Open the finished run > Artifacts > download `nebulix-apk` (a zip containing app-debug.apk).
   On your phone: unzip it (Files app), tap app-debug.apk and allow "install unknown apps".

If the run shows a red X, open it, copy the red error text and send it to me. The first build may need a fix.
