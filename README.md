<div align="center">

# Nexa POS

**A point-of-sale app for small shops, built with Java, XML and a PHP API**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84)
![Language](https://img.shields.io/badge/Language-Java-orange)
![Backend](https://img.shields.io/badge/Backend-PHP-777BB4)

</div>

---

## Overview

Nexa POS manages products, customers, sales and purchases from an Android phone. Data is stored on a PHP server, and a local copy of the products remains available when the server cannot be reached.

## Features

| Area | Details |
|---|---|
| Login | Input validation, "Remember me", contact owner by e-mail |
| Inventory | Add, view and delete products, low-stock highlighting |
| Customers | Customer directory with one-tap dialling |
| Transactions | Sales with discount and receipt, purchases that update stock |
| Reports | Sales, purchase and stock reports with sorting |
| Settings | Shop name, currency, stock limit, discount, receipt options |
| Offline mode | Saved product list using SQLite |
| Help | In-app help page with an offline version |
| Location | Main shop and branches on Google Maps |

## Tech Stack

- **App:** Java, XML layouts, Fragments, SharedPreferences, SQLite, WebView
- **Maps:** Google Maps SDK for Android
- **Server:** PHP with JSON file storage, running on XAMPP

## Project Structure

```
├── app/        Android application
├── gradle/     Gradle wrapper settings
└── nexapos/    PHP API, data file and help page
```

## Getting Started

1. Copy the `nexapos` folder to `C:\xampp\htdocs` and start Apache.
2. Open the project in Android Studio.
3. Set `api_base_url` in `app/src/main/res/values/strings.xml` to your PC's IP address.
4. Add your Maps key to `local.properties`:
   ```
   MAPS_API_KEY=your_key_here
   ```
5. Connect a phone to the same Wi-Fi network and click **Run**.

**Demo login:** `admin` / `nexa123`

> This is a student project. The demo login is not intended for real-world use.

## Author

**Nabeel Mirza** (24108186)
BSAI 5B, SZABIST Islamabad
Mobile Application Development, Assignment 4
Instructor: Engr. Ammar Mazhar
