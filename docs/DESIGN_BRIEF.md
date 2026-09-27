# Design Brief: Habit App v1

Use this brief with Claude Design. Part 1 is a prompt you can paste as it is. Part 2 has the full details.

---

## Part 1: Prompt to paste

> Design a mobile app for Android and iOS, built with Compose Multiplatform using one shared UI for both platforms.
>
> **The app:** a habit app for small friend groups. You and 3–8 friends pick daily habits, check in every day, and see who in the group checked in today. The core feeling is friendly accountability: motivating, never guilt-inducing.
>
> **Languages:** English and Arabic. Every screen must work in both LTR and RTL. Show each key screen in both languages.
>
> **Screens (v1):** Welcome, Sign up, Log in, Today (my habits), Create/Edit habit, Group, Invite/Join group, Profile & settings (including Delete account).
>
> **Please deliver:**
> 1. The user flow from first open to first check-in, and from creating a group to a friend joining
> 2. Low-fidelity wireframes of all screens
> 3. A small design system: colors for light and dark mode, fonts for English and Arabic, spacing, corner radius, and components (buttons, text fields, habit card, check-in button, streak badge, member avatar row, empty states, error states)
> 4. High-fidelity screens in English and Arabic, light and dark mode
>
> **Style:** clean, calm, friendly, with one strong accent color. Big, satisfying tap targets for check-ins. Use Material 3 as the base, but don't make it look like a default Material app.
>
> Details are below.

---

## Part 2: Details

### The product in one sentence

A daily habit tracker for **small friend groups**: everyone sees who checked in today, so friends keep each other going.

### Who it's for

- Young adults (18–35) who want to build a habit with friends: exercise, reading, prayer times, drinking water, studying
- They use WhatsApp groups for this today, which is messy and easy to ignore
- They use the app for 10–30 seconds a day, so **checking in must take one tap**

### Platforms and technical limits

- **One shared UI** for Android and iOS (Compose Multiplatform), so the design shouldn't depend on platform-only components
- Based on **Material 3**, with our own colors, fonts and shapes on top
- Screen size: design at 390 × 844, and check a small phone at 360 × 640
- **Light and dark mode**
- Home-screen widgets are **not** in v1

### Languages and RTL

- **English (LTR) and Arabic (RTL)** from day one
- In RTL the whole layout mirrors: navigation, back arrows, progress bars and swipe directions
- **Don't mirror:** numbers, streak counts, clock times and media controls
- **Fonts:** choose a pair that fits well together, one Latin and one Arabic, for example Inter with IBM Plex Sans Arabic, or a single family that covers both
- Arabic text is usually **longer and taller**, so buttons and cards must fit longer text without breaking
- Show dates in the user's language

### Screens (v1)

| # | Screen | What's on it | States to design |
|---|---|---|---|
| 1 | **Welcome** | App name, a short value message, "Sign up" and "Log in" buttons, language switch | — |
| 2 | **Sign up** | Name, email, password, "Create account" | Loading, email already used, weak password, no internet |
| 3 | **Log in** | Email, password, "Log in", "Forgot password?" (can be a placeholder in v1) | Loading, wrong password, no internet |
| 4 | **Today (home)** | Today's date, the list of my habits with a check-in button each, current streak per habit, a small summary like "3 of 4 done today" | **Empty** (no habits yet), all done (celebration), some done, loading, error |
| 5 | **Create / Edit habit** | Name, icon or emoji, color, reminder time, which group it belongs to (optional), delete habit (edit only) | Validation: empty name, name too long (max 50 characters) |
| 6 | **Group** | Group name, members with a done/not-done status for today, each member's streak, a group streak ("everyone checked in 5 days in a row") | Empty group (only me), loading, error |
| 7 | **Invite / Join group** | Create group: name, then show an invite code and a share button. Join: enter a code | Invalid code, group full (max 8 members) |
| 8 | **Profile & settings** | Name, email, language, dark/light/system theme, reminder settings, log out, **Delete account** | A delete-account confirmation dialog |

**Navigation:** a bottom bar with 3 tabs: **Today**, **Groups** and **Profile**.

### Main flows

1. **First use:** open the app → Welcome → Sign up → Today (empty) → Create habit → back to Today → first check-in → celebration
2. **Start a group:** Groups tab → Create group → share the invite code (WhatsApp and similar apps)
3. **Join a group:** receive a code → Groups → Join → enter the code → Group screen
4. **Daily use:** a reminder notification → open the app → Today → one tap to check in → see friends in the Group screen

### Components needed

- Primary, secondary and text **buttons**
- **Text field** with label, error and password show/hide
- **Habit card:** icon, name, streak, check-in button
- **Check-in button:** the most important element. Needs *not done*, *done* (with a satisfying animation) and *loading* states
- **Streak badge:** 🔥 plus a number
- **Member row:** avatar (photo or initials), name, today's status
- **Empty state** (illustration or icon + a short message + an action)
- **Error banner / snackbar**
- **Dialog** (confirmation)
- **Bottom navigation bar**

### Design system to deliver

- **Colors:** one primary accent, neutrals, success, warning and error, in light and dark mode, with enough contrast (WCAG AA)
- **Fonts:** a type scale (display, title, body, label) for both English and Arabic
- **Spacing:** a 4 or 8 pt grid
- **Shapes:** corner radius for cards, buttons and dialogs
- **Icons:** one icon style, with a note on which icons mirror in RTL
- Name the tokens so they map to Compose, for example `colorScheme.primary`, `typography.titleLarge` and `spacing.md`

### Tone of voice

- Friendly and short: "Nice! 5 days in a row 🔥" rather than "Streak updated successfully."
- A missed day is **never** shaming: "New day, fresh start" rather than "You broke your streak."

### Not in v1 (don't design yet)

- Photo check-ins, chat, leaderboards, widgets, Google/Apple login, weekday schedules, paid features

### Accessibility

- Tap targets at least 48 × 48 dp
- The app still works with a larger system font size
- Never use color alone to show done / not done: add an icon or text too
