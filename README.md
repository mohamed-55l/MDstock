<div align="center">

<img src="src/main/resources/com/gestionmedicale/images/logo.png" alt="MDstock logo" width="300">

# MDstock

**Medication and medical supply stock management for hospitals.**

An offline desktop application to track medications and medical supplies, stock movements, shortages and expiry dates, with PDF and Excel reporting.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-1F6FEB)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?logo=apachemaven&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-local-003B57?logo=sqlite&logoColor=white)
![Platform](https://img.shields.io/badge/platform-Windows-0078D6?logo=windows&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-green)

[**⬇ Download the latest release**](https://github.com/mohamed-55l/MDstock/releases/latest)

<img src="docs/screenshots/02-dashboard.png" alt="MDstock dashboard" width="860">

</div>

---

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech stack & architecture](#tech-stack--architecture)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Data & security](#data--security)
- [Related projects](#related-projects)
- [Author](#author)
- [License](#license)

## Overview

MDstock was built during a hospital internship to manage the stock of medications and medical supplies (catheters, syringes, masks, infusion sets…). It replaces manual inventory sheets with a desktop tool that tracks every stock movement, flags shortages and expiring products, and produces ready-to-print reports.

Everything runs **locally**: data is stored in an embedded SQLite database, with no server and no internet connection required.

> The user interface is in French, as it was designed for a French-speaking hospital staff.

## Features

| Module | Description |
| --- | --- |
| 🔐 **Authentication & roles** | SHA-256 hashed passwords and three roles: `ADMIN`, `MAGASINIER` (storekeeper) and `CONSULTATION` (read-only). |
| 📊 **Dashboard** | KPI cards (items, total stock, shortages, low stock, expired, expiring soon), top items by quantity, category breakdown, latest movements. |
| 🔔 **Alerts** | Dedicated views for out-of-stock, low-stock, expired and soon-to-expire (30 days) products. |
| 💊 **Medications & supplies** | Reference, category, brand, quantity, minimum threshold, unit price, expiry date, location, barcode and photo; color-coded stock status and instant search. |
| 📥 **Stock entries** | Incoming stock by supplier with date filters and automatic, transactional stock update. |
| 📤 **Stock exits** | Outgoing stock by hospital department; exits above the available quantity are blocked. |
| 🏷️ **Reference data** | Full CRUD for categories, suppliers and hospital departments. |
| 📄 **Reports** | Full inventory, entry/exit history by period, out-of-stock and expired products, exported to **PDF** (iText) and **Excel** (Apache POI). |
| 💾 **Backup & restore** | Back up and restore the `medical.db` database from the interface. |
| ⚙️ **Settings** | Facility name, currency and user management. |

## Screenshots

| Login | Alerts |
| :---: | :---: |
| <img src="docs/screenshots/01-login.png" width="420"> | <img src="docs/screenshots/03-alerts.png" width="420"> |
| **Medications** | **Stock entries** |
| <img src="docs/screenshots/04-medications.png" width="420"> | <img src="docs/screenshots/05-stock-entries.png" width="420"> |
| **Stock exits** | **Categories** |
| <img src="docs/screenshots/06-stock-exits.png" width="420"> | <img src="docs/screenshots/07-categories.png" width="420"> |
| **Hospital departments** | **Reports & exports** |
| <img src="docs/screenshots/08-services.png" width="420"> | <img src="docs/screenshots/09-reports.png" width="420"> |
| **Backup & restore** | |
| <img src="docs/screenshots/10-backup.png" width="420"> | |

## Tech stack & architecture

The application follows an **MVC architecture with the DAO pattern**:

```text
FXML views + CSS ──▶ Controllers ──▶ Services (business rules) ──▶ DAO ──▶ SQLite (medical.db)
                                                   │
                                                   └──▶ Utils (export PDF/Excel, alerts, validation)
```

- **Language:** Java 21
- **UI:** JavaFX 21 (FXML + custom CSS design system), ControlsFX
- **Database:** SQLite via `sqlite-jdbc`
- **Reporting:** iText 5 (PDF), Apache POI (Excel)
- **Build:** Maven, fat JAR with `maven-shade-plugin`, Windows executable with `jpackage`

## Getting started

### Install the app

Download the Windows build from the [Releases page](https://github.com/mohamed-55l/MDstock/releases), extract it and run `GestionMedicale.exe`. The Java runtime is bundled: nothing else is needed.

### Build from source

**Requirements:** JDK 21+ and Apache Maven 3.8+.

```bash
git clone https://github.com/mohamed-55l/MDstock.git
cd MDstock
mvn clean package
java -jar target/GestionMedicale-1.0.0.jar
```

You can also open the project in IntelliJ IDEA and run `com.gestionmedicale.Launcher`.

**Create a standalone Windows executable** (bundles its own Java runtime):

```bash
jpackage --type app-image --input target --main-jar GestionMedicale-1.0.0.jar --main-class com.gestionmedicale.Launcher --name GestionMedicale --icon src/main/resources/com/gestionmedicale/images/logo.ico --dest dist
```

## Project structure

```text
MDstock/
├── pom.xml
├── src/main/java/com/gestionmedicale/
│   ├── Launcher.java            # Fat-JAR entry point
│   ├── MainApp.java             # JavaFX application
│   ├── controller/              # FXML controllers (dashboard, stock, reports…)
│   ├── service/                 # Business logic (authentication, stock rules)
│   ├── dao/                     # Data access objects (prepared SQL statements)
│   ├── model/                   # Domain models
│   ├── database/                # SQLite connection and schema
│   └── utils/                   # Export, alerts, dates, validation, session
├── src/main/resources/com/gestionmedicale/
│   ├── fxml/                    # Views
│   ├── css/                     # Styles
│   └── images/                  # Logo and icon
└── docs/screenshots/            # Images used in this README
```

## Data & security

- The `medical.db` database is created next to the application on first launch and is **never** stored in the repository (`.gitignore` excludes all `*.db` files).
- Default administrator account: **`admin@medical.com` / `123`**. Change it before any real use.
- Passwords are stored as SHA-256 hashes.

## Related projects

This application is part of a suite built during the same hospital internship:

- **[MDcare](https://github.com/mohamed-55l/MDcare)**: patient intake and care workflows.
- **[MDlab](https://github.com/mohamed-55l/MDlab)**: medical laboratory information system.

## Author

**Mohamed Daoudi**, built during a hospital internship.

[![GitHub](https://img.shields.io/badge/GitHub-mohamed--55l-181717?logo=github)](https://github.com/mohamed-55l)

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for details.
