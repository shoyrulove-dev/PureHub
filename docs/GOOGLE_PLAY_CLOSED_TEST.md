# Google Play closed-test plan

PureHub needs a closed test before a production Google Play launch. The product UI only invites people to a Google Group; it does not claim that a Play build is already available.

## Operating flow

1. Create or confirm the Google Group `purehub-testers` and allow intended testers to join.
2. In Play Console, create a **Closed testing** track and attach that Google Group as the tester list.
3. Upload the signed Android App Bundle (`.aab`), complete Data safety, App content, store listing, privacy-policy, and tester instructions.
4. Copy the exact Play Console opt-in URL. Replace `PLAY_TESTER_GROUP_URL` in Android and `PLAY_TESTER_GROUP_URL` in the PWA only if the Group is not the desired first step; otherwise keep the group URL and post the opt-in URL to members when the track is live.
5. For a personal developer account created after November 13, 2023, keep at least 12 real testers opted in continuously for 14 days before applying for production access. PureHub's internal target remains 50 testers for broader device and language coverage. Do not use fabricated accounts, incentivized installs, or bulk automation.
6. Review Android Vitals, crashes, ANRs, feedback, and consent/privacy disclosures before requesting production access.

## Product behavior

- The invite is shown once on the normal app/PWA home experience.
- **Join** and **Later** both suppress repeat prompts locally.
- A permanent entry in Settings remains available for people who want to join later.
- External group links open outside the PWA/WebView flow, so Google account and Play authentication stay in the user’s normal browser.

## Release gate

### Beta 64 flagship acceptance

- [ ] Lunar Calendar: create a recurring lunar reminder with a known Gregorian equivalent, including a leap-month case. Confirm the scheduled date and actual notification on Android.
- [ ] Wi-Fi Analyzer: export a report with sample scan data. Open it in an external viewer and check that the measurements, labels, and timestamp are readable.
- [ ] Bubble Level: calibrate on a reference surface, then compare horizontal and vertical readings with a physical level. Record the readings, orientation, and phone model.
- [ ] OCR: scan a sample containing a known phrase, export a searchable PDF, then find the phrase in an external PDF viewer.
- [ ] QR Studio: generate a code with a known payload, then scan it with the camera and from a saved image. Confirm both decode to the original payload.

Redmi Android 13 verification: 17 instrumentation tests passed. The Wi-Fi sample PDF opened through its share URI in Android PDF Renderer. An OCR sample exported through Doc to PDF and independent text extraction from the resulting PDF returned `PUREHUB 67890`. Device-camera and physical reference checks remain open.

Follow-up on Redmi Android 13: the lunar reminder worker posted a real Android notification for the current lunar date and skipped a future event and an event with the wrong leap-month rule. The test invokes the worker directly. Background timing under WorkManager and delivery during an actual leap month are separate checks. QR Studio's Android file picker decoded the saved PNG as `PUREHUB-BETA64-QR`.

### Beta 65 daily workflows

- Verify OCR to Doc to PDF, Color Grabber to saved palettes, and Bill Splitter to Expense Tracker with sample data.
- Check quick actions, local history, and background behavior for Habits, Pomodoro, and Breath. Record short acceptance tasks for measurement and system tools.

### Public release candidate

- Verify both vaults, large files, screen recording, backup and restore, and in-place upgrades on low-spec and recent Android devices.
- Check the supported web flows in two target browsers. Confirm the platform scope and production hosting before updating the README deployment description.

### Beta 64 native debug symbols

- Beta 63 displayed a Play Console warning about missing native debug symbols. Beta 64 sets the Android release build to `SYMBOL_TABLE` so Gradle can include available native symbols in the matching AAB.
- [ ] Verify the beta 64 AAB contains native debug metadata under `BUNDLE-METADATA/com.android.tools.build.debugsymbols/`.
- The local beta 64 AAB contained no native debug metadata. All 20 native library files across the four packaged ABIs had neither a native symbol table nor debug information before bundle packaging. Matching symbols need to come from the library providers or from reproducible builds of those libraries.
- [ ] After uploading the beta 64 AAB, confirm that Play Console recognizes its native debug symbols. Check whether any third-party native libraries were already stripped if the warning persists.

The unsigned source-built release AAB contains 32 native symbol files across four ABIs. Every ELF Build ID matches the corresponding binary inside the same AAB. This includes Tesseract, Leptonica, libjpeg, libpngx, Graphics Path, DataStore, and both CameraX JNI libraries. The debug variant with the same native inputs passed all 19 instrumentation tests on Android 13.

The Android Release workflow builds the pinned AndroidX native sources and Tesseract AAR before restoring the upload keystore. It checks the signed AAB and requires a matching ELF Build ID for every native library before staging release assets for publication.

Use the `purehub-native-symbol-report` Android Release artifact to match provider symbols by library, ABI, and ELF Build ID. Google Maven provided no matching symbol package in the checked releases of CameraX Core 1.5.0, DataStore Core Android 1.1.7, Graphics Path 1.0.1, and ML Kit OCR Bundled Common 17.0.0.

Do not point users to a Play opt-in page until the track contains the signed production-candidate bundle and the group/tester policy is configured in Play Console.

## Beta.60 readiness snapshot

- Application ID: `com.purehub.app`
- Version code: `60`
- Target SDK: Android 16 / API 36
- Minimum SDK: API 26
- Signed AAB: `PureHub-1.0.0-beta.60.aab`
- Store listing copy: English, Vietnamese, Simplified Chinese, and Spanish
- Current screenshots: Home, complete tool catalog, and Bubble Level
- Privacy policy: `https://hub.blissbiovn.com/en/privacy`, linked from Android Settings
- Ads declaration: no ads in the Android app
- Account requirement: none
- F-Droid distribution: discontinued

Before rollout, complete the Play Console Data safety, App content, content rating, target audience, ads, and foreground-service declarations. Keep the privacy answers aligned with the exact Standard bundle and its connected Wi-Fi diagnostics; do not reuse the retired offline F-Droid description.

## Beta 60 release gate

- Install the signed APK as an update over beta.55 or beta.56 and confirm local preferences, favorites, reminders, Wi-Fi history, and Room data remain available.
- Smoke-test Home, Tools, Community, Settings, Wi-Fi Analyzer, Lunar Calendar, Bubble Level, Smart Flashlight, OCR, and QR in English, Vietnamese, Simplified Chinese, and Spanish.
- Repeat the core flow with camera, microphone, nearby Wi-Fi, location, notification, and screen-recording permissions denied; every denial must keep navigation usable and explain the recovery action.
- Test system font scales at 100%, 125%, and 150%, TalkBack focus order, descriptive controls, 48dp touch targets, and light/dark contrast.
- Use only beta.60 screenshots in the Play listing. Capture Home, Tools, Wi-Fi Analyzer, Lunar Calendar, Smart Flashlight, and the permission explanation on a physical phone.
- Confirm Settings shows `1.0.0-beta.60 (60)` and that Report a problem opens a prefilled GitHub issue containing only version, model, Android API, and selected language.
- Review Android vitals, tester reports, permission failures, and the three most common failed workflows after days 1, 3, 7, and 14. Do not promote to production while a reproducible crash, ANR, data-loss migration, or blocked primary flow remains open.

## Nine-point acceptance gate

PureHub is considered ready for closed beta only when every row below has evidence and no release-blocking defect remains open.

| Area | Required evidence |
| --- | --- |
| Stability | Five flagship flows, back/home navigation, permission denial and a 60-minute device soak complete without crash or ANR. |
| Data upgrades | A signed update over beta.55 or beta.56 preserves favorites, reminders, histories and Room records. Never clear tester data for this check. |
| Accessibility | TalkBack order and labels, 48dp controls, 200% font, 360dp width and portrait/landscape checks pass. |
| Localization | Home, Settings and five flagships have no leaked English in Vietnamese, Simplified Chinese or Spanish, including dialogs and exports. |
| Security/privacy | Only the launcher activity is exported; backup exclusions, FileProvider scope, external links and diagnostic redaction are verified. |
| PWA | Install, old-cache cleanup, offline reload, protected backend routes, four locales and Android fallback links pass. |
| Performance | Cold start, memory pressure, APK/AAB size and a 60-minute soak are recorded on the release candidate. |
| Play listing | Four localized listings, current screenshots, Data safety, App content, content rating and foreground-service declarations are reviewed against the uploaded AAB. |
| Feedback | A tester can copy a redacted diagnostic report and open a categorized issue without automatic upload. |

Automated checks support this gate but do not replace the signed upgrade, TalkBack, Play Console pre-launch report, Android Vitals or 7–14 days of real tester observation.
