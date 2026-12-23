# DaunPay — SDG 8 E-Wallet (TTTM2213 Project 2)

**Student:** Zhang Xiaoyue (A214091)
**Instructor:** Dr Mohamad Norizal bin Abdullah
**Course:** TTTM2213 Mobile Application Programming

## Project Description
DaunPay is a simple e-wallet app built with Kotlin and Jetpack Compose. Users can top up, pay merchants by scanning a QR code, check live exchange rates, and donate to a community fund that supports local micro-businesses.

## SDG Theme
**SDG 8: Decent Work and Economic Growth**
Many small hawkers and micro-businesses rely on cash and have little access to digital payments or community support. DaunPay makes small digital payments easy, helps users track their spending, and lets the community support local micro-businesses through a shared, transparent fund.

## Features
| # | Screen | Feature | Technology |
|---|--------|---------|------------|
| 1 | Home | Balance, quick top up, service shortcuts | Jetpack Compose |
| 2 | Top Up | Top up with a chosen payment method | Room |
| 3 | Receipt | Shows the result of a top up or payment | ViewModel |
| 4 | Transactions | List of all transactions (green = in, red = out) | Room + Flow |
| 5 | Transaction Details | Details of one transaction | Navigation |
| 6 | Scan & Pay | Scan a merchant QR code with the camera and pay | CameraX + ML Kit (sensor) |
| 7 | Global Rates | Live MYR exchange rates for 8 currencies | Retrofit (Web API) |
| 8 | Community Fund | Donate and see all donations in real time | Firebase Firestore (cloud) |

## Tech Stack
- Kotlin, Jetpack Compose, Material 3
- Navigation Compose, ViewModel, StateFlow
- Room (local database, works offline)
- Retrofit + Gson — [Frankfurter API](https://frankfurter.dev) (free, no API key)
- CameraX + ML Kit Barcode Scanning (camera sensor)
- Firebase Cloud Firestore (cloud database, real-time updates)

## Setup Instructions
1. Clone this repository:
   `git clone https://github.com/a214091-freya/A214091_ZHANGXIAOYUE_Norizal_Project2.git`
2. Open the project in **Android Studio** and wait for Gradle sync to finish.
3. `app/google-services.json` is already included and connects the app to Firebase.
4. Run the app on an emulator or phone (Android 7.0 / API 24 or higher). Internet is needed for Global Rates and Community Fund.
5. **Testing QR scan on the emulator:** open Extended Controls → Camera → Virtual scene images, add a QR code image with the text `DAUNPAY:Kedai Ali` to the Wall, then point the back camera at it. You can also enter the merchant name manually.

## Permissions
- `INTERNET` — Web API (exchange rates) and Firebase Firestore
- `CAMERA` — QR code scanning (requested at runtime)

## Data Design
- **Room (local):** table `transactions` — id, amount, method, time, type (TOPUP / PAYMENT / DONATION)
- **Firestore (cloud):** collection `donations` — name, amount, message, timestamp

## Acknowledgement
Parts of this project were developed with the help of AI assistants (Claude) for debugging, code explanation and documentation. All code was reviewed, tested and understood by the student.
