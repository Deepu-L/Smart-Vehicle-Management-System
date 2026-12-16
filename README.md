# FleetPulse — Smart Vehicle Management System

[![Java](https://img.shields.io/badge/Java-21%2B-0f172a?style=flat-square&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-2563eb?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8%2B-0b1324?style=flat-square&logo=mysql)](https://www.mysql.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-047857?style=flat-square)](LICENSE)

A full-stack **Smart Vehicle Management System** built with **Spring Boot**, **Thymeleaf**, **MySQL**, **HTML5**, **CSS3**, and **JavaScript**, featuring a dark-navy glassmorphism UI, subtle 3D depth, interactive detail modals, and complete CRUD operations.

---

## Features

- **Authentication & Account Security**: Spring Security login on a centered glassmorphism card, BCrypt password hashing, profile updates, and password change in Settings.
- **Interactive Dashboard**: Animated KPI cards (**Total**, **Available**, **Currently In Use**, **Maintenance Required**) that open filtered vehicle breakdown modals on click, an interactive SVG fleet composition chart, operational readiness bars, quick actions, and clickable recent trip/maintenance activity.
- **Vehicle Management**: Complete CRUD, live search by number/name/model/type, status filter, vehicle-type icons (**SUV**, **Sedan**, **Truck**, **Van**, **Bus**, **Electric**), and click-to-view detail modals with assigned drivers, trip history, maintenance logs, and direct edit access.
- **Driver Management**: Complete CRUD, search by name/phone/licence/vehicle, assignment filter (`Assigned` / `Unassigned`), vehicle assignment dropdown, and click-to-view driver profile modals with direct edit access.
- **Trip Management**: Schedule trips linking vehicles and drivers, inline status updates (`Pending`, `Ongoing`, `Completed`), automatic vehicle status synchronization (`Available` / `In Use`), and click-to-view trip detail modals with direct edit access.
- **Maintenance Management**: Track service schedules and costs, inline status updates (`Scheduled`, `In Progress`, `Completed`), automatic vehicle status synchronization (`Maintenance`), and click-to-view service detail modals with cumulative vehicle spend.
- **Reports & Exports**: Executive summary with clickable KPI breakdowns, per-vehicle usage & cost statistics, vehicle/fuel distributions, a **Print Report** view, and **Export CSV** download (`/reports/export/csv`).
- **Global Search & Alerts**: Topbar search across all modules and live fleet alert notifications.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Backend** | Java 21+, Spring Boot 3.3.5 (Web MVC, Data JPA, Security, Validation, Actuator) |
| **Templates & UI** | Thymeleaf, HTML5, CSS3 (Glassmorphism + Responsive Design), Vanilla JavaScript |
| **Database** | MySQL (with Hibernate `ddl-auto=update` + standalone `sql/schema.sql`) |
| **Build & CI** | Maven, JUnit 5 + MockMvc + H2 (tests), GitHub Actions CI |

---

## Project Structure

```text
Smart-Vehicle-Management-System/
├── .github/workflows/ci.yml
├── .vscode/
│   ├── launch.json
│   ├── settings.json
│   └── tasks.json
├── sql/
│   └── schema.sql
├── src/
│   ├── main/
│   │   ├── java/com/svms/
│   │   │   ├── config/        # SecurityConfig, DataInitializer, GlobalModelAttributes
│   │   │   ├── controller/    # MVC & JSON detail/export controllers
│   │   │   ├── dto/           # VehicleUsageStat
│   │   │   ├── entity/        # User, Vehicle, Driver, Trip, MaintenanceRecord + enums
│   │   │   ├── repository/    # Spring Data JPA repositories
│   │   │   └── service/       # Business logic & status synchronization
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/css/style.css
│   │       ├── static/js/app.js
│   │       └── templates/     # Thymeleaf pages & layout fragments
│   └── test/                  # Automated integration & MockMvc tests
├── .dockerignore
├── .env.example
├── .gitignore
├── CONTRIBUTING.md
├── Dockerfile
├── LICENSE
├── docker-compose.yml
├── docker-entrypoint.sh
├── pom.xml
├── render.yaml
└── README.md
```

---

## Prerequisites

1. **Java 21 or newer** (`java -version`)
2. **Apache Maven 3.8+** (`mvn -version`)
3. **MySQL Server** running locally on port `3306`

---

## Database & Environment Configuration

By default, [application.properties](src/main/resources/application.properties) uses sensible local defaults that can be overridden with environment variables (see [.env.example](.env.example)):

| Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8081` | HTTP server port |
| `DB_URL` | `jdbc:mysql://localhost:3306/svms_db?createDatabaseIfNotExist=true&...` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | *(empty)* | MySQL password |

Hibernate creates all tables automatically on startup and `DataInitializer` seeds realistic sample fleet data on first run. A manual SQL script is also provided at [sql/schema.sql](sql/schema.sql).

---

## Running Locally

1. Start MySQL (macOS Homebrew example):
   ```bash
   brew services start mysql
   ```
2. Run the test suite:
   ```bash
   mvn test
   ```
3. Start the application:
   - **VS Code / Antigravity IDE**: Open `SmartVehicleManagementApplication.java` and click **Run** above `main()`, or press **F5** (`Run FleetPulse (Spring Boot)`). Any duplicate instance on port `8081` is stopped automatically, logs stream in the Terminal, and `http://localhost:8081` opens in your browser once ready.
   - **Terminal**:
     ```bash
     mvn spring-boot:run
     ```
4. Open [http://localhost:8081](http://localhost:8081).

---

## Running with Docker

To run both **FleetPulse** and **MySQL 8** in containers:

```bash
docker compose up --build
```

Then open [http://localhost:8081](http://localhost:8081).

Or build the standalone application image with:

```bash
docker build -t fleetpulse:latest .
docker run -p 8081:8081 -e DB_URL="jdbc:mysql://host.docker.internal:3306/svms_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" fleetpulse:latest
```

---

## Deploying to Render

This repository is ready to deploy on **Render** as a Docker Web Service (including via [render.yaml](render.yaml)):

- Binds Render's dynamic `PORT` environment variable automatically (`server.port=${PORT:${SERVER_PORT:8081}}`) with `server.forward-headers-strategy=framework` for HTTPS proxy redirects.
- Tuned JVM memory limits (`-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC`) to fit comfortably inside Render's 512 MB Free Tier.
- **Database options on Render**:
  - **Zero-config demo**: Deploy with no DB variables set — `docker-entrypoint.sh` automatically runs H2 in MySQL compatibility mode (`/tmp/svms_db`) and seeds sample data.
  - **Render PostgreSQL**: Attach a Render PostgreSQL database (`DATABASE_URL`) and `docker-entrypoint.sh` automatically configures `org.postgresql.Driver` and `PostgreSQLDialect`.
  - **External MySQL**: Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in Render Environment Variables.

---

## Demo Login Credentials

| Role | Username | Password |
| --- | --- | --- |
| **Administrator** | `admin` | `admin123` |
| **Fleet Manager** | `manager` | `manager123` |

---

## License

This project is licensed under the [MIT License](LICENSE).
