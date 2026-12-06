# ELAMS Automated Testing Guide

## Run the automated tests

Requirements: JDK 17 and an internet connection the first time Maven Wrapper downloads Maven/dependencies.

From the project root (the folder containing `pom.xml`):

**Windows PowerShell**

```powershell
.\mvnw.cmd clean test
```

**macOS / Linux**

```bash
./mvnw clean test
```

The test command compiles the project and runs the existing Spring application context test plus the new service unit tests.

## Added unit-test coverage

- `AttendanceServiceTest`: successful recording, duplicate prevention, future-date rejection, inactive employee rejection.
- `LeaveRequestServiceTest`: weekday calculation, pending status, reason trimming, invalid date rejection, overlap prevention, insufficient balance rejection, approval deduction, rejection without deduction, and reviewer-role restriction.
- `PayrollSummaryServiceTest`: net salary calculation, invalid month rejection, deductions validation, and duplicate monthly summary prevention.
- `UserAccountServiceTest`: username normalization, password encoding, short-password rejection, and duplicate-username rejection.

These tests use mocked repositories to test service/business logic without modifying the user's MySQL database.

## View the test report

After running the command, open:

`target/surefire-reports/`

The text report files show the number of tests, failures, errors, and skipped tests.

## Important scope note

These are service-level unit tests, not complete end-to-end tests. Browser workflows, real MySQL persistence, controller validation, and full Spring Security route access should still be covered by integration/system tests and the manual test evidence recorded for the project.
