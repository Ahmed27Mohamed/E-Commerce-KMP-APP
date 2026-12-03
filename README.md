# Asouq Al-Hana — E-Commerce Platform & KMP Admin Suite

<p align="center">
  <strong>A connected e-commerce solution for customers and store operators.</strong><br />
  Built with Kotlin Multiplatform, Compose Multiplatform, Firebase, and Ktor.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.a2004256_ahmedmohamed.ecommercealhag">
    <img src="https://img.shields.io/badge/Google%20Play-Download%20Customer%20App-414141?style=for-the-badge&logo=google-play&logoColor=white" alt="Download on Google Play" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Multiplatform" />
  <img src="https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Compose Multiplatform" />
  <img src="https://img.shields.io/badge/Firebase-Realtime%20Database%20%7C%20Auth-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase" />
  <img src="https://img.shields.io/badge/Admin-Windows%20Desktop%20%7C%20Android-0078D6?style=for-the-badge&logo=windows&logoColor=white" alt="Admin platforms" />
</p>

**Asouq Al-Hana (أسواق الهنا)** is an e-commerce platform that connects a customer shopping app with a dedicated store-management suite. Customers can discover products, manage their carts and favorites, and place orders, while store administrators manage the catalog, inventory, orders, customers, promotional content, delivery settings, and delivery applications.

> **Repository scope:** This repository contains the Kotlin Multiplatform admin control-panel project. The customer-facing app is a connected application distributed separately through Google Play.

The solution includes three applications/targets:

- **Customer App — Android:** The customer-facing shopping application, publicly available on Google Play.
- **Admin App — Android:** A dedicated mobile control panel for store operations.
- **Admin Desktop — Windows:** A standalone desktop version of the control panel, built with Compose Multiplatform and a desktop-specific Firebase REST networking layer.

The administration applications use a shared Kotlin Multiplatform codebase, allowing the Android and Windows Desktop interfaces to share screens, models, and business logic while using platform-appropriate data access implementations.

---

## Live App

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.a2004256_ahmedmohamed.ecommercealhag">
    <img src="https://img.shields.io/badge/Get%20it%20on-Google%20Play-34A853?style=for-the-badge&logo=google-play&logoColor=white" alt="Get it on Google Play" />
  </a>
</p>

**[Open Asouq Al-Hana on Google Play](https://play.google.com/store/apps/details?id=com.a2004256_ahmedmohamed.ecommercealhag)**

| App | Application ID | Availability |
|---|---|---|
| Customer App | `com.a2004256_ahmedmohamed.ecommercealhag` | Published on Google Play |
| Admin App | `com.a2004256_ahmedmohamed.adminecommercealhag` | Android build |
| Admin Desktop | `com.a2004256_ahmedmohamed.adminecommercealhag` | Windows desktop build |

---

## 🏗️ Platform Overview & System Architecture

```mermaid
flowchart TB
    Customer["📱 Customer Android App<br/>(Google Play)"]
    AdminAndroid["📲 Admin Android App"]
    AdminDesktop["🖥️ Admin Windows Desktop<br/>(Standalone .exe)"]
    Firebase[("🔥 Firebase<br/>Authentication & Realtime Database")]
    Worker["⚡ Cloudflare Worker<br/>(Secure Backend Proxy)"]
    Paymob["💳 Paymob Payment Gateway"]

    Customer <-->|"Auth, Catalog, Cart, Favorites & Orders"| Firebase
    AdminAndroid <-->|"GitLive Firebase KMP SDK"| Firebase
    AdminDesktop <-->|"Ktor Client & Firebase REST APIs"| Firebase
    Customer -->|"Initiate Payment Session"| Worker
    Worker <-->|"Payment Requests & Webhooks"| Paymob
    Worker -->|"Verified Payment & Order Updates"| Firebase
```

Firebase Realtime Database is the central data source for store and customer information. The Android applications use the Firebase/Kotlin Multiplatform integration, while the Windows Desktop admin target uses Ktor HTTP requests against Firebase Authentication and Realtime Database REST endpoints.

---

## 🎥 Live App Demo

Watch the full walkthrough of **Asouq Al-Hana (أسواق الهنا)**—covering the customer shopping experience, order flow, and the **Windows Desktop Admin Panel** in action:

[![Watch Asouq Al-Hana Demo Video on Facebook]](https://www.facebook.com/share/v/19zH7r8iMe/)

▶️ **[Watch Full Demo on Facebook](https://www.facebook.com/share/v/19zH7r8iMe/)**  
📲 **[Download Customer App on Google Play](https://play.google.com/store/apps/details?id=com.a2004256_ahmedmohamed.ecommercealhag)**

---

## 📸 Screenshots

Explore the **Asouq Al-Hana (أسواق الهنا)** store experience on [Google Play](https://play.google.com/store/apps/details?id=com.a2004256_ahmedmohamed.ecommercealhag&pcampaignid=web_share):

### 📱 Customer Storefront (Google Play)
| Home & Daily Offers | Categories & Search | Product Details & Quantity | Quick Cart & Checkout |
| :---: | :---: | :---: | :---: |
| ![Home and Daily Offers](screenshots/1.png) | ![Categories and Search](screenshots/2.png) | ![Product Details and Quantity](screenshots/3.png) | ![Quick Cart](screenshots/4.png) |

| Payment Methods (COD, Card, Wallets) | Live Order & Shipment Tracking | Account & Orders History | Profile & Account Settings |
| :---: | :---: | :---: | :---: |
| ![Payment Methods](screenshots/5.png) | ![Live Shipment Tracking](screenshots/6.png) | ![Account and Orders](screenshots/7.png) | ![Profile Settings](screenshots/8.png) |

---

## Customer App Features

### Shopping Experience

- **Home screen:** Promotional banners, featured content, product discovery, and quick access to store sections.
- **Categories:** Browse products by dynamically loaded categories.
- **Product catalog:** Product cards with images, descriptions, current prices, previous prices, and availability notes.
- **Product details:** Dedicated product information, product media, pricing, and quantity controls.
- **Search and filtering:** Find products by name and category.
- **Weight-based products:** Supports products sold by weight, with quantities and prices calculated according to the selected weight.

### Cart, Favorites & Orders

- **Shopping cart:** Add products, change quantities, remove items, and keep cart data associated with the customer or guest session.
- **Guest shopping:** Allows the shopping flow to work without requiring a signed-in account, using a guest cart identity where applicable.
- **Favorites:** Save products to a personal favorites list.
- **Checkout and order creation:** Submit cart items and create order records in Firebase.
- **My Orders:** Review previous orders and follow their available order/payment statuses.
- **Customer profile:** View and manage customer profile information.

### Payments & Notifications

- **Paymob integration:** Online checkout flows for card and mobile-wallet payment methods.
- **Cloudflare Worker payment layer:** Creates payment sessions, handles Paymob callbacks/webhooks, verifies payment notifications, and updates order/payment states in Firebase.
- **Firebase Cloud Messaging:** Supports device-token registration and order-related push-notification delivery through the notification service.

---

## Admin Control Panel Features

The admin control panel is designed to manage the store's daily operations from Android or Windows Desktop.

### Dashboard & Store Data

- Store overview and operational summaries.
- Firebase synchronization state and retry handling.
- Centralized access to products, categories, orders, users, delivery applicants, banners, delivery fees, and payment-order records.

### Product & Inventory Management

- Add, edit, and delete products.
- Manage product names, descriptions, categories, prices, previous prices, and availability notes.
- Update stock information and availability labels.
- Configure weight-based products.
- Select a main product image and additional images from the device gallery; the image-selection flow encodes selected images as Base64 before saving product data.
- Search and filter products, including stock availability states.

### Categories & Promotional Content

- Create, update, and delete product categories.
- Manage category images.
- Add and remove homepage banners and advertisement banners.

### Order & Customer Management

- Browse and inspect customer orders and their items.
- Search and filter orders by their status.
- Update order fulfillment statuses.
- View customer records and related shopping information.
- Update or remove customer records.

### Delivery Operations & Settings

- Review delivery-applicant records and update application statuses.
- View and update the configured delivery fee.
- Access payment/order mapping records used by the Paymob payment flow.

### Admin Authentication

- Admin sign-in using Firebase Authentication.
- Restore an existing admin session.
- Password-reset flow.
- Sign out and clear the active session.

---

## Windows Desktop Admin — Engineering Highlights

The Windows version reuses the shared Compose Multiplatform UI and admin data contracts, while providing a dedicated desktop implementation for Firebase communication.

- **Ktor HTTP client with CIO:** Communicates with Firebase Authentication and Realtime Database through their REST APIs.
- **Platform-specific data source:** The desktop implementation conforms to the shared admin data-source contract, so common screens do not need a separate UI implementation.
- **Background synchronization:** Refreshes the relevant Firebase nodes on a configurable polling interval (6 seconds by default in the current implementation).
- **Session handling:** Uses Firebase ID and refresh tokens to restore and renew the desktop admin session.
- **Local diagnostics:** Timestamped console and file logging helps diagnose authentication, synchronization, and runtime issues.
- **Windows packaging:** Compose Desktop packaging is configured through `jpackage`, with distributable application packages such as `.exe`/`.msi` depending on the configured distribution options.

> **Synchronization note:** Android Firebase listeners can provide event-driven updates. The current desktop repository uses periodic REST polling; it should therefore be described as periodically synchronized rather than as a Firebase streaming listener.

---

## Technology Stack

| Area | Technologies |
|---|---|
| Programming language | Kotlin |
| Multiplatform development | Kotlin Multiplatform (KMP) |
| Shared UI | Compose Multiplatform (CMP), Material 3 |
| UI architecture | Shared screens and models, repository/data-source abstraction, platform-specific `expect`/`actual` implementations |
| State & asynchronous work | Kotlin Coroutines, Flow, StateFlow, SharedFlow |
| Navigation | Voyager |
| Android Firebase integration | GitLive Firebase Kotlin Multiplatform libraries |
| Authentication & database | Firebase Authentication, Firebase Realtime Database |
| Push notifications | Firebase Cloud Messaging (FCM) |
| Desktop networking | Ktor Client, CIO engine |
| Data serialization | Kotlinx Serialization / JSON |
| Payment processing | Paymob |
| Payment backend | Cloudflare Workers, Paymob webhooks, server-side payment verification |
| Desktop distribution | Compose Desktop, `jpackage` |

---

## Architecture

The admin panel separates shared application logic from platform-specific infrastructure:

```text
Admin Control Panel
│
├── commonMain
│   ├── Screens and reusable Compose UI
│   ├── Domain models
│   ├── Admin data-source contract
│   ├── State holders and shared presentation logic
│   └── Navigation and theme
│
├── androidMain
│   └── Android-specific Firebase integration and platform services
│
└── desktopMain
    ├── Desktop application entry point
    ├── Ktor Firebase REST client
    ├── Desktop admin repository
    ├── Session persistence and token renewal
    └── Desktop logging and packaging configuration
```

This structure keeps the admin experience consistent across platforms while allowing each target to use the most suitable integration layer.

---

## Project Structure

The admin application follows a Kotlin Multiplatform source-set layout similar to the one below:

```text
Admin-Panel-E-Commerce-KMP-Client/
├── composeApp/
│   ├── src/
│   │   ├── commonMain/
│   │   │   └── kotlin/
│   │   │       └── .../adminecommercealhag/
│   │   │           ├── data/       # Shared repositories and data-source contracts
│   │   │           ├── model/      # Product, order, user, category and auth models
│   │   │           ├── screens/    # Admin dashboard and management screens
│   │   │           └── ui_ux/     # Shared components, theme and UI helpers
│   │   ├── androidMain/            # Android-specific implementations
│   │   └── desktopMain/            # Windows Desktop entry point and REST data layer
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
└── README.md
```

---

## Getting Started

### Requirements

- JDK 17 or newer.
- Android Studio with Kotlin Multiplatform and Compose Multiplatform support, or IntelliJ IDEA with the relevant plugins.
- A Firebase project with **Email/Password Authentication** and **Realtime Database** configured.
- Android Firebase configuration for the admin package, where required.

### 1. Clone the Admin Repository

```bash
git clone https://github.com/Ahmed27Mohamed/Admin-Panel-E-Commerce-KMP-Client.git
cd Admin-Panel-E-Commerce-KMP-Client
```

### 2. Configure Firebase

1. Create or select your Firebase project.
2. Enable the required Firebase Authentication sign-in method and Realtime Database.
3. Register the Android admin application using this package name:

   ```text
   com.a2004256_ahmedmohamed.adminecommercealhag
   ```

4. Place the matching `google-services.json` in the Android app module location expected by the Gradle configuration (the current project setup uses `composeApp/google-services.json`).
5. Configure the Firebase Web API key and Realtime Database URL required by the desktop REST client using local project configuration.

**Security:** Never commit private keys, service-account files, refresh tokens, production credentials, or payment secrets to GitHub. Keep local configuration and sensitive values outside the repository.

### 3. Run the Android Admin App

Open the project in Android Studio, sync Gradle, select the Android app configuration, and run it on an emulator or physical device.

You can also build a debug APK from the command line:

```bash
# Windows
gradlew.bat :composeApp:assembleDebug

# macOS / Linux
./gradlew :composeApp:assembleDebug
```

### 4. Run the Windows Desktop Admin App

```bash
# Windows
gradlew.bat :composeApp:run

# macOS / Linux
./gradlew :composeApp:run
```

### 5. Create a Windows Desktop Distribution

```bash
gradlew.bat :composeApp:createDistributable
```

The generated distribution is placed under the Compose Desktop build output directory, usually inside:

```text
composeApp/build/compose/binaries/main/app/
```

Make sure the Windows application icon and any resources referenced by the packaging configuration exist before running the packaging task.

---

## Screenshots

Screenshots can be added to the repository under `docs/screenshots/` and embedded here. Suggested captures:

| Customer App | Admin Android | Admin Desktop |
|---|---|---|
| `customer-home.png` | `admin-dashboard-android.png` | `admin-dashboard-desktop.png` |
| `customer-product-details.png` | `admin-products-android.png` | `admin-orders-desktop.png` |

<!--
After adding the screenshot files, replace this table with image links, for example:
![Customer Home](docs/screenshots/customer-home.png)
![Admin Dashboard - Android](docs/screenshots/admin-dashboard-android.png)
![Admin Dashboard - Desktop](docs/screenshots/admin-dashboard-desktop.png)
-->

---

## Project Notes

- The customer-facing Android application is the publicly released product linked above.
- The admin suite has Android and Windows Desktop targets; the Windows version uses a dedicated Ktor/Firebase REST implementation.
- The payment flow depends on external Paymob and Cloudflare Worker configuration. Payment credentials must remain server-side.
- Firebase data structures and security rules must be configured for the target store before deploying an admin build.

---

## Author

**Ahmed Mohamed**  
Kotlin / Android / Kotlin Multiplatform Developer  
GitHub: [@Ahmed27Mohamed](https://github.com/Ahmed27Mohamed)

---

<p align="center">
  <strong>Asouq Al-Hana — A shared multiplatform foundation for shopping and store management.</strong>
</p>
