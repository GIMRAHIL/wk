# Build the APK on GitHub

This project includes a GitHub Actions workflow that will compile a debug APK for you.

## What you do
1. Create a new GitHub repository.
2. Upload all files from this folder into that repository.
3. Open the repository on GitHub.
4. Go to **Actions**.
5. Open **Build Android APK**.
6. Tap **Run workflow**.
7. Wait for the build to finish.
8. Open the finished workflow run and download the artifact named **rahil-workout-companion-debug-apk**.
9. Extract it and install `app-debug.apk` on your Android phone.

## Notes
- The APK is a debug build meant for personal use on your own phone.
- If Android blocks the install, allow installs from your browser or file manager when prompted.
