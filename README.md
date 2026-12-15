# Slingwake 1.0

The installed APK and the included AAB use Google sample ad IDs and earn nothing. The bundle is suitable for testing. Do not submit this test bundle as the public monetized release.

## Revenue setup

1. Register the Android game in AdMob under studio.slingwake.game and create one rewarded ad unit. Reward is one revive in Endless flight. There are no paid items or mandatory videos. Confirm availability of the app name and package before submission.
2. Configure AdMob Privacy & messaging for the markets you serve. Confirm audience settings before launching. This integration assumes a general audience. Review requirements if targeting children. Register your physical test devices in AdMob before testing your own IDs. Never click live ads for testing.
3. On a test device and network that permit Google ads, check a full video, early dismissal, ad failure, offline play, and a second crash after a reward. Only an earned callback grants a revive. Test with the sample IDs first. Confirm a real test video before launch. The connected phone routed the ad hosts to loopback during development, so the full video was not verified.
4. In PowerShell, run the following from the Slingwake folder with your two actual AdMob identifiers.

       .\production.ps1 -AppId 'YOUR_ANDROID_ADMOB_APP_ID' -RewardedId 'YOUR_REWARDED_AD_UNIT_ID'

   The script stores both IDs in private/ads.properties, builds and verifies the signed files and creates release/Slingwake-production.aab. The default build uses the IDs from that file whenever present. Remove that configuration locally to restore Google sample IDs. The tool checks format, publisher match and sample IDs. It cannot verify account ownership, payment setup or approval.
5. Back up private/upload.p12 and private/upload.properties securely. The latter holds the password in plain text. Keep both out of releases and source control. The upload key is unique to Slingwake. Increment versionCode after any bundle has been submitted.
6. Review store/privacy.html and publish it on your public website. Include your developer contact, set up any required app-ads.txt verification and add the store listing text and graphics. Declare ads, advertising ID use, content rating, target audience, data safety and unrestricted game access. Google SDKs collect data even though the game runs locally.
7. Upload the production AAB through Play Console internal testing. Review pre-launch reports, check multiple Android versions, run required closed testing and apply for production access as applicable. Link the store entry in AdMob and complete account, app review and payment requirements.

## Before scaling

Measure repeat play, video availability, impressions and estimated earnings in AdMob and Play Console. An impression only occurs when the video is shown. Estimate revenue as paid impressions multiplied by observed eCPM divided by 1,000. There is no income guarantee. The app has no custom analytics or hosted leaderboard. Challenge codes reproduce inputs locally and are for friendly races, not prize events.

## Development

Use JDK 17 and Android SDK 36. Run .\check.ps1 for the replay and rules tests. Run .\gradlew.bat --max-workers=2 assembleRelease lintRelease validateBundle followed by python tools/package_release.py for the signed release files. The debug-only Studio activity renders store images and is excluded from release. No Docker service is needed.

Google references

- [Rewarded videos](https://developers.google.com/admob/android/rewarded)
- [Test devices](https://developers.google.com/admob/android/test-ads)
- [Privacy messages](https://developers.google.com/admob/android/privacy)
- [SDK disclosures for Play](https://developers.google.com/admob/android/privacy/play-data-disclosure)
- [Play testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465)
