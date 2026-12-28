# Kaliwal Shop Management — v0.5

A redesigned Android Jetpack Compose source project.

## Included screens
- Dashboard — blue theme, overview cards and quick actions
- Customers — purple theme, searchable customer list
- Products — emerald theme, searchable inventory and stock indicators
- Sales — orange theme, sale entry and transaction list
- Reports — rose theme, financial and inventory summaries

Currency: AFN. UI language: English. Existing local SharedPreferences keys (`products`, `customers`, `sales`) are retained for data compatibility with the repository version.

## Build
Open this folder in Android Studio (Giraffe or newer), allow Gradle sync, then Build > Build APK(s).

The ZIP includes Gradle wrapper configuration but not the wrapper executable/JAR. Android Studio can sync the project and install the wrapper if needed.
