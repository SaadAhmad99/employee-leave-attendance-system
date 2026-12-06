
# Employee Leave and Attendance Management System (ELAMS)

## 1. Project Overview

The Employee Leave and Attendance Management System (ELAMS) is a web-based application developed using Java and Spring Boot.

It helps an organization manage employee records, attendance, leave requests, leave balances, payroll summaries, and HR reports.

The system provides two user roles:

- **HR/Admin:** Manages employees, attendance, leave types, leave requests, leave balances, payroll summaries, and HR reports.
- **Employee:** Views personal attendance and leave balances and submits leave requests.

## 2. Technologies Used

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL
- Maven
- HTML

## 3. Main Features

- Employee record management
- Employee login account creation
- Role-based authentication and authorization
- Manual attendance recording and updating
- Leave type management
- Leave request submission and approval/rejection
- Leave balance management
- Monthly payroll summaries
- HR reports
- Input validation and exception handling
- Application logging
- Role-specific navigation and responsive HR dashboard interface
- Prevention of overlapping pending/approved leave requests

## 4. Requirements

Before running the project, install:

- Java Development Kit (JDK) 17
- MySQL Server
- MySQL Workbench (optional, for database management)
- Git (optional)

## 5. Database Setup

1. Start the MySQL server.
2. Open MySQL Workbench or another MySQL client.
3. Create the project database:

```sql
CREATE DATABASE employee_leave_attendance;
```

4. Configure the database username and password using the environment variables described below.

The application uses Hibernate's `update` setting to create or update database tables automatically when it starts.

## 6. Environment Variables

The application requires the following environment variables:

| Variable | Purpose |
|---|---|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| ADMIN_USERNAME | Initial HR/Admin username |
| ADMIN_PASSWORD | Initial HR/Admin password |

For Windows PowerShell, set them before starting the application:

```powershell
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
$env:ADMIN_USERNAME="your_admin_username"
$env:ADMIN_PASSWORD="your_admin_password"
```

Replace the example values with your own credentials.

Do not share or commit real passwords.

## 7. Running the Application

1. Open the project folder in Visual Studio Code or another Java IDE.
2. Open the terminal in the project root.
3. Set the required environment variables.
4. Start the application using the Maven wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

5. Wait for Spring Boot to finish starting.

Open the application in your browser:

```text
http://localhost:8080
```

## 8. Initial HR/Admin Account

The application initializes an HR/Admin account using the configured `ADMIN_USERNAME` and `ADMIN_PASSWORD` environment variables when no user account exists.

Use the configured credentials to sign in.

Passwords are stored using BCrypt password hashing.

## 9. Project Structure

```text
employee-leave-attendance/
|
|-- src/
|   |-- main/
|   |   |-- java/com/elams/employeeleaveattendance/
|   |   |   |-- config/
|   |   |   |-- controller/
|   |   |   |-- dto/
|   |   |   |-- entity/
|   |   |   |-- exception/
|   |   |   |-- repository/
|   |   |   |-- service/
|   |   |
|   |   |-- resources/
|   |       |-- static/
|   |       |-- templates/
|   |       |-- application.properties
|   |
|   |-- test/
|
|-- .gitignore
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- README.md
```

## 10. Leave Management Rules

The project uses the following leave policy assumptions:

- Monday to Friday are considered working days.
- Saturdays and Sundays are excluded from leave-day calculations.
- Public holidays are not included in the current calculation.
- Only full-day leave requests are supported.
- Leave balance is checked when a request is submitted and approved.
- Leave balance is deducted only after approval.

## 11. Scope Limitations

The current project provides payroll summaries and does not perform actual salary payments.

The system does not currently include biometric attendance, face recognition, or a mobile application. The interface is designed for desktop and mobile browser use; it is not a native mobile application.

## 12. Project Purpose

This project was developed as part of the Software Construction and Development course to apply software engineering concepts, layered architecture, database management, authentication, validation, and maintainable application development.


## Automated testing

Run the automated test suite from the project root with `./mvnw test` (macOS/Linux) or `.\mvnw.cmd test` (Windows PowerShell). See [TESTING_GUIDE.md](TESTING_GUIDE.md) for the added unit-test coverage and report location.
