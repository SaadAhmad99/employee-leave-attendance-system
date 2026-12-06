# ELAMS Deployment and Database Backup Guide

## 1. Project Overview

Employee Leave and Attendance Management System (ELAMS) is a
web-based application developed using:

- Java 17
- Spring Boot
- Maven
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL

## 2. System Requirements

- Windows 10/11 or a compatible operating system
- Java Development Kit 17
- MySQL Server
- Maven Wrapper included with the project
- A web browser

## 3. Database Configuration

The application uses the MySQL database:

employee_leave_attendance

The application obtains credentials from environment variables:

- DB_USERNAME
- DB_PASSWORD
- ADMIN_USERNAME
- ADMIN_PASSWORD

Do not put real passwords in source files or upload them to GitHub.

The database schema and sample data are provided separately in
the database directory.

## 4. Starting the Application on Windows

1. Start the MySQL service.
2. Open PowerShell in the project root directory.
3. Confirm that the required environment variables are configured.
4. Run:

   .\mvnw.cmd spring-boot:run

5. Open the following address in a browser:

   http://localhost:8080

The application is deployed locally for demonstration. It is not
a cloud-hosted production deployment.

## 5. Creating a Database Backup

A PowerShell backup script is included:

   deployment\backup-database.ps1

Run it from the project root:

   .\deployment\backup-database.ps1

The script prompts for the MySQL password and creates a timestamped
SQL backup inside:

   database\backups\

The backup directory is excluded from Git because database backups
may contain personal records and password hashes.

## 6. Restoring a Database Backup

Restore into a separate test database first. Do not overwrite the
production or original database during a test restoration.

Example:

1. Create a separate empty database in MySQL:

   CREATE DATABASE employee_leave_attendance_restore_test;

2. Open the MySQL command-line client with that database selected:

   mysql --user=YOUR_DB_USERNAME --password --database=employee_leave_attendance_restore_test

3. At the mysql> prompt, execute the source command using the
   actual backup file path:

   source C:/path/to/your/elams_backup.sql

4. Check the restored tables:

   SHOW TABLES;

5. Compare row counts between the original and restored databases.

6. Exit the client:

   exit;

The restoration procedure was tested using a separate test database.

## 7. Security and Backup Recommendations

- Never commit database backups to a public repository.
- Never commit passwords or private environment files.
- Keep backups in a secure location.
- Restrict access to backup files.
- Verify backups by restoring them into a separate test database.
- Keep at least one backup copy outside the project directory.

## 8. Release Information

Release version: 1.0.0

Release tag: v1.0.0

Refer to RELEASE_NOTES.md in the project root for release details.

## 9. Current Deployment Limitations

- Deployment is local rather than cloud-hosted.
- Attendance is recorded manually by HR/Admin.
- Payroll functionality provides summaries and does not process
  actual salary payments.
- Public holiday calendar integration is not included.
