# EduVault

A university platform for managing and sharing academic resources.

> Work in progress. Being migrated from Flask to Java.

## Features
- Student registration with email verification
- Sign in and sign out
- Role-based access: student, instructor, department dean, college admin, system admin
- Management of colleges, departments, programs, courses, terms and offerings

**Planned:** resource library, file versions, submissions and review, bookmarks, dashboards, JavaFX admin app.

## Tech stack
Java 17, Jakarta Servlets, JSP, JDBC, MySQL, Apache Tomcat 10.1, Maven, Tailwind CSS

## Setup

**Requirements:** JDK 17+, Maven, MySQL 8 or newer, Tomcat 10.1

1. Create the database (as a MySQL admin):
   ```sql
   CREATE DATABASE eduvault CHARACTER SET utf8mb4;
   CREATE USER 'eduvault'@'localhost' IDENTIFIED BY 'your-password';
   GRANT ALL PRIVILEGES ON eduvault.* TO 'eduvault'@'localhost';
   ```
2. Run these files from `db/`, in order (Windows Command Prompt):
   ```bat
   mysql -u eduvault -p eduvault < db\schema.sql
   mysql -u eduvault -p eduvault < db\002_email_verification.sql
   mysql -u eduvault -p eduvault < db\003_seed.sql
   mysql -u eduvault -p eduvault < db\004_offerings.sql
   mysql -u eduvault -p eduvault < db\005_seed_courses.sql
   mysql -u eduvault -p eduvault < db\006_academic_structure_updates.sql
   mysql -u eduvault -p eduvault < db\007_seed_se_courses.sql
   mysql -u eduvault -p eduvault < db\008_materials.sql
   mysql -u eduvault -p eduvault < db\009_seed_materials.sql
   ```
   Optional material storage settings (Tomcat JVM properties or environment variables): `eduvault.upload.dir` / `EDUVAULT_UPLOAD_DIR` (defaults to `~/eduvault-data/materials`, outside webapps) and `eduvault.upload.maxBytes` / `EDUVAULT_MAX_UPLOAD_BYTES` (defaults to 25 MB).
3. Set environment variables for Tomcat, for example in `bin/setenv.bat`:

   | Variable | Purpose |
   |---|---|
   | `DB_PASSWORD` | Database password (required) |
   | `DB_URL`, `DB_USER` | Override the database defaults |
   | `SMTP_USER`, `SMTP_PASSWORD` | Email account for verification links |
   | `SMTP_HOST`, `SMTP_PORT` | Default to Gmail on port 587 |
   | `APP_URL` | Base address used in email links |

   Without `SMTP_USER`, verification links are written to the Tomcat log.

4. Build and deploy:
   ```bat
   mvn clean package
   ```
   Copy `target/eduvault.war` into Tomcat's `webapps` folder and start Tomcat. On Windows, `deploy.bat` does both (edit the Tomcat path inside it first).

5. Open http://localhost:8080/eduvault/register

## First system admin
Register and verify an account, put its email in `db/make_first_admin.sql`, then run that file.

**Do not commit your edited email or any passwords.**