# PureHub 1.0.0-beta.64

Beta 64 prepares native debug symbols for Google Play crash and ANR diagnostics.

- The Android release builds OCR and AndroidX native libraries from pinned sources and includes symbol tables for all four ABIs.
- GitHub Actions verifies that every native symbol file matches the library inside the signed app bundle.
- Verify symbol recognition in Play Console after uploading the beta 64 AAB to closed testing.
