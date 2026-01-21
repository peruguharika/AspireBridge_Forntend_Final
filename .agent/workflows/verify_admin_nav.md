---
description: Verify Admin Dashboard Navigation functionality (Stats Cards -> Screens)
---

# 1. Rebuild the Application
Since we modified the XML layout (added IDs) and Fragment code, a **Rebuild** is required.

1.  **Build > Clean Project**.
2.  **Build > Rebuild Project**.
3.  Run the app.

# 2. Login as Admin
1.  Use your Admin credentials.
2.  Land on the **Admin Dashboard**.

# 3. Verify Stats Card Navigation
Click on each stats card to verify the destination:

1.  **"Total Users" Card**:
    *   **Action**: Click the card.
    *   **Expected**: Navigates to **"User Management"** tab (Bottom Navigation switches to Users).
    *   **Check**: You should see the list of users.

2.  **"Active Mentors" Card**:
    *   **Action**: Click the card.
    *   **Expected**: Screen content changes to **"Active Mentors"**.
    *   **Check**: You should see **ONLY** the list of Mentors (Achievers). Toolbar title updates to "Active Mentors".

3.  **"Total Bookings" Card**:
    *   **Action**: Click the card.
    *   **Expected**: Screen content changes to **"All Bookings"**.
    *   **Check**: Toolbar title updates to "All Bookings". List of bookings appears.

4.  **"Total Revenue" Card**:
    *   **Action**: Click the card.
    *   **Expected**: Navigates to **"Wallet & Withdrawals"** tab.
    *   **Check**: You should see the wallet/earnings screen.

# 4. Verify "Back" Behavior (Opt)
*   For "Bookings" (which is not a tab), check if you can navigate back to "Overview" via the bottom navigation "Overview" tab.
