# ELAMS Release Notes

## Version 1.0.0

### Project
Employee Leave and Attendance Management System (ELAMS)

### Technology
- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL
- Maven

### Features
- Employee record management
- HR/Admin and Employee roles
- Secure login and role-based access
- Manual attendance recording
- Attendance status tracking
- Leave request submission and approval/rejection
- Leave balance management
- Payroll summary management
- HR reports
- Input validation and exception handling
- Application logging

### Testing
The project includes automated service-level tests and application context tests.
Final test totals are recorded from the release verification run.

### Deployment
Local deployment using Spring Boot and MySQL.
Default application address: http://localhost:8080

### Known limitations
- No public cloud deployment.
- Payroll is a summary feature, not an actual payment system.
- Attendance is recorded manually by HR/Admin.
- Public holiday calendar integration is not included.

### Configuration
Database and initial administrator credentials are supplied through environment variables.
See README.md for setup instructions.
