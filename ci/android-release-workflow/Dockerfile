FROM ubuntu:22.04 AS builder

ENV DEBIAN_FRONTEND=noninteractive
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV PATH=$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools:/usr/local/bin

# Install base tools, OpenJDK and gradle
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-17-jdk wget unzip curl zip unzip git ca-certificates apt-transport-https gnupg2 openssl zip && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

# Install Gradle (apt provides an older Gradle but it's fine as a fallback)
RUN apt-get update && apt-get install -y gradle && apt-get clean && rm -rf /var/lib/apt/lists/*

# Install Android command line tools
RUN mkdir -p ${ANDROID_SDK_ROOT}
RUN wget -q https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip -O /tmp/cmdline-tools.zip \
 && unzip -q /tmp/cmdline-tools.zip -d /tmp/cmdline-tools \
 && mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools/latest \
 && mv /tmp/cmdline-tools/* ${ANDROID_SDK_ROOT}/cmdline-tools/latest/ \
 && rm -rf /tmp/cmdline-tools.zip /tmp/cmdline-tools

# Accept licenses and install minimal SDKs
RUN yes | sdkmanager --sdk_root=${ANDROID_SDK_ROOT} --licenses || true
RUN yes | sdkmanager --sdk_root=${ANDROID_SDK_ROOT} "platform-tools" "platforms;android-33" "build-tools;33.0.2" "cmdline-tools;latest"

WORKDIR /workspace

# Copy the project content into image
COPY . /workspace

# Build, sign, and create zips; outputs copied to /out (inside image)
RUN set -e; \
  mkdir -p /out; \
  # Build step (use gradlew if present)
  if [ -f ./android-client/gradlew ]; then \
    chmod +x ./android-client/gradlew; \
    (cd android-client && ./gradlew assembleRelease --no-daemon --stacktrace); \
  else \
    (cd android-client && gradle assembleRelease --no-daemon --stacktrace); \
  fi; \
  # Find unsigned APK
  OUTDIR=android-client/app/build/outputs/apk/release; \
  if [ -f "$OUTDIR/app-release-unsigned.apk" ]; then \
    cp "$OUTDIR/app-release-unsigned.apk" /out/app-release-unsigned.apk; \
  else \
    FIRSTAPK=$(ls $OUTDIR/*.apk 2>/dev/null | head -n1 || true); \
    if [ -n "$FIRSTAPK" ]; then cp "$FIRSTAPK" /out/app-release-unsigned.apk; fi; \
  fi; \
  # Generate test keystore
  KEYPASS=$(openssl rand -base64 12); STOREPASS=$(openssl rand -base64 12); \
  echo $KEYPASS > /out/keystore_keypass.txt; echo $STOREPASS > /out/keystore_storepass.txt; \
  keytool -genkeypair -v -keystore /out/release-keystore.jks -alias emzykey -keyalg RSA -keysize 2048 -validity 10000 -storepass "$STOREPASS" -keypass "$KEYPASS" -dname "CN=emzy, OU=dev, O=emzy, L=Unknown, ST=Unknown, C=US"; \
  # Align & sign (zipalign/apksigner from build-tools)
  ZIPALIGN=${ANDROID_SDK_ROOT}/build-tools/33.0.2/zipalign; APKSIGNER=${ANDROID_SDK_ROOT}/build-tools/33.0.2/apksigner; \
  if [ -f /out/app-release-unsigned.apk ]; then \
    $ZIPALIGN -v -p 4 /out/app-release-unsigned.apk /out/app-release-aligned.apk || true; \
    $APKSIGNER sign --ks /out/release-keystore.jks --ks-pass pass:$STOREPASS --key-pass pass:$KEYPASS --out /out/app-release-signed.apk /out/app-release-aligned.apk; \
  fi; \
  # Create a full project zip (complete project snapshot)
  (cd /workspace && zip -r /out/complete-project.zip . -x '/out/*' ) ; \
  # Create final bundle zip with signed apk + project
  (cd /out && zip -r /out/advanced-apk.zip app-release-signed.apk release-keystore.jks keystore_storepass.txt keystore_keypass.txt complete-project.zip || true)

# Final stage: minimal server to serve /out for Fly.io
FROM python:3.11-slim

ENV PORT=8080
WORKDIR /srv

# Copy built artifacts from builder
COPY --from=builder /out /srv/out

EXPOSE 8080

# Run a simple HTTP server to serve artifacts. Fly sets $PORT at runtime.
CMD ["sh", "-c", "cd /srv/out && python3 -m http.server ${PORT:-8080} --bind 0.0.0.0"]
