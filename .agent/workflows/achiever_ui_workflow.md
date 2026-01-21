---
description: Apply Achiever Booking & Slot UI Improvements
---

# Achiever Booking & Slot UI Improvements Workflow

This plan details the implementation and verification steps for the following features:
1.  **Professional Slot Selection UI**: Modern, chip-style design for time slots.
2.  **Achiever Booking Management**: Separate tabs for "Pending Requests" and "Upcoming Sessions".
3.  **Aspirant Name Display**: Clear visibility of who requested the session.

---

## 🛠️ Step 1: Verify & Fix Build Configuration
We encountered XML namespace errors previously. Ensure the following files have the `xmlns:app` declaration:

-   **File:** `app/src/main/res/layout/fragment_achiever_bookings.xml`
    -   **Add:** `xmlns:app="http://schemas.android.com/apk/res-auto"` to the root LinearLayout.
-   **File:** `app/src/main/res/layout/item_slot.xml`
    -   **Add:** `xmlns:app="http://schemas.android.com/apk/res-auto"` to the root LinearLayout.

*(Note: These fixes were applied in the previous step. Ensure they are saved.)*

---

## 🏗️ Step 2: Rebuild the Project
Since layouts and Kotlin logic were modified, a full rebuild is required.

1.  Open Android Studio.
2.  Go to **Build** → **Clean Project**.
3.  Go to **Build** → **Rebuild Project**.
4.  Ensure the build completes successfully (check the "Build" tab at the bottom).

---

## 📱 Step 3: Run and Test the App

### 1. **Testing Professional Slot UI (Aspirant View)**
   -   **Login:** Sign in as an **Aspirant**.
   -   **Action:** Go to "Browse Mentors" and select any mentor.
   -   **Action:** Click the "Book Session" button.
   -   **Verify:** The time slots should now appear as clean, modern "chips" (rounded boxes) instead of a plain list.
   -   **Verify:** Selecting a slot highlights it clearly.

### 2. **Testing Booking Request Name (Achiever View)**
   -   **Login:** Sign in as an **Achiever/Mentor**.
   -   **Action:** Navigate to the "Bookings" tab (bottom navigation).
   -   **Verify:** You should see a list of booking requests.
   -   **Check:** Verify that the **name of the Aspirant** is clearly displayed (e.g., "John Doe") on the booking card.

### 3. **Testing Acceptance Workflow (Achiever View)**
   -   **State:** You are on the "Bookings" screen.
   -   **Tabs:** Notice the two tabs at the top: **"Requests"** (default) and **"Upcoming"**.
   -   **Action:** In the "Requests" tab, find an item with "Pending" status.
   -   **Action:** Click the **"Approve"** (or Accept) button.
   -   **Result:** The booking item should disappear from the "Requests" tab.
   -   **Verify:** Switch to the **"Upcoming"** tab.
   -   **Result:** The accepted booking should now appear here with "Confirmed" status.

---

## ❓ Troubleshooting

-   **App Crashes on Launch:**
    -   Double-check that you rebuilt the project after fixing the XML errors.
    -   Check Logcat for `InflateException`.

-   **Tabs Not Working:**
    -   Ensure the `MaterialButtonToggleGroup` listener logic matches the IDs in the XML (`btnTabRequests` / `btnTabUpcoming`).

-   **Slot UI Looks Wrong:**
    -   Ensure `bg_card_rounded` or `type_selected_bg` drawables exist and look correct.

---

This workflow confirms that the Achiever experience is professional, organized, and functional.
