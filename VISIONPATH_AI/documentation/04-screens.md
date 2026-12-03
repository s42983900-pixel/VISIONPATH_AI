# Application screens

## Mobile (high-contrast, large text, TalkBack-friendly, everything spoken)
| # | Screen | File | Contents |
|---|---|---|---|
| 1 | Login | `LoginActivity` | Registration and authentication |
| 2 | Home | `MainActivity` | Voice assistant, navigation, scan, read text, emergency (press and hold), sign out |
| 3 | AI detection | `DetectionActivity` | Camera-based object recognition, spoken warnings, pause, read text |
| 4 | Navigation | `NavigationActivity` | Destination, spoken route instructions, arrow overlay, indoor "I reached this point" |
| 5 | Emergency contacts | `ContactsActivity` | Add or remove the people notified in an emergency |

Emergency button: **press and hold** so it cannot be triggered by accident (TalkBack: double-tap and hold).

## Web dashboard
Login - Dashboard overview - Users - Activity - Locations (with indoor map JSON) - AI detections - Emergency - System status.
Accessibility settings (theme, text size, line spacing, focus mode, patterns) are available on every page.
