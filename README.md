# Gig Co-Pilot (Phase 1)

Android app that reads order popups from Swiggy, LoadShare, and Rapido (via AccessibilityService), computes net ₹/km, and shows a small overlay badge. It logs parsed offers to local Room DB.

## What Phase 1 includes
- Accessibility listener for target delivery apps
- Heuristic parser (payout + distance) with sanity checks
- Overlay badge (green/yellow/red by ₹/km)
- Location capture at log time
- Room logging (`order_logs`)
- Main screen to enable Accessibility / Overlay / Location

## Setup
1. Open this folder in Android Studio.
2. Confirm package names on your device:
   ```bash
   adb shell pm list packages | grep -iE "swiggy|loadshare|rapido"
   ```
   Update `AndroidManifest.xml` (`android:packageNames`) and `Constants.kt` if needed.
3. Build and install on your phone.
4. Open Gig Co-Pilot and grant:
   - Accessibility Service
   - Overlay permission
   - Location permission

## Debugging
- Filter Logcat by tag: `GigCopilot`
- The service dumps node text (throttled) to help refine parsing.
- After you identify stable view IDs, upgrade `OrderParser` to read by view ID.

## Notes
- This is a passive assistant: it does **not** tap/accept/decline in delivery apps.
- Parsing is heuristic in Phase 1; real UI dumps from your device will improve accuracy.
