# W Tech Digital Agency — Creative Studio

Android project with a local HTML/CSS/JavaScript customer interface and a Java activity for Android navigation and sharing. The catalogue works offline. No login or backend setup is needed.

## Make the APK on GitHub

Place the contents of this folder at the root of your repository, including .github/workflows/android.yml. A push starts Build W Tech APK. When it succeeds, download the W-Tech-Studio-Debug artifact from that run and extract app-debug.apk for testing. For public distribution, generate a release build signed with your own persistent keystore.

## Build locally

Use JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0. From the directory containing settings.gradle, run:

    gradle :app:assembleDebug

Output: app/build/outputs/apk/debug/app-debug.apk

## Agency contact and catalogue

Edit app/src/main/assets/catalog.js. Set agencyWhatsApp to the agency number in international digits (country code and phone number, without spaces or plus). When blank, customers choose the recipient in Android's share menu. Confirm prices and contact before publishing. Website + App and admin-panel pricing are by quotation.

The ten industry examples demonstrate customer choices. Enquiries contain the selected demo, service, optional features and business requirements. Drafts stay on the current device. The admin panel is a service clients can request. The public app's catalogue is managed in catalog.js.

To preview in a browser, serve app/src/main/assets with a static HTTP server and open index.html. The browser uses Web Share when available and otherwise lets the customer copy the enquiry.
