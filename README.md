# Week Recipe

An Android app for planning and tracking what you eat over a week.

Week Recipe lets you build a 7-day menu (breakfast / lunch / dinner), keep a personal
food library with pictures and ingredients, save whole weeks as favourites, visualise how
balanced your diet is, and move recipes between devices with QR codes.
Everything works offline; a cloud mirror is optional and off by default.

## Features

### Account
- Create an account on the device with an e-mail and password, and stay signed in between
  launches; sign out from Settings.
- **Sign in with Google**: pick a Google account and your e-mail is verified by Google Play
  services — no extra password to remember. The local account is created on first use.
- Each account keeps its own menu, food library, favourites, picture and settings.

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
  copied into the app, so it survives changes in the gallery).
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
- Pie chart of the food-type distribution of a week.
- Aggregated ingredient list — everything you need to buy for that week.

### QR code sharing
- Show a QR code for any food (Food information → QR button). The code carries the full
  food record: name, type, ingredients and picture.
- Scan a QR code with the camera or from a photo (Add / Edit food → Scan) to import the
  food into the current list. Camera permission is requested only when needed.
- Photos are cleaned up before decoding (grayscale → compression → median filter →
  brightness correction → binarisation), so codes in ordinary photos also work.

### Online / offline storage
- **Works fully offline.** Your menu, food library, favourites and pictures are stored on
  the device, per account.
- **Optional cloud copy** for the account data, **off by default**. The app checks whether
  the cloud database is reachable when you sign in, and again whenever you switch
  *Use Online Database* on in Settings. If it cannot be reached, the app stays local,
  unchecks the switch and tells you so.

### Localisation
- English and Simplified Chinese.

## Screens

| Entry point | Screens |
|---|---|
| Bottom navigation | Today Recipe · Week Recipe · My Information |
| Side drawer | the three tabs · Settings |
| Drawer header | Favourite Food · Favourite Recipe |
| Toolbar | Set by favourite · Save to favourite · Reset date/week · Settings |
| Stand-alone screens | Login · Statistics · Show Daily Recipe · Add food to daily recipe · Food Information · Edit Food Information · Favourite Food · Favourite Recipe · Set week by favourite |

## Requirements

- Android 4.1 (API 16) or newer.
- No online account is needed: the app starts with a local account.
- Optional: a camera for QR scanning, and gallery access for food pictures.

## Download

Grab the latest `WeekRecipe-x.y.apk` from the **Releases** page of this repository.
Android asks you to allow installing from unknown sources the first time.

## Demo

[YouTube demo](https://youtu.be/vShk17gmmxI) — recorded for the original 2021 submission.

## 中文简介

Week Recipe 是一个 Android 端的「一周食谱」记录与规划应用：按早/午/晚餐安排每天的饮食，
维护带图片和配料表的食物库，整周食谱可收藏并套用到任意一周，可查看食物类型占比饼图和
一周所需配料，还能通过二维码在设备之间分享食物。应用完全可离线使用，数据保存在本机并按
账号区分；云端备份为可选项，默认关闭。支持英文和简体中文。

到本仓库的 **Releases** 页面下载最新的 `WeekRecipe-x.y.apk` 安装即可。

## Course

Developed as a 4th-semester Android Development project at VIA University College.
