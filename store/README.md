# FindIt Play Store preparation

Prepared Play Console assets:

| Upload field | File | Dimensions |
| --- | --- | --- |
| App icon | `findit-icon-512.png` | 512 × 512 |
| Feature graphic | `findit-feature-1024x500.png` | 1024 × 500 |
| Phone screenshot 1 | `screenshots/phone/01-welcome.png` | 1080 × 1920 |
| Phone screenshot 2 | `screenshots/phone/02-lost-and-found.png` | 1080 × 1920 |
| Phone screenshot 3 | `screenshots/phone/03-report-an-item.png` | 1080 × 1920 |
| Phone screenshot 4 | `screenshots/phone/04-photo-scanner.png` | 1080 × 1920 |
| Phone screenshot 5 | `screenshots/phone/05-private-messages.png` | 1080 × 1920 |
| Phone screenshot 6 | `screenshots/phone/06-return-checks.png` | 1080 × 1751 |

The feature graphic uses the app's existing welcome illustration and copy. Phone screenshots show the actual Compose screens, captured on the Pixel_10a emulator with in-memory demo items, messages and a Test Student account through `ScreenQualityTest`. No student data or live Firebase writes were used. All files have been checked for PNG integrity, dimensions and Play upload size limits. The five relevant instrumentation tests passed at the capture resolution.

The app also has an adaptive launcher icon and Android launch screen. This folder is preparation, not a published listing. Tablet screenshots and a promotional video are not included.

The new logo combines an emerald location pin, an ivory campus doorway and a periwinkle window. Its editable source is `brand/findit-mark.svg`. Run `python3 store/brand/generate.py` (requires ImageMagick) to regenerate the shared Android vector, adaptive foreground, themed monochrome icon and 512 × 512 Play Store icon. The feature graphic and screenshots retain the existing campus illustrations.

Suggested app name: **FindIt Campus**

Suggested short description: **Find lost campus belongings, connect privately, and return them with care.**

Before uploading:

- Verify the deployed Firebase rules, Storage and server functions with Google sign-in and reports/photos/chat across two physical phones. The workspace's isolated live service check passed; physical two-device and background-push checks remain.
- Add student-content reporting, user blocking and a moderation process.
- Implement account deletion; current rules intentionally prevent profile deletion. The app links to the public manual deletion-request page in `privacy/README.md`, but automatic deletion is not implemented.
- Review the published privacy policy and complete Play Console data-safety answers reflecting Firebase and camera/location use. The app links to the policy from Profile → Privacy.
- Retain the prepared release/upload keystore and passwords outside Git. Register the Play App Signing SHA-1 with Firebase and the restricted Maps key; the upload certificate is separate from the Play signing certificate.
- Build a signed release Android App Bundle in Android Studio, complete content rating and permission declarations, upload the prepared assets, then use an internal testing track before release.

Background notifications require an eligible Firebase billing plan and deployed functions. Google Maps may require billing. No billing plan or Play Store publication has been changed automatically.
