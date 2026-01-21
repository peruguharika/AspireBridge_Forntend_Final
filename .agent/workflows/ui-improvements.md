---
description: Apply Achiever Booking & Slot UI Improvements
---

# Achiever Booking & Slot UI Improvements

This workflow applies the UI changes for:
- **Professional Slot Selection**: Chip-style design for time slots
- **Achiever Booking Workflow**: Separate tabs for "Pending Requests" and "Upcoming Sessions"
- **Clear Aspirant Identity**: Booking requests show clear Aspirant names

## Steps to Apply:

### 1. Rebuild Project
In Android Studio:
- Click **Build** → **Rebuild Project**
- Wait for build to complete (2-5 mins)

### 2. Run App
- Click **Run** (Green Play Button)

## Verification:

### For Aspirants:
1. Go to "Browse Mentors" and click "Book Session"
2. **Verify:** Time slots now look like professional chips (boxes) instead of plain text list.

### For Achievers:
1. Go to "Bookings" tab (bottom navigation)
2. **Verify:** You see two tabs: **Requests** and **Upcoming**
3. **Verify:** "Requests" tab shows pending bookings with Aspirant Name clearly visible
4. Click **"Accept"** on a request
5. **Verify:** The request disappears from "Requests" tab
6. switch to **"Upcoming"** tab
7. **Verify:** The accepted booking appears here

## Troubleshooting:
- If layout looks broken, try **File** → **Invalidate Caches / Restart**
- If slots don't load, check internet connection
