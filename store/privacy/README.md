# FindIt public privacy pages

Public privacy policy: https://findit-campus-privacy-528b8.web.app/

Public deletion-request page: https://findit-campus-privacy-528b8.web.app/delete-account/

Contact: ruthwikkakumani08@gmail.com (approved by the owner for publication).

These are static HTML pages on a dedicated Firebase Hosting site. Deploy only this site from the repository root:

```sh
NODE_USE_SYSTEM_CA=1 npx firebase-tools deploy --only hosting --config store/privacy/firebase.json --project android-528b8
```

The root Firebase configuration continues to manage database, Storage rules and functions separately. Keep the policy and Android URL resources aligned if hosting changes.

The policy reflects the current app: on-device photo analysis, Room caches and local walking trails, Firebase accounts/reports/chat/media/push registrations, foreground meeting locations, and optional phone sharing. There is no automatic cloud retention schedule or implemented automatic account deletion. A hidden report can retain its cloud record and photo.

The operator must monitor the published inbox, verify deletion-request ownership and actually remove the requested Firebase Authentication user, profile/device registrations, owned report records/media, and applicable message/media/location content. Clearing one document does not cascade into Firestore subcollections or Storage. Do not treat this static request page as an implemented backend deletion workflow or as completion of all Play account-deletion requirements.
