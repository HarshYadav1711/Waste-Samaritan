# How to Run the Geofence App — Step-by-Step Guide

This guide walks you through running the Geofence Android app from scratch. No prior Android experience is required.

---

## Part 1: What You Need

### 1.1 Install Android Studio

1. Go to: **https://developer.android.com/studio**
2. Click **Download Android Studio**.
3. Run the installer and follow the steps (you can keep the default options).
4. When the setup wizard asks, install:
   - **Android SDK**
   - **Android SDK Platform** (at least one version, e.g. API 34)
   - **Android Virtual Device (AVD)** — this is the emulator
5. Finish the wizard and open Android Studio.

### 1.2 (Optional) Use a Real Android Phone

- You can run the app on a **physical device** instead of an emulator.
- The phone must run **Android 10 (API 29)** or newer.
- You’ll need a **USB cable** to connect it to your computer.

---

## Part 2: Open the Project

### 2.1 Locate the Project Folder

- The project lives in this folder:  
  **`d:\Fun\Waste Samaritan`**  
  (or wherever you saved/cloned it.)

### 2.2 Open It in Android Studio

1. Start **Android Studio**.
2. On the welcome screen, click **Open** (or **File → Open** if a project is already open).
3. In the file picker, go to **`d:\Fun\Waste Samaritan`** and select this **folder** (the one that contains `build.gradle.kts` and the `app` folder).
4. Click **OK**.
5. If you see **“Trust Project?”**, click **Trust Project**.

### 2.3 Wait for Gradle Sync

1. Android Studio will start **“Gradle Sync”** (you’ll see a progress bar at the bottom).
2. The first time can take **several minutes** (it downloads dependencies).
3. Wait until it finishes. If you see **“Gradle sync finished”** or no errors, you’re good.
4. If it asks to **install or update** something (e.g. SDK components), accept and wait for it to complete.

**Common sync issues:**

- **“SDK location not found”**  
  Android Studio will usually prompt you to set the SDK path. Use the path it suggests (often something like `C:\Users\YourName\AppData\Local\Android\Sdk`).

- **Sync failed / red errors**  
  Try **File → Invalidate Caches → Invalidate and Restart**. After restart, let Gradle sync again.

---

## Part 3: Choose How to Run the App (Emulator or Phone)

You need a **target device**: either an **Android Emulator** or a **physical phone**.

---

### Option A: Run on an Emulator (Virtual Device)

#### Step A1: Open Device Manager

1. In Android Studio, look at the **top toolbar**.
2. Click the **Device Manager** icon (phone with a small green Android), or use **Tools → Device Manager**.

#### Step A2: Create a New Virtual Device

1. In Device Manager, click **Create Device** (or the **+** button).
2. **Phone:** Pick any phone (e.g. **Pixel 6**). Click **Next**.
3. **System Image:**
   - Choose a **release** with API **29** or higher (e.g. **API 34**).
   - If it says **Download** next to it, click **Download**, wait for it to finish, then select it.
   - Click **Next**.
4. **AVD settings:** You can leave defaults. Click **Finish**.

#### Step A3: Start the Emulator

1. In Device Manager, find the device you just created.
2. Click the **Play (▶)** button next to it.
3. Wait for the emulator window to open and for Android to finish booting (you’ll see the home screen).

You’ll use this emulator as the “phone” when you run the app.

---

### Option B: Run on a Physical Android Phone

#### Step B1: Enable Developer Options on the Phone

1. Open **Settings** on your phone.
2. Go to **About phone**.
3. Find **Build number** and **tap it 7 times**. You should see “You are now a developer!” (or similar).

#### Step B2: Enable USB Debugging

1. Go back to **Settings**.
2. Open **System → Developer options** (or **Developer options** if it’s at the top level).
3. Turn on **USB debugging**.

#### Step B3: Connect the Phone

1. Connect the phone to your computer with a **USB cable**.
2. On the phone, if a popup **“Allow USB debugging?”** appears, check **“Always allow from this computer”** and tap **Allow**.
3. In Android Studio, the phone should appear in the **device dropdown** (see next section) once it’s recognized.

---

## Part 4: Run the App

### 4.1 Select the Device

1. At the **top** of Android Studio, find the **device dropdown** (it might say “No devices” or the name of an emulator/phone).
2. Click it and choose:
   - Your **emulator** (e.g. “Pixel 6 API 34”), or  
   - Your **physical device** (e.g. “Galaxy …” or “Pixel …”).

### 4.2 Start the App

1. Click the green **Run** button (▶) in the toolbar, or use **Run → Run 'app'**.
2. Android Studio will **build** the app (first time may take a minute or two).
3. The app will **install** on the selected device and **launch** automatically.

You should see the Geofence app open with a map (OpenStreetMap).

---

## Part 5: First Time Inside the App (Permissions)

When you run the app for the first time, it will ask for permissions.

### 5.1 Location Permission

1. A dialog will ask for **location** access.
2. Tap **Allow** or **While using the app** (or **Only this time** to test).
3. For **background geofencing** (so geofences work when the app is closed or in the background), when it asks again, choose **Allow all the time** or **Allow all the time when using the app** (wording depends on Android version).

### 5.2 Notifications (Android 13+)

1. If you see **“Allow notifications?”**, tap **Allow** so you get entry/exit alerts for geofences.

After that, you can use the app: **double-tap on the map** to add a geofence, and use the bottom tabs for **Map**, **Geofences**, and **History**.

---

## Part 6: Quick Test Checklist

- [ ] Android Studio installed and project opens without errors.
- [ ] Gradle sync completed successfully.
- [ ] Emulator created and started **or** phone connected with USB debugging on.
- [ ] Device selected in the Run dropdown.
- [ ] Green Run button clicked; app built, installed, and launched.
- [ ] Location (and optionally “all the time”) and notifications allowed.
- [ ] Map loads; double-tap on map opens “Add geofence” dialog.

---

## Part 7: Troubleshooting

### “No devices” in the dropdown

- **Emulator:** Open **Device Manager** and start an emulator (click ▶). Wait until it’s fully booted.
- **Phone:** Check USB cable, enable USB debugging, and accept the “Allow USB debugging?” prompt on the phone. Try another USB port or cable if it still doesn’t appear.

### App installs but crashes on open

- Make sure the device is **API 29 or higher** (Android 10+).
- In Android Studio, open **Run → Run 'app'** again and check the **Logcat** tab at the bottom for red error messages. Those lines often explain the crash.

### Map is blank

- The app needs **internet** to load map tiles. On the emulator, ensure it has network access. On a phone, check Wi‑Fi or mobile data.

### Gradle sync keeps failing

- Ensure you have a **stable internet** connection.
- Try **File → Invalidate Caches → Invalidate and Restart**.
- Check **File → Settings → Build → Gradle** and confirm “Gradle JDK” is set (e.g. to the JDK that Android Studio suggests).

### Build error: “SDK location not found”

- When prompted, set the Android SDK path (e.g. `C:\Users\YourName\AppData\Local\Android\Sdk`). You can also set it in **File → Settings → Appearance & Behavior → System Settings → Android SDK**.

---

## Summary

1. Install **Android Studio** and open the **Waste Samaritan** project folder.  
2. Wait for **Gradle sync** to finish.  
3. Create and start an **emulator** **or** connect a **phone** with USB debugging.  
4. Select that device and click the green **Run** button.  
5. Allow **location** (and **notifications** if asked).  
6. Use **double-tap on the map** to add geofences and the bottom tabs to switch screens.

No API key or billing is required; the map uses free OpenStreetMap tiles.
