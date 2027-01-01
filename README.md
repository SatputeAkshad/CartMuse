<h1 align="center">CartMuse</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.1">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0 and newer">
  <img src="https://img.shields.io/badge/VERSION-1.0-B69B70?style=for-the-badge&labelColor=24211E" alt="Version 1.0">
  <img src="https://img.shields.io/badge/DATA-Offline-8F7345?style=for-the-badge&labelColor=24211E" alt="Works offline">
</p>

<p align="center"><img src="docs/images/banner.png" alt="CartMuse: save it now, buy it when it makes sense" width="100%"></p>

**CartMuse** by [SatputeAkshad](https://github.com/SatputeAkshad). A wishlist with a little patience.

## What is it?

A private wishlist and purchase planner for Android, with a quiet, warm look. Save the things you want with their price and link, say how much you need each one, set a date and put money aside for it. Waiting and seeing the total makes it easier to skip the impulse buys, and the **Archive** shows how much you did not spend.

Everything is stored on your phone and works offline. There are no accounts, no ads and no tracking, and the app has no internet permission.

> [!NOTE]
> This is a personal project at version 1.0. The unit tests and the debug build pass, but it has **not yet been tested on a phone**, so expect rough edges.

## Screenshots

The images are renders of the app's design (same colours, fonts, layout and example data), not captures from a phone. The HTML they come from is in [`docs/mockups`](docs/mockups).

| Wishlist | Add item | Item |
|:---:|:---:|:---:|
| <img src="docs/images/home.png" width="250" alt="Wishlist with the total, priority filter and item rows"> | <img src="docs/images/add.png" width="250" alt="Add item form with name, price, link, category, priority, date and savings"> | <img src="docs/images/item.png" width="250" alt="Item with price, savings progress, actions, status and price history"> |

| Savings plan | Archive | Dark mode |
|:---:|:---:|:---:|
| <img src="docs/images/plan.png" width="250" alt="Savings plan grouped by priority"> | <img src="docs/images/archive.png" width="250" alt="Archive of bought and skipped items"> | <img src="docs/images/dark.png" width="250" alt="Wishlist in the dark theme"> |

## Features

- Saving an item
  - A name and an expected price are enough. Link, category, notes and photo are optional
  - **Share** a product link from a shopping app to CartMuse and the form is filled in for you
  - A link typed without `https://` gets it added. Only web links are accepted
  - The photo is picked with the system photo picker and a smaller copy is kept inside the app
- Wishlist
  - The total of everything you are still considering
  - Filter by **All**, **Needed**, **Soon** or **Someday**
  - One row per item, with a thin gold line showing what you have saved
- Waiting before you buy
  - Set a target date and the item shows how many days to wait
  - Mark it **Considering**, **Bought** or **Skipped**, and change your mind at any time
- Savings
  - The target is the price, unless you set your own
  - **Add savings** whenever you put money aside
  - The **Plan** tab groups items by priority, soonest date first, with totals for each group
- Price tracking
  - **Log price** when it changes. Every price is kept in the item's history
- Archive
  - Bought and skipped items, newest first
  - The amount you did not spend on skipped items
- Indian rupee formatting
  - Lakh and crore grouping, for example ₹1,25,000.50
  - Money is stored as whole paise, so there are no rounding errors
- Comfort
  - Light and dark themes
  - Rows rearrange at large font sizes, and the savings line is described to screen readers
- Your data stays yours
  - Kept in a local database on your phone. Android's own backup may include it, if you have that turned on

## Install on your phone

Build the APK (below), then:

1. Copy the APK to your phone (USB, Google Drive, or send it to yourself).
2. Open it from Files. When Android asks, allow installs from that app.
3. If Play Protect warns about it, tap **More details**, then **Install anyway**. The warning appears because this is a debug build that isn't from the Play Store.

To update, install the new APK over the old one. Your data is kept, as long as the app was built on the same computer (the same debug signing key). Don't uninstall first.

## Build it

You need **JDK 17** and the **Android SDK** with platform 36. Android Studio is not required.

1. Create `local.properties` in the project root that points at your SDK:
   ```
   sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
   ```
2. Run the tests and build a debug APK:
   ```
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
   On macOS or Linux use `./gradlew testDebugUnitTest assembleDebug`.
3. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Design

Quiet luxury: warm off-white, ink and champagne gold, with Playfair Display for headings and amounts and Manrope for everything else.

- The wishlist reads like a ledger, with thin dividers instead of a stack of cards.
- Gold is used for lines and the main button, never for text on the light background.
- Plain, sentence-case words. Anything that deletes or discards asks first.

## Tech stack

| Part | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose and Material 3 |
| Storage | Room (SQLite) |
| Build | Gradle 8.11.1, Android Gradle Plugin 8.9.1, Kotlin 2.1.0, KSP |
| Min / target SDK | 26 (Android 8.0) / 36 |

## Project structure

```
app/src/main/java/com/daytoday/cartmuse/
├── MainActivity.kt      Entry point; receives links shared from other apps
├── Photos.kt            Copies, rotates and shrinks the item photo
├── data/
│   ├── Data.kt          Room entities (WishItem, PriceEntry), DAO and database
│   └── Logic.kt         Rupee parsing and formatting, links, shared text, totals
└── ui/
    ├── Theme.kt         Colours, fonts and shapes
    ├── Components.kt    Item row, savings line, chips and dialogs
    ├── CartMuseApp.kt   Wishlist, Plan and Archive
    ├── DetailScreen.kt  One item
    ├── EditScreen.kt    Add and edit
    └── CartViewModel.kt Screen state, form validation and saving
app/src/main/res/        Fonts, launcher icon and window themes
app/src/test/            Unit tests for the logic and form validation
docs/                    README images and the HTML they are rendered from
licenses/                Font licences
```

**How money is stored:** amounts are whole numbers of paise (₹1 = 100 paise). The largest price is ₹10 crore.

## Roadmap

- Price history chart
- Compare two items
- Fill in product details from a link
- Reminders near the target date
- Backup and export
- Real device screenshots in this README
- Release signing and a smaller release build

## Licence and credits

- Fonts: [Playfair Display](licenses/OFL-playfair.txt) and [Manrope](licenses/OFL-manrope.txt), both under the SIL Open Font License.
- No licence has been chosen for the code yet. Until one is added, all rights are reserved by the author.
