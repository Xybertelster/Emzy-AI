## AdMob & Admin password notes

I added basic AdMob integration and admin-password protection for dangerous actions.

AdMob
- The Android app now depends on the Google Mobile Ads SDK (com.google.android.gms:play-services-ads).
- A placeholder App ID meta-data value is in android-client/app/src/main/AndroidManifest.xml. Replace it with your AdMob App ID or set your App ID in app settings (the code checks shared preferences for "ad_app_id" and "ad_unit_id" and will initialize MobileAds when both are present).
- To show ads, open the app settings and add:
  - ad_app_id = ca-app-pub-XXXXXXXXXXXXX~YYYYYYYYYY
  - ad_unit_id = ca-app-pub-XXXXXXXXXXXXX/ZZZZZZZZZ
- The app will create a banner AdView programmatically when both values are present.

Admin password (dangerous actions)
- The app protects certain actions (Start Local Host, Deploy, Broadcast) with an admin password dialog.
- The default admin password is set to "Emmanuel182" as you requested and stored in SharedPreferences under the key "admin_password". You can change it by editing the app's SharedPreferences or we can add a settings UI to change it (I recommend adding a secure settings screen or using EncryptedSharedPreferences for production).
- Warning: storing passwords in plaintext SharedPreferences is not fully secure. For production, migrate to AndroidX Security EncryptedSharedPreferences.

If you want, I can add a Settings UI to change the admin password and AdMob IDs directly from the app; tell me and I will add that before final APK build.
