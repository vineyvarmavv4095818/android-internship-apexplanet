# SkyNow - Weather App (Task 2: UI/UX)

SkyNow is an Android weather app built with **Kotlin** and **XML layouts** as part of the **ApexPlanet Software Pvt. Ltd. App Development Internship** (Task 2: Designing and Implementing UI/UX).

This task focuses on designing the interface in Figma and implementing it in Android Studio using Material Design 3. The city data is currently **static (dummy data)**. Real weather data from an API will be added in Task 3.

---

## Features

- **Login screen** with input validation (email and password must not be empty)
- **Home screen** showing a list of cities with temperature and condition (RecyclerView + MaterialCardView)
- **Detail screen** that opens when a city is tapped
- **Bottom navigation** with 3 tabs: Home, Search, Settings
- **Settings screen** with a Dark mode switch
- **Light and dark themes** with a custom color palette
- **Custom font** (Poppins) applied across the app
- **Responsive layout** for different phone sizes, landscape mode, and tablets (2-column grid on wide screens)

---

## Design

Wireframes and mockups were created in **Figma**.

- Figma link: `<paste your Figma link here>`
- Exported designs are available in the [`design/`](design/) folder.

**Color palette**

| Role | Light | Dark |
|---|---|---|
| Primary | `#1E88E5` | `#64B5F6` |
| Background | `#F5F9FF` | `#121212` |
| Surface | `#FFFFFF` | `#1E1E1E` |
| Text | `#1A1A1A` | `#FFFFFF` |
| Accent | `#FFB300` | `#FFCA28` |

---

## Tech Stack

- **Language:** Kotlin
- **UI:** XML layouts, Material Design 3 components
- **Components:** RecyclerView, Fragments, BottomNavigationView, TextInputLayout, MaterialButton
- **IDE:** Android Studio
- **Design tool:** Figma
- **Version control:** Git and GitHub
- **Min SDK:** API 24 (Android 7.0)

---

## Project Structure

```
task2/
├── app/
│   └── src/main/
│       ├── java/com/vinay/skynow/
│       │   ├── LoginActivity.kt
│       │   ├── MainActivity.kt
│       │   ├── DetailActivity.kt
│       │   ├── HomeFragment.kt
│       │   ├── SearchFragment.kt
│       │   ├── SettingsFragment.kt
│       │   ├── City.kt
│       │   └── CityAdapter.kt
│       └── res/
│           ├── layout/        (activity and fragment layouts)
│           ├── menu/          (bottom navigation menu)
│           ├── font/          (Poppins)
│           ├── values/        (colors, themes)
│           └── values-night/  (dark mode colors)
├── design/                    (Figma wireframes and mockups)
├── screenshots/               (app screenshots)
└── README.md
```

---

## How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/vineyvarmavv4095818/android-internship-apexplanet.git
   ```
2. Open Android Studio and choose **File > Open**, then select the `task2` folder.
3. Wait for the Gradle sync to finish.
4. Select an emulator or a connected Android device.
5. Click **Run**.

**Requirements:** Android Studio (latest stable version), JDK (bundled with Android Studio), Android SDK with API 24 or higher.

---

## What I Learned

- Basics of UI/UX: consistency, spacing, contrast, and touch target size
- Creating wireframes and mockups in Figma
- Converting a design into Android XML layouts
- Using RecyclerView with a custom adapter
- Navigating between screens using Intents and fragments
- Applying themes, custom fonts, and dark mode with `values-night`
- Building layouts that adapt to different screen sizes

---

## Roadmap

- [x] Task 1: Onboarding and environment setup
- [x] Task 2: UI/UX design and implementation
- [ ] Task 3: Backend integration and weather API
- [ ] Task 4: Advanced features and testing
- [ ] Task 5: Finalization, deployment, and presentation

---

## Author

**Vinay Verma**
App Development Intern, ApexPlanet Software Pvt. Ltd.

GitHub: [vineyvarmavv4095818](https://github.com/vineyvarmavv4095818)
