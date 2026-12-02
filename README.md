# MES DÉPENSES — Android

Native Android starter app built with Kotlin, Jetpack Compose and Room. It is offline-first and stores data in a local Room/SQLite database on the device.

## Features in this starter
- English, French and Arabic UI language selector
- TND balance, income and expense tracking
- Expense categories and monthly summary
- Borrowed/lent debt records, due dates and in-app overdue reminders
- Wishlist savings goals and progress
- Shopping list; marking an item purchased records it as an expense
- Recurring transaction labels/templates

## Build the APK with GitHub Actions

1. Create a new GitHub repository (for example `mes-depenses-android`).
2. Upload the contents of this folder to the repository root (not the enclosing folder).
3. Commit to `main`.
4. Open the repository's **Actions** tab.
5. Select **Build MES DEPENSES APK** and run it, or let the push trigger it.
6. Open the completed workflow run, scroll to **Artifacts**, and download `mes-depenses-debug-apk`.
7. Unzip the artifact and install `app-debug.apk` on your Android device. You may need to allow installation from that source.

## Build locally
Install Android Studio and JDK 17, open this folder, allow Gradle sync, then run:

```bash
gradle :app:assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Important notes
- This is a debug APK for personal testing, not a Play Store release. A release APK/AAB should be signed with a private keystore before distribution.
- Data stays in the app's local database. Uninstalling the app or clearing its storage removes that data; implement/export a backup before relying on it as your only financial record.
- Debt reminders currently appear in the app when due/overdue. Scheduled Android notifications are not implemented yet.
- Recurring transactions are stored as repeat settings/templates; automatic posting of future occurrences is not implemented yet.
- The UI language selector applies to the main navigation and key labels; some form choices and helper labels remain in English in this starter.
- The app does not connect to a bank or online account.
