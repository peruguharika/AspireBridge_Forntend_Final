---
description: Fix achiever approval status display and slot management with professional UI
---

# Implementation Plan: Achiever Approval Status & Slots Fix with Professional UI

## Problem Statement
1. When admin accepts an achiever, the status still shows "Pending - Waiting for Approval" on the achiever's home page
2. The Slots page shows "Error: Parameter type must not include a type variable" error
3. UI layouts need to be more professional and modern

## Changes Made

---

## Part 1: Functionality Fixes

### 1. AchieverOverviewFragment.kt
**File**: `app/src/main/java/com/simats/ASPIREBRIDGE/ui/dashboard/AchieverOverviewFragment.kt`

- Added `refreshUserDataAndFetch()` method that fetches latest user data from backend
- Saves updated user to SessionManager before displaying
- Uses new professional drawables for verification status

### 2. AchieverDashboardFragment.kt
**File**: `app/src/main/java/com/simats/ASPIREBRIDGE/ui/dashboard/AchieverDashboardFragment.kt`

- Dynamically checks approval status each time Slots tab is clicked
- Prevents accessing slots if not verified

### 3. Models.kt
**File**: `app/src/main/java/com/simats/ASPIREBRIDGE/data/model/Models.kt`

- Added `AvailabilityRequest` data class for typed API requests

### 4. ApiService.kt
**File**: `app/src/main/java/com/simats/ASPIREBRIDGE/data/network/ApiService.kt`

- Updated `updateAvailability()` to use `AvailabilityRequest` instead of `Map<String, Any>`

### 5. AvailabilityManagerFragment.kt
**File**: `app/src/main/java/com/simats/ASPIREBRIDGE/ui/dashboard/AvailabilityManagerFragment.kt`

- Updated to use typed `AvailabilityRequest` class

---

## Part 2: Professional UI Updates

### New Drawable Resources Created

**Circle Backgrounds (for icons)**:
- `ic_circle_green.xml` - Green circular background (#E8F5E9)
- `ic_circle_orange.xml` - Orange circular background (#FFF3E0)
- `ic_circle_blue.xml` - Blue circular background (#E3F2FD)
- `ic_circle_purple.xml` - Purple circular background (#F3E5F5)

**Card Backgrounds**:
- `bg_card_rounded.xml` - White card with 16dp rounded corners and subtle border
- `bg_status_verified.xml` - Green tinted card for verified status
- `bg_status_pending_card.xml` - Yellow/amber card for pending status
- `bg_input_field.xml` - Input field with rounded corners and gray border

**Button Backgrounds**:
- `bg_button_primary.xml` - Primary blue button
- `bg_button_green.xml` - Green button for positive actions

**Professional Icons**:
- `ic_verified_check.xml` - Green checkmark circle for verified status
- `ic_pending_warning.xml` - Orange warning icon for pending status
- `ic_clock.xml` - Clock icon for pending requests
- `ic_calendar.xml` - Calendar icon for sessions
- `ic_check.xml` - Checkmark icon for completed
- `ic_money.xml` - Money/rupee icon for earnings
- `ic_slots.xml` - Slots/availability icon
- `ic_add.xml` - Plus icon
- `ic_delete.xml` - Delete icon (red)
- `ic_person.xml` - Profile icon

**Bottom Navigation Icons**:
- `ic_nav_home.xml` - Home icon
- `ic_nav_slots.xml` - Slots icon
- `ic_nav_bookings.xml` - Bookings/calendar icon
- `ic_nav_earnings.xml` - Earnings/money icon
- `ic_nav_profile.xml` - Profile icon

### Updated Layouts

**fragment_achiever_overview.xml**:
- Professional header with brand color gradient
- Modern card-based stats with circular icon backgrounds
- Clean typography with proper sizing
- Improved empty states with icons and descriptions
- Consistent spacing and elevation

**fragment_availability_manager.xml**:
- Card-based form for adding slots
- Professional input fields with proper styling
- Green "Add Slot" button with icon
- Clean slots list header with count
- Empty state with professional design

**fragment_achiever_dashboard.xml**:
- Updated toolbar styling
- Consistent background color

**item_mentor_slot.xml**:
- Professional slot card with icon
- Separate day and time display
- Styled delete button

### Updated Styles

**themes.xml**:
- Added `ToolbarTitleStyle` for consistent toolbar typography

**colors.xml**:
- Added `green_light` (#DCFCE7)
- Added `yellow_light` (#FEFCE8)

**bottom_nav_achiever.xml**:
- Updated to use new professional vector icons

---

## Testing Steps

### Step 1: Build the App
// turbo
```
./gradlew clean assembleDebug
```

### Step 2: Verify Professional UI
1. Login as an achiever
2. Check Home screen has:
   - Blue header with welcome message
   - Verification status card with proper icon
   - 4 stats cards with circular icons
   - Empty states with centered icons and descriptions
3. Check Slots screen has:
   - Clean form card at top
   - Professional input fields
   - Green "Add Slot" button
   - Empty state or slot list with proper cards

### Step 3: Test Admin Approval Flow
1. Login as admin → Accept an achiever
2. Login as that achiever → Should see "Profile Verified" status
3. Click Slots tab → Should navigate without error

### Step 4: Test Slot Management
1. As verified achiever, go to Slots
2. Select a day and time
3. Click "Add Slot" → Should save successfully
4. Delete a slot → Should remove successfully

---

## Files Changed Summary

| Category | Files |
|----------|-------|
| **Kotlin** | AchieverOverviewFragment.kt, AchieverDashboardFragment.kt, AvailabilityManagerFragment.kt, MentorSlotsAdapter.kt, Models.kt, ApiService.kt |
| **Layouts** | fragment_achiever_overview.xml, fragment_availability_manager.xml, fragment_achiever_dashboard.xml, item_mentor_slot.xml |
| **Drawables** | 20+ new vector icons and backgrounds |
| **Resources** | colors.xml, themes.xml, bottom_nav_achiever.xml |

---

## Design Inspiration
Based on "Save Paws" app design:
- Clean header sections with brand colors
- White cards with rounded corners (16dp)
- Circular icon backgrounds with soft colors
- Professional vector icons
- Consistent spacing (16dp-20dp)
- Modern bottom navigation
