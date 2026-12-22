<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/b00b8837-eecf-49f4-823b-142c32aacd89

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.
<img width="219" height="420" alt="Знімок екрану_2026-12-22_20-05-24" src="https://github.com/user-attachments/assets/a794e8e2-b14c-4487-b251-81e6fb240a17" />
<img width="225" height="420" alt="Знімок екрану_2026-12-22_20-06-18" src="https://github.com/user-attachments/assets/2e96de2d-3197-4c06-a135-1372188ee4a3" />
<img width="210" height="421" alt="Знімок екрану_2026-12-22_20-04-40" src="https://github.com/user-attachments/assets/20db716e-3875-4d29-a45c-9e28d4b49f56" />
<img width="214" height="412" alt="Знімок екрану_2026-12-22_20-04-10" src="https://github.com/user-attachments/assets/a5488669-f05f-40db-af09-143d938a3c25" />
