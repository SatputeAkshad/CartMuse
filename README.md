# CartMuse

**Save it now. Buy it when it makes sense.**

A wishlist and purchase planner for Android that helps you compare what you want to buy and avoid impulse spending. Everything stays on your phone: the app has no internet permission.

![CartMuse mockup: Wishlist, Item, Add item, Savings plan and dark Wishlist](docs/screens.png)

*A mockup drawn from the app's colours, fonts and layout with sample data. These are not device screenshots.*

## Features
- Save an item with its name, expected price, link, photo, category and notes
- Set a priority (Needed, Soon, Someday) and a target date
- Set a savings target, add to it, and see progress as a thin gold line
- Log price changes and keep a price history
- Mark items as bought or skipped, and see how much you did not spend
- See totals for the whole wishlist and for each priority
- Share a product link from a shopping app to start a new item
- Light and dark themes

## Screens
| Screen | What it does |
|---|---|
| Wishlist | Total of what you are still considering, priority filter, one row per item |
| Add / edit | Item details, with validation |
| Item | Savings progress, open link, log price, add savings, price history, status |
| Plan | Savings by priority, soonest target date first |
| Archive | Bought and skipped items |

## Built with
Kotlin, Jetpack Compose, Material 3 and Room. Minimum Android 8.0 (API 26), target API 36.

## Build and install
You need JDK 17 and the Android SDK (platform 36). Android Studio provides both.

```sh
git clone https://github.com/SatputeAkshad/CartMuse.git
cd CartMuse
./gradlew testDebugUnitTest assembleDebug
```

On Windows use `gradlew.bat`. If you build outside Android Studio, set `ANDROID_HOME` to your SDK folder.

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Copy it to your phone and open it, or connect the phone with USB debugging on and run `./gradlew installDebug`.

## Project layout
```
app/src/main/java/com/daytoday/cartmuse/
  data/   Room database, and price, link and total logic
  ui/     Theme, screens and view model
  Photos.kt, MainActivity.kt
app/src/test/   Unit tests for the logic
```

## Status
Version 1.0. The unit tests and debug build pass; the app has not yet been tested on a device.

## Not included yet
Price history chart, item comparison, automatic price tracking, sync and reminders.

## Fonts
[Playfair Display](licenses/OFL-playfair.txt) and [Manrope](licenses/OFL-manrope.txt), under the SIL Open Font License.
