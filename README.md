# WasteSamaritanGeoFence
**Android Native Geofencing Application**

---

##  Overview

WasteSamaritanGeoFence is a native Android application built as part of the Android Development Internship assessment for **Waste Samaritan**.

The purpose of this project is to demonstrate a real-world implementation of **location geofencing**, where the application can detect when a user enters or exits a defined geographical boundary and record visit history with accurate timestamps and duration.

The application is designed with a strong focus on:

- real-world reliability  
- clean architecture  
- background location handling  
- offline persistence  
- production-grade Android practices  

This project closely reflects the type of location-based systems used in urban operations such as waste collection monitoring and field movement tracking.

---

##  Key Features

###  Interactive Map (OpenStreetMap)

- Fully free and open-source map using **MapLibre + OpenStreetMap**
- No billing account or API keys required
- Smooth zooming and panning
- Long-press gesture to add geofences

---

###  Geofence Creation

- Add multiple geofences directly from the map
- Custom name for each location
- Radius selection between **10m – 50m**
- Visual circle overlay representing the geofence boundary
- Persistent storage using Room DB

---

###  Entry & Exit Detection

- Automatically detects when the user:
  - enters a geofence
  - exits a geofence
- Works even when the app is in background
- Uses Android’s native **Geofencing API**

---

###  Visit Duration Tracking

For every geofence visit:

- entry time is recorded
- exit time is recorded
- total duration spent inside the location is calculated
- data is stored locally for offline access

---

###  Visit History

Displays a chronological list of:

- geofence name
- visit date
- entry time
- exit time
- duration spent

Sorted with most recent visits shown first.

---

###  Persistent Storage

- All geofences remain available even after:
  - app kill
  - device restart
  - app relaunch
- Implemented using **Room Database**

---

##  Application Screens

1. **Map Screen**
   - View map
   - Add geofences
   - Radius visualization
   - Existing geofences automatically restored

2. **Geofence List Screen**
   - Location name
   - Latitude & longitude
   - Radius
   - Creation timestamp

3. **Visit History Screen**
   - Entry & exit records
   - Duration calculation
   - Location mapping

---

##  Architecture Overview

The project follows **clean MVVM architecture**:

```
UI (Jetpack Compose)
│
ViewModel (StateFlow)
│
Repository
│
Room Database
│
Location & Geofence Manager
```

### Key Design Principles

- Single source of truth
- Unidirectional data flow
- Lifecycle-safe operations
- Coroutine-based background work
- Separation of concerns

---

##  Tech Stack

### Language & Platform
- Kotlin
- Android 10+ (API 29+)

### UI
- Jetpack Compose
- Material 3

### Map
- MapLibre GL Native
- OpenStreetMap tiles

### Location
- Google Play Services Location
- GeofencingClient
- BroadcastReceiver

### Persistence
- Room Database
- Kotlin Coroutines
- Flow / StateFlow

### Build
- Gradle Kotlin DSL
- Java 17 (LTS)

---

##  Project Structure

```
com.geofence.app

├── data
│   ├── dao
│   ├── database
│   └── entity
│
├── domain
│   ├── model
│   └── repository
│
├── location
│   ├── GeofenceManager
│   ├── GeofenceBroadcastReceiver
│   └── LocationPermissionManager
│
├── ui
│   ├── map
│   ├── geofence_list
│   └── visit_history
│
└── viewmodel
```

---

##  Permissions Used

- `ACCESS_FINE_LOCATION`
- `ACCESS_BACKGROUND_LOCATION`

Permissions are requested contextually with clear user explanation.

---

##  Tested On

- Android 10 (API 29)
- Android 12
- Android 14
- Physical device and emulator

---

##  How to Run

1. Clone the repository
2. Open in Android Studio (Iguana or newer)
3. Ensure Java 17 is selected
4. Enable device location
5. Run the application
6. Grant location permissions
7. Add geofences via long-press on the map

---

##  Notes

- Map rendering uses open-source OpenStreetMap tiles
- No paid APIs or billing accounts are required
- All functionality works offline once geofences are created
- Designed to closely reflect real production workflows

---

##  Learning Outcomes

This project strengthened understanding of:

- Android background location handling
- Geofencing APIs and transition events
- Jetpack Compose state management
- Room relational data modeling
- Kotlin Flow combination
- Clean architecture implementation
- Open-source GIS integration

---

##  Demo Video

A complete walkthrough video demonstrating:

- geofence creation
- entry & exit detection
- notification triggers
- visit history recording

is shared separately as part of the assignment submission.

---

##  Developer

**Harsh Yadav**  
Android Developer | Kotlin | Jetpack Compose

---

##  Final Note

This project was built with the intent of simulating real production requirements rather than creating a demo application. Special attention was given to correctness, stability, and long-term maintainability — the same qualities expected in field-level civic technology platforms.

