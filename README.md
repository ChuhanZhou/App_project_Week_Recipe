# Week Recipe

An Android app for planning and tracking what you eat over a week.

Week Recipe lets you build a 7-day menu (breakfast / lunch / dinner), keep a personal
food library with pictures and ingredients, save whole weeks as favourites, visualise how
balanced your diet is, and move recipes between devices with QR codes.
Everything is stored on the device; a Firebase Realtime Database mirror is optional.

## Features

### Account
- Local e-mail / password registration and login (accounts are stored in Room).
- **Sign in with Google**: pick a Google account and the e-mail is verified by Google Play
  services; the account is created locally on first use, no password required.
- Automatic login on the next launch; logout from Settings.
- Each account has its own recipe list, food list, favourites, picture and settings.

### Plan a week
- **Today** tab: breakfast, lunch and dinner for the selected date, with a calendar popup
  to jump to any other day.
- **Week** tab: the full Monday–Sunday menu, with a calendar popup to switch weeks.
- Add foods to a meal from the food picker, and search inside the picker.
- Remove a dish from a meal: tap the ⋮ on the dish card, then the delete icon. Only that
  meal entry is removed — the food itself stays in the library, ready to be added again.
- *Reset* returns to today / the current week.

### Food library
- A food stores its name, type (Meat, Vegetable, Cereals, Beans, Eggs, Dairy Products,
  Aquatic Products, Fruit, Other), an ingredient list and a picture.
- Create new foods and edit existing ones; pick a picture from the gallery (the image is
  copied into the app's internal storage, so it survives gallery changes).
- Meal lists and favourites only hold references to a food, so removing a dish somewhere
  never removes the food record from the library.

### Favourites
- Mark a dish as a favourite from a meal card (⋮ → heart), then review them all under
  **Favourite Food** (drawer header).
- Save a whole week as a favourite recipe (toolbar → **Save to favourite**).
- Apply a saved week to any week (toolbar → **Set by favourite**).
- Browse saved weeks and open a single day in read-only mode.
- Delete with ⋮ → delete in either list: a food leaves the favourites, a saved week leaves
  *Favourite Recipe*.

### Statistics
- Pie chart of the food-type distribution of a week, drawn by a custom `SectorGraphView`.
- Aggregated ingredient list — everything needed to buy for that week.

### QR code sharing
- Show a QR code for any food (Food information → QR button). The code carries the full
  food record (name, type, ingredients, picture).
- Scan a QR code with the camera or from a photo (Add / Edit food → Scan) to import the
  food into the current list. Camera permission is requested on demand.
- Photo-based scanning runs a preprocessing pipeline (grayscale → compression → median
  filter → brightness correction → binarisation) so QR codes in ordinary photos also decode.
- Two diagnostic screens are available in the drawer (marked *test*): **Picture
  Processing** shows every step of that pipeline, **QR Code Scan** is a standalone scanner.

### Online / offline storage
- **Local first**: Room keeps the account and the per-user data; recipe, food and
  favourite lists are serialised with Gson into the `UserData` row; pictures are PNG files
  in internal storage.
- **Optional cloud**: Firebase Realtime Database mirror, **off by default**. When the user
  logs in, the app probes `.info/connected` for up to 5 seconds. If reachable, online mode
  is enabled automatically; otherwise the app stays fully local.
- The *Use Online Database* switch in Settings can also be enabled manually. It probes the
  database again, and if the database is unreachable it unchecks itself and shows a toast
  explaining that the app switched back to local mode.

### Localisation
- English and Simplified Chinese (`values-zh-rCN`).

## Screens

| Entry point | Screens |
|---|---|
| Bottom navigation | Today Recipe · Week Recipe · My Information |
| Side drawer | the three tabs · Picture Processing (test) · QR Code Scan (test) · Settings |
| Drawer header | Favourite Food · Favourite Recipe |
| Toolbar | Set by favourite · Save to favourite · Reset date/week · Settings |
| Stand-alone activities | Login · Statistics · Show Daily Recipe · Add food to daily recipe · Food Information · Edit Food Information · Favourite Food · Favourite Recipe · Set week by favourite |

## Tech stack

| | |
|---|---|
| Language | Java 8 |
| Min / target SDK | 16 / 30 (compileSdk 30, build tools 30.0.3) |
| UI | AndroidX AppCompat 1.2.0, Material Components 1.3.0, Navigation 2.3.4, ViewModel + LiveData |
| Local data | Room 2.2.6 (Account, UserData) + Gson type converters |
| Cloud (optional) | Firebase Realtime Database, Firebase Analytics |
| Authentication | Local accounts + Google Play services Auth 19.2.0 (`play-services-auth`) |
| QR codes | ZXing core 3.4.1 (encode + decode) |
| Build | Gradle 7.3.3, Android Gradle Plugin 7.2.2 |

## Project structure

```
Week_Recipe/
├── app/src/main/java/com/example/week_recipe/
│   ├── view/          Activities, Fragments and RecyclerView adapters
│   ├── viewModel/     ViewModels exposed to the Fragments
│   ├── model/         SystemModel / LoginModel and their singleton managers
│   ├── dao/           Repository, Room database + DAOs, RealtimeDBController
│   ├── utility/       picture, QR code and string helpers
│   └── ...
├── app/src/main/res/  layouts, drawables, navigation graph, menus, strings (en / zh-rCN)
├── build.gradle
└── gradle/            Gradle wrapper
```

Architecture:

```
Activity / Fragment  →  ViewModel  →  SystemModelManager (singleton, PropertyChange events)
                                            ↓
                                        Repository
                                        ├── Room (local, always)
                                        └── RealtimeDBController (optional mirror)
```

## Build and run

1. Open the `Week_Recipe/` folder in Android Studio (Arctic Fox / Giraffe or newer).
2. Let Gradle sync — `local.properties` is generated automatically and is **not** committed.
3. Run on an emulator or device running Android 4.1 (API 16) or newer.

Command line:

```bash
cd Week_Recipe
./gradlew assembleDebug
```

### Firebase note

The bundled `app/google-services.json` belongs to an old Firebase project that has been
shut down. The app is designed to work **fully offline** in that case, so every local
feature (planning, favourites, statistics, QR codes, local login) works out of the box.

To enable the online database, replace `google-services.json` with one from your own
Firebase project, enable **Realtime Database** there, and add the SHA-1 of your signing
certificate to the Android OAuth client if you also want **Sign in with Google** to work.
Without a matching OAuth client, Google Sign-In fails with error code 10.

## Demo

[YouTube demo](https://youtu.be/vShk17gmmxI) — recorded for the original 2021 submission.

## 中文简介

Week Recipe 是一个 Android 端的「一周食谱」记录与规划应用：按早/午/晚餐安排每天的饮食，
维护带图片和配料表的食物库，整周食谱可收藏并套用到任意一周，可查看食物类型占比饼图和
一周所需配料，还能通过二维码在设备之间分享食物。数据默认保存在本地（Room），登录时会
自动探测 Firebase 在线数据库，不可用时完全离线运行。支持英文和简体中文。

## Course

Developed as a 4th-semester Android Development project at VIA University College.
