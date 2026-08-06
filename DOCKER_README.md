# Docker build instructions for Emzy-AI

This folder contains a Dockerfile and a small wrapper script (build_and_package.sh) that will build the Android project, sign the APK with a test keystore, and produce advanced-apk.zip containing the signed APK and a full project zip.

Usage:
1) From the repository root (branch ci/android-release-workflow) run:
   chmod +x build_and_package.sh
   ./build_and_package.sh

2) The script will create ./out/advanced-apk.zip containing:
   - app-release-signed.apk
   - release-keystore.jks
   - keystore_storepass.txt
   - keystore_keypass.txt
   - complete-project.zip (full project snapshot)

Notes:
- Docker must be installed and have enough disk space (~6-10 GB).
- The first run downloads the Android command line tools and SDKs (large download).
- The keystore generated is for testing only.
