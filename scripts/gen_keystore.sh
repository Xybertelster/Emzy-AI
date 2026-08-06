#!/bin/bash
# gen_keystore.sh - generates a keystore for signing the APK
KEYSTORE=my-release-key.jks
ALIAS=emzykey
PASSWORD_FILE=keystore_pass.txt

if [ -f "$KEYSTORE" ]; then
  echo "Keystore $KEYSTORE already exists"
  exit 0
fi

read -p "Enter keystore password (will be saved to $PASSWORD_FILE): " -s KS_PASS
echo
read -p "Enter key password (press enter to use same): " -s KEY_PASS
echo
if [ -z "$KEY_PASS" ]; then KEY_PASS=$KS_PASS; fi

keytool -genkeypair -v -keystore $KEYSTORE -alias $ALIAS -keyalg RSA -keysize 2048 -validity 10000 -storepass $KS_PASS -keypass $KEY_PASS -dname "CN=emzy, OU=dev, O=emzy, L=Unknown, ST=Unknown, C=US"
if [ $? -eq 0 ]; then
  echo "$KS_PASS" > $PASSWORD_FILE
  echo "$KEY_PASS" >> $PASSWORD_FILE
  echo "Keystore generated: $KEYSTORE and passwords saved to $PASSWORD_FILE"
else
  echo "Keystore generation failed"
fi
