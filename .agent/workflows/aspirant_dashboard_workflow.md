---
description: Verify Aspirant Dashboard Navigation & UI
---

# Aspirant Dashboard Navigation Updates

This workflow verifies the improvements made to the Aspirant Dashboard:
1.  **Navigation**: "Upcoming Sessions" and "Completed Sessions" stats cards are now clickable.
2.  **Filtering**: Clicking these cards takes you to a filtered list (Confirmed vs Completed).
3.  **Visuals**: Added professional arrow icons (➡️) to indicate interactivity.

---

## 🛠️ Step 1: Rebuild Project
Since we modified layouts (added IDs and Icons) and code (filtering logic), a **Rebuild is Required**.

1.  **Build** → **Rebuild Project**.
2.  Wait for success.
3.  **Run** the app.

---

## 📱 Step 2: Verification Steps

### 1. View Dashboard
-   Login as **Aspirant**.
-   Look at the top "Stats" cards (**Upcoming** & **Completed**).
-   **Verify:** You see a **gray arrow icon ➡️** next to the numbers.

### 2. Check Upcoming Navigation
-   Tap the **"Upcoming Sessions"** card.
-   **Verify:** It acts like a button and navigates to the Bookings screen.
-   **Verify:** The list shows **"Confirmed"** sessions (Green status).

### 3. Check Completed Navigation
-   Tap the **"Completed Sessions"** card.
-   **Verify:** It navigates to the Bookings screen.
-   **Verify:** The list shows **"Completed"** sessions (or empty if none).

---

## ❓ Common Issues
-   **App Crash:** Did you rebuild? The new IDs (`cardUpcomingStats`) won't be found without a rebuild.
-   **No Arrows:** Rebuild to ensure the XML changes are applied.
