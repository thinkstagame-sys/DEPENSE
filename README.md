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


## Updated app features (v1.1)

- Launcher icon uses the receipt + green check + coin artwork supplied for MES DÉPENSES.
- Startup splash displays “Created by Rahmonovic”.
- English, French, and Arabic interface options; the selected language is saved locally, and Arabic uses right-to-left layout.
- Loan entries affect the balance immediately: money borrowed is recorded as income (+), and money lent is recorded as an expense (−).
- When a loan is settled, the matching repayment/collection is recorded automatically and a green check icon appears beside the amount.
- Refreshed charcoal/green visual theme, rounded cards, and elevated dashboard panels.

Loan accounting note: adding a borrowed amount increases the balance; adding money lent decreases it. Marking a borrowed loan as paid records an expense; marking a lent loan as repaid records income. This keeps the balance consistent without counting the original loan twice.
