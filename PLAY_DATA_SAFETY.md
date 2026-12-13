# Google Play Data Safety Responses

**App:** Let's Stretch Pro (`letshangllc.stretchingroutinespro`)  
**Version:** 3.1.0 (versionCode 101)  
**Last Updated:** December 2026  
**Target SDK:** 36

This document provides responses for the Google Play Console Data Safety section.

---

## Overview

Let's Stretch Pro is a **paid, ad-free** stretching routines app. Bundled stretch content ships in the APK; an optional HTTPS refresh may fetch the public content.json from GitHub. Custom routines and optional user-selected photos are stored **locally on device** in a SQLite database (`StretchesDatabase.db`). The app does **not** include AdMob, UMP, Play Services Ads, analytics, crash reporting, or other third-party tracking SDKs. Google Play In-App Review may be invoked after real use (at most once per version) and does not show ads.

---

## Data Collection Summary

| Data Type | Collected | Shared | Purpose |
|-----------|-----------|--------|---------|
| Photos / media (optional) | Yes (on-device only) | No | User-chosen routine/stretch images |
| Other personal info | No | No | — |
| App interactions / analytics | No | No | — |
| Advertising ID | No | No | No ads |
| Crash logs / diagnostics | No | No | No crash SDK |

---

## Detailed Data Types

### Photos and videos (optional)
- **Collected:** Yes — only if the user picks an image for a custom routine or stretch via the system document picker.
- **Shared:** No
- **Stored:** Locally in the app's SQLite database (as image bytes)
- **Purpose:** App functionality (displaying custom routines)
- **Optional:** Yes
- **Encrypted in transit:** N/A (no network upload)
- **Deletion:** User can delete custom routines in-app; uninstalling the app removes local data

### App activity
- Not collected for analytics. Local counters may track launch/completion counts solely to gate the optional Play in-app review preask (on-device SharedPreferences).

### Device or other IDs
- **Advertising ID:** Not used / not collected.

---

## Data sharing

None. No advertising SDKs. Optional network calls are HTTPS GETs for public stretch content JSON only.

---

## Security practices

- Data is encrypted in transit where network is used (HTTPS content refresh).
- Users can request deletion by deleting custom routines or uninstalling.

---

## Ads

**This app contains no ads.** Do not declare advertising ID / ads data collection for Pro.
