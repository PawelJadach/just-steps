# App Review notes (HealthKit)

Paste into App Review Information → Notes:

```
juststeps is a simple step counter. There is no account and no cloud sync of health data.

Core Motion / pedometer counts today’s steps for the main UI and Home Screen widget.

Apple Health (HealthKit) is optional and READ-ONLY for step count. The user can tap
Settings (gear) → “Import steps from Health” to fill past calendar days (up to 365).
Unmet “today” stays driven by the pedometer (Health does not overwrite today).
Imported values replace (never add to) stored past-day totals. Data never leaves the device.

To verify Health import: grant Motion, open Settings → Import steps from Health → allow
Steps read access → confirm history/calendar show past days. Deny path shows an error message.

Privacy policy: https://just-steps-marketing.vercel.app/privacy/
Support: pawel.jadach.96@gmail.com
```

*(Round Timer had no HealthKit — these notes are juststeps-only.)*
