# juststeps — privacy notes (English)

For the Play Console listing. Hosted privacy policy (domain pattern from Round Timer): https://just-steps-marketing.vercel.app/privacy/ — use the live URL after you deploy `site/`. Support: pawel.jadach.96@gmail.com.

## What the app does with data

juststeps does not create an account and does not send steps, goals, or history to a server. There is no analytics SDK and no advertising SDK.

These things stay on the phone:

- Today’s steps and local day history
- Daily goal and goal streak
- Optionally imported Health Connect step days (read-only)

Permissions:

- Activity recognition for the on-device step sensor
- Health Connect read steps / history for optional import
- Boot completed so the widget can refresh after reboot

The app never writes to Health Connect. See also `docs/store/android-data-safety.md` for Data safety form answers.
