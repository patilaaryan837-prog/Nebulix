# NEBULIX assets

## Logo (optional - the app draws its own futuristic emblem if you add nothing)
| Your file | Put it here | Used for |
|---|---|---|
| logo.png | app/src/main/res/drawable-nodpi/nebulix_logo.png | Splash animation (replaces the built-in emblem) |
| splash_background.png | app/src/main/res/drawable-nodpi/splash_background.png | Optional |
| app_icon.png | Android Studio > right-click `res` > New > Image Asset > Foreground layer > your file | Launcher icon |

## Fonts (optional, free at fonts.google.com)
Create folder app/src/main/res/font/ and add (lowercase names):
- orbitron_bold.ttf  -> "NEBULIX" logo text + headings
- brand_script.ttf   -> "Made by Aaryan Patil" credit (try Great Vibes or Pacifico)

## Setup
1. local.properties:  PEXELS_API_KEY=your_free_key   (pexels.com/api)
2. nebulix-ads.properties already holds your real AdMob IDs.
3. app/build.gradle.kts: applicationId must equal the package name registered in AdMob.
