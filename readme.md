# EV Charge Price & Campaign Tracker ⚡🚗

A modern mobile application designed for Electric Vehicle (EV) owners to easily track real-time charging unit prices and discover exclusive promotional campaigns across various charging networks.

**Live:** [https://egegurkan.github.io/EV/](https://egegurkan.github.io/EV/)

## ✨ Features

*   **Real-Time Pricing:** Stay updated with the latest AC, DC, and HPC (High Power Charging) unit prices for major EV charging operators in Turkey (e.g., Tesla, ZES, Trugo, WAT).
*   **Smart Filtering:** Quickly filter charging stations by charger type (AC, DC, HPC) using the intuitive top bar toggles.
*   **Favorites System:** Save your preferred charging operators or stations to access their pricing instantly.
*   **Campaigns & Discounts:** A dedicated tab to explore current partnerships, discounts, and campaigns (e.g., Vodafone Red discounts, Togg special rates).
*   **Promo Code Integration:** Easily copy campaign promo codes with a single tap to use in the respective operator's app.
*   **Parking Fee (İşgaliye) Indicator:** Each operator card shows on the right whether the operator charges an idle/parking fee for staying plugged in after charging finishes (Var = yes, Yok = no).
*   **Last Updated Timestamp:** Always know exactly when the pricing data was last refreshed.
*   **Clean & Modern UI:** Built with a user-friendly, card-based interface and seamless bottom navigation.

## 🌐 Web Version

`index.html` is a single-file web version of the app (no build step, no external resources, no cookies or analytics). It reads the same `EVChargePriceTags.txt` and `EVCampaigns.txt` files as the Android app, so updating those files updates both. Favorites, filters and the theme (System / Light / Dark / OLED) are stored only in the browser, and the last loaded data is kept for offline viewing.

## 📱 Android App

The Android app (Kotlin, Jetpack Compose) lives in `app/` with its Gradle files in the repository root. The workflow in `.github/workflows/main.yml` runs the price-parser and station-card tests and builds a single signed **`EV+.apk`**; the latest build is on the [Releases page](https://github.com/EgeGurkan/EV/releases). Updates to the price and campaign files do not trigger a new build, because the app downloads them at runtime.

## 📄 Data Format

Each operator block in `EVChargePriceTags.txt` has the operator name, optional `AC:`, `DC:` and `HPC:` lines (prices in ₺/kWh, ranges allowed) and an optional `İşgaliye Bedeli Var` / `İşgaliye Bedeli Yok` line; blocks are separated by a blank line.

## Disclaimer

- **Informational use only.** Prices, campaigns and promo codes are collected from publicly available sources and may be incomplete, outdated or incorrect. Always confirm the current price and campaign terms in the official app or website of the charging operator before charging. The author accepts no responsibility for any price differences, failed campaigns or costs incurred.
- This is an independent, non-commercial hobby project. It is **not affiliated with, endorsed by or sponsored by** Tesla, ZES, Trugo, WAT, Vodafone, Togg or any other charging operator, brand or company mentioned. All names, logos and trademarks belong to their respective owners and are used only to identify the operators and their public offers.
- If you are a rights holder and want something changed or removed, please [open an issue](https://github.com/EgeGurkan/EV/issues).
- The software is provided **"as is", without warranty of any kind**. To the maximum extent permitted by law, the author is not liable for any damages arising from its use.

## License

Released under the [MIT License](LICENSE).
