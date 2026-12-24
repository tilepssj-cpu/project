# AI Use Log

**Tool:** Claude Code, model Claude Opus 5.6 (Anthropic).

**How it was used:** the AI planned the app, wrote the code, the tests and the documents, and ran them. The requirements and decisions came from the prompts below. All work was done on one day, 24 December 2026, so the commits have only this date.

**Reference (APA):** Anthropic. (2026). *Claude Opus 5.6* [Large language model]. https://claude.ai/code

The prompts were written in Russian and are translated here.

## 1. Plan

- **Date:** 2026-12-24
- **Purpose:** topic, tables, encrypted columns, list of screens
- **Prompt:** "Help me make a Java capstone. Write the code from scratch, do not copy other projects. Start with a one-page plan: tables and columns, which columns are encrypted, the list of screens. Wait for my OK." Later: "Take another idea."
- **Kept:** the vet clinic topic, three related tables, four encrypted columns.
- **Changed:** the first idea, Gym Membership, was replaced because it was an example from the brief.
- **Check:** the plan was compared with the brief.

## 2. Project, database and security

- **Purpose:** Maven project, SQLite tables, PBKDF2, AES-GCM, lockout
- **Prompt (summary):** Java 25, JavaFX 25, SQLite through JDBC, Maven wrapper, groupId `kg.ecla`; password from 8 characters, PBKDF2 with salt, one general error message, a 30 second lockout after 5 mistakes, logout clears the data and the key; only `PreparedStatement`.
- **Kept:** the structure of `PasswordUtil` and `Crypto` follows the brief.
- **Changed:** see mistakes 1, 2 and 3.
- **Check:** unit tests for hashing, encryption, login and lockout. One test reads the raw database file and looks for private text in it.

## 3. Screens, report and backup

- **Purpose:** FXML screens, controllers, form checks, backup and restore
- **Prompt (summary):** full CRUD, delete confirmation, search, input checks, a report, backup and restore through `FileChooser`, a modern design. "Everything in English."
- **Changed:** see mistakes 4 and 5. The brief shows `"backup to " + path`, which builds SQL from text. `VACUUM INTO ?` is used instead, because it accepts a parameter.
- **Check:** `UiTour` clicks through the real app and takes a picture of every screen. The pictures were looked at one by one.

## 4. Installer, documents and screencast

- **Purpose:** jpackage script, GitHub Actions, README, user guide, slides, screen recording
- **Prompt (summary):** "Build the .exe on a GitHub server, it does not open on my computer. Make the video and give the text for the voice."
- **Check:** GitHub Actions installs the .exe on a clean Windows machine, checks the shortcuts and starts the app with no Java on the PATH.

## Mistakes the AI made

1. **Search that did not work with Cyrillic.** The plan said that names are searched in SQL. The built-in `lower()` of SQLite only knows Latin letters, so "МУРКА" would not find "Мурка". Fixed with our own SQL function `lower_any` in `Database`, and tests with Cyrillic names.
2. **Code before reading the brief.** The AI started to write the project before it had the PDF. The first version had Russian messages, another data folder and other class names. After reading the brief it was rewritten to follow section 4.
3. **An unsafe delete command.** While moving folders, the AI wrote `rmdir $P/{...}`. If the variable `P` were empty, the command would point at folders in the root of the disk. A safety check blocked it, and it was not run. The folders were left alone.
4. **An empty status filter.** After Reset, the filter on the Visits page showed nothing instead of "Any status". All unit tests passed; the mistake was visible only on a screenshot. The first fix, a custom cell in `VisitsController`, was committed after a check that did not look at the picture, and the filter was then always empty. The second fix put the prompt text back next to the cell, and new pictures show "Any status" before and after Reset.
5. **A wrong test helper.** `UiTour` searched for `".button, .toggle-button"`, but JavaFX does not support a comma in `lookupAll`. The tour stopped on the first click. Now it makes two searches.
