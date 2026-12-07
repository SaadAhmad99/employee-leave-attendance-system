
# Integration Testing Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  
**Status:** Completed  

## 1. Overview

Integration testing was performed to verify interactions between
application services, JPA repositories, and the MySQL database.

Seven automated integration tests were executed using real
application components without mocking dependencies.

## 2. Testing Environment

| Component | Details |
|---|---|
| Framework | Spring Boot |
| Testing Tool | JUnit |
| Database | MySQL |
| Test Database | employee_leave_attendance_test |
| Test Class | ELAMSIntegrationTest.java |
| Active Profile | integration |
| Data Cleanup | Transactional Rollback |

## 3. Integration Test Cases

| ID | Integrated Modules | Test Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| IT-01 | Employee, User Account | Create employee account | Linked account with encoded password | Account created correctly | Pass |
| IT-02 | Employee, Attendance | Record employee attendance | Attendance saved against correct employee | Attendance saved and retrieved | Pass |
| IT-03 | Leave Request, Leave Balance | Submit leave request | PENDING request with unchanged balance | As expected | Pass |
| IT-04 | Leave Request, Leave Balance, HR Admin | Approve two leave days | APPROVED request and 8 remaining days | As expected | Pass |
| IT-05 | Leave Request, Leave Balance, HR Admin | Reject leave request | REJECTED request with unchanged balance | As expected | Pass |
| IT-06 | Employee, Payroll | Create monthly payroll | Net salary of 45000.00 | Correct salary saved and retrieved | Pass |
| IT-07 | Employee, Attendance, Leave, Payroll | Generate HR report data | Combined data from four modules | Required records retrieved | Pass |

## 4. Testing Results

| Metric | Result |
|---|---:|
| Integration Tests | 7 |
| Passed | 7 |
| Failed | 0 |
| Errors | 0 |
| Pass Rate | 100% |
| Previous Automated Tests | 65 |
| Total Automated Tests Passed | 72 |
| Build Status | SUCCESS |

## 5. Testing Evidence

| Evidence ID | Description | Filename |
|---|---|---|
| EV-IT-01 | Integration Test Results | SS-IT-01-Integration-Testing-Results.png |
| EV-IT-02 | Complete Regression Results | SS-IT-02-Complete-Testing-Results.png |
| EV-IT-03 | MySQL Test Database | SS-IT-03-Test-Database.png |

**Source Code:** ELAMSIntegrationTest.java

**Execution Reports:** target/surefire-reports/

## 6. Conclusion

All seven integration tests and 72 total automated tests passed.
The results verified service interactions, database operations,
and business rules across the tested modules.

A separate MySQL test database and transactional rollback
were used to isolate test data.

Browser workflows, concurrent transactions, and database
failure recovery were outside the scope of these tests.
