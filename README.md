# ReGrit

**ReGrit** is a personally customized version of [shub39/Grit](https://github.com/shub39/Grit), tailored to my own workflow and preferences.

## Upstream Source & Acknowledgements

This project is based on the open-source **[Grit](https://github.com/shub39/Grit)** app created by **Shubham Gorai ([shub39](https://github.com/shub39))**. Thank you to **shub39** for building and open-sourcing such a clean and practical todo list and habit tracker.

- Upstream Repository: https://github.com/shub39/Grit
- License: GNU General Public License v3.0 ([LICENSE](LICENSE))

## Differences from Upstream

- **Time of Day selector for habits:** Added *Anytime / Morning / Afternoon / Evening* options to the habit add/edit sheet, with the selected time of day displayed on the habit card.
- **Optional AI Task Scanner (BYOK — Disabled by Default):** Added an optional **AI** settings page (above *Look and Feel*) and a camera scan button in *Add Task* to extract tasks from handwritten or printed notes.
  - **Privacy & Control:** AI is **completely off by default** and has **no built-in API, tracking, or background data collection**. Nothing is ever sent unless you explicitly enable it and provide your own OpenAI-compatible Base URL, API key, and model (or local/self-hosted endpoint).
- **Branding & Package Name:** Renamed to **ReGrit** (`com.regrit.wtf`) with a custom white-on-crimson (`#741518`) launcher icon and a simplified Settings/About screen.

## Building

```bash
./gradlew :androidApp:assembleFossDebug
```