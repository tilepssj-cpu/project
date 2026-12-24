# Vet Clinic

A desktop app for the reception desk of a small animal clinic. It keeps owners, their pets and every visit to the vet. Private fields are encrypted, and the data stays on your computer.

Capstone project for the Java Programming Language course, E|C LA, Fall 2026.
Author: **Zhanyshbekov Tillebaldy**

![Visits](docs/images/visits.png)

- **Download:** [VetClinic-1.0.0.exe](https://github.com/tilepssj-cpu/project/releases/tag/v1.0.0) for Windows 10 and 11, no Java needed
- **User guide:** [docs/user-guide.pdf](docs/user-guide.pdf)
- **Screencast** (about 8 minutes, in Russian): https://youtu.be/aH3CdBNOcfo
- **AI use log:** [AI_LOG.md](AI_LOG.md)

## Features

- First-run account, login, one general message for a wrong name or password, a 30 second lockout after 5 mistakes in a row
- Owners, pets and visits: add, edit, delete with a confirmation, search in Latin and Cyrillic
- Visits list that joins three tables, with filters by text, status and dates
- Dashboard and a report of income by species for any period
- Phone, address, diagnosis and treatment encrypted with AES-GCM
- Backup to a file and restore from it

| | |
| --- | --- |
| ![Login](docs/images/login.png) | ![Owners](docs/images/owners.png) |
| ![Report](docs/images/report.png) | ![Dashboard](docs/images/dashboard.png) |

## Run from source

You need JDK 25. Maven is downloaded by the wrapper.

```
mvnw.cmd javafx:run      on Windows
./mvnw javafx:run        on Linux and macOS
```

Run the tests with `mvnw.cmd test`.

The database is created on the first run in `C:\Users\<name>\.vetclinic\vetclinic.db`.

## Build the installer

On Windows, with JDK 25 (`JAVA_HOME` must be set) and [WiX Toolset 3.14](https://github.com/wixtoolset/wix3/releases):

```
powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1
```

The result is `dist\VetClinic-1.0.0.exe`. GitHub Actions runs the same script on every push, then installs the app on a clean Windows machine and starts it with no Java on the PATH ([check-installer.ps1](packaging/check-installer.ps1)).

## Tables

`owners` 1 → many `pets` 1 → many `visits`. Deleting an owner also deletes their pets and visits (`ON DELETE CASCADE`).

| Table | Columns (🔒 = encrypted) |
| --- | --- |
| `app_user` | id, username, password_hash (`salt:hash`), key_salt, failed_attempts, locked_until, created_at |
| `owners` | id, full_name, phone 🔒, address 🔒, created_at |
| `pets` | id, owner_id → owners, name, species, breed, birth_date |
| `visits` | id, pet_id → pets, visit_date, reason, diagnosis 🔒, treatment 🔒, cost, status |

## How the data is protected

- **Password.** PBKDF2 with HMAC-SHA256, 600,000 rounds and a random salt. Only the hash is stored.
- **Key.** A second PBKDF2 run with a different salt gives the AES key at login. It lives in memory only, and logout overwrites it with zeros.
- **Values.** AES-GCM with a new random IV for every value. A changed or damaged value is detected.
- **SQL.** Every statement is a `PreparedStatement`, and every value goes through a `?`.

A forgotten password cannot be recovered. A backup protects against a broken computer, not against a lost password.

## Code structure

```
src/main/java/kg/ecla/vetclinic/
├── App, Launcher     start-up and switching between login and the main window
├── Session           what exists only while the user is logged in
├── controller/       one controller per screen or form
├── model/            Owner, Pet, Visit and the Validator
├── db/               Database, DAO classes (all SQL is here), BackupService
└── security/         PasswordUtil (PBKDF2), Crypto (AES-GCM), AuthService (login rules)
src/main/resources/kg/ecla/vetclinic/    FXML screens, app.css, icon
```
