---
description: Verify recent UI fixes and Backend integration (Achiever/Aspirant Dashboards, Support Tickets)
---

# 1. Rebuild the Application
Since we made changes to XML layouts and Backend Models, a full rebuild is required.

1.  In Android Studio, go to **Build > Clean Project**.
2.  Then go to **Build > Rebuild Project**.
3.  If you see any "XML Namespace" errors, they should be fixed now.
4.  Run the app on your device/emulator.

# 2. Verify Achiever Dashboard Changes
1.  **Login as Achiever**.
2.  On the Dashboard:
    *   Check for the new **"Create Post" card** (horizontal card, likely below verification status).
    *   Verify the old small button in the header is gone.
    *   Click the card -> Should open "Create Post" screen.
3.  Navigate to **Bookings/Requests Tab**:
    *   Ideally via bottom navigation or dashboard link.
    *   You should see a **Toggle Group** at the top: **"Requests"** vs **"Upcoming"**.
    *   **Requests Tab**: Should show pending booking requests.
    *   **Upcoming Tab**: Should show confirmed/completed bookings.
    *   **Aspirant Name**: Check if the cards clearly display the Aspirant's name (e.g. "John Doe").

# 3. Verify Aspirant Dashboard Changes
1.  **Login as Aspirant**.
2.  On the Dashboard:
    *   Locate the **"Upcoming Sessions"** and **"Completed Sessions"** stats cards.
    *   Check for the **Arrow Icon** (Navigation indicator).
    *   **Click "Upcoming Sessions"**: Should navigate to Bookings screen -> "Upcoming" tab (or filtered list).
    *   **Click "Completed Sessions"**: Should navigate to Bookings screen -> "Completed" tab (or filtered list).

# 4. Verify Support Ticket Submission
1.  Go to **Profile > Help & Support** (or equivalent menu).
2.  Click **"Submit Ticket"** or **"Contact Support"**.
3.  Fill in Subject and Description.
4.  Click **Submit**.
5.  **Expected**: Success Toast message. (Backend should now receive `userName`, `userType`, `category`, `priority`).

# 5. Verify Viewing Reports
1.  After submitting, check the list of **"Your Tickets"** (if visible on that screen).
2.  **Expected**: The list should load without crashing (Fixed the `getUserReports` JSON array/object mismatch).
