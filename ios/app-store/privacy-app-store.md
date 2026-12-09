# App Privacy — App Store Connect

Adapted from Round Timer’s privacy questionnaire. juststeps adds on-device HealthKit (read-only) and Core Motion; neither is transmitted off-device.

## Data collection
**None** for privacy labels. The app does not collect data that leaves the device to the developer.

## Linked / tracking
- Data linked to you: **None**
- Data used to track you: **None** (`NSPrivacyTracking` = false)

## On-device processing (not “collected”)
- Steps, daily goal, history, Health-import flag → UserDefaults / App Group
- Optional Apple Health step totals: **read-only**, stay on iPhone
- Pedometer (Core Motion): today’s count on device only

## Required-reason API
| API | Code | Purpose |
| --- | --- | --- |
| User Defaults | CA92.1 | Persist goal, history, widget mirror |

## Third-party SDKs
None.

## Encryption
`ITSAppUsesNonExemptEncryption` = false.

## Permissions
| Permission | Purpose |
| --- | --- |
| Motion / pedometer | Today’s step count (app + widget) |
| HealthKit read (steps) | Optional past-day history import |

No HealthKit write. No tracking, ads, or analytics.
