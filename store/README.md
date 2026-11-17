# FindIt Play Store preparation

Prepared artwork: `findit-icon-512.png` (512 × 512). The app also has an adaptive launcher icon and Android launch screen. This folder is preparation, not a published listing.

Suggested app name: **FindIt Campus**

Suggested short description: **Find lost campus belongings, connect privately, and return them with care.**

Before uploading:

- Verify the deployed Firebase rules, Storage and server functions with Google sign-in and reports/photos/chat across two physical phones. The workspace's isolated live service check passed; physical two-device and background-push checks remain.
- Add student-content reporting, user blocking and a moderation process.
- Implement account deletion; current rules intentionally prevent profile deletion. The app links to the public manual deletion-request page in `privacy/README.md`, but automatic deletion is not implemented.
- Review the published privacy policy and complete Play Console data-safety answers reflecting Firebase and camera/location use. The app links to the policy from Profile → Privacy.
- Retain the prepared release/upload keystore and passwords outside Git. Register the Play App Signing SHA-1 with Firebase and the restricted Maps key; the upload certificate is separate from the Play signing certificate.
- Build a signed release Android App Bundle in Android Studio, complete content rating and permission declarations, add authentic device screenshots and a feature graphic, then use an internal testing track before release.

Background notifications require an eligible Firebase billing plan and deployed functions. Google Maps may require billing. No billing plan or Play Store publication has been changed automatically.
