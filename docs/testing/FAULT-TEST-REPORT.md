
# Fault Testing Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  

## 1. Overview

Fault testing was performed to verify the system's ability
to handle invalid inputs, authentication failures, business
rule violations, and simulated database connection failures.

Existing negative tests were reused, and four additional
automated fault tests were implemented.

## 2. Testing Environment

| Component | Details |
|---|---|
| Testing Method | Automated Fault Testing |
| Testing Tools | JUnit, Mockito |
| Framework | Spring Boot |
| Database | MySQL |
| Test Database | employee_leave_attendance_test |
| New Test Class | ELAMSFaultTest.java |

## 3. Fault Test Cases

| ID | Fault Scenario | Expected Result | Test Source |
|---|---|---|---|
| FT-01 | Invalid login credentials | Authentication rejected | New |
| FT-02 | Duplicate employee code | Duplicate employee rejected | Existing |
| FT-03 | Missing required employee fields | Validation exception raised | Existing |
| FT-04 | Duplicate attendance | Duplicate record rejected | Existing |
| FT-05 | Invalid leave date range | Leave request rejected | Existing |
| FT-06 | Insufficient leave balance | Leave request rejected | Existing |
| FT-07 | Negative leave allocation | Invalid allocation rejected | Existing |
| FT-08 | Negative gross salary | Invalid payroll rejected | New |
| FT-09 | Deductions greater than gross salary | Invalid payroll rejected | Existing |
| FT-10 | Database connection failure | Connection exception detected | New |
| FT-11 | Database connection recovery | Subsequent database access successful | New |

## 4. Testing Summary

| Metric | Count |
|---|---:|
| Fault Scenarios | 11 |
| Existing Fault Scenarios Reused | 7 |
| New Automated Fault Tests | 4 |
| Expected Total Automated Tests | 76 |
| Manual System Tests Passed | 13 |
| Expected Overall Test Count | 89 |

## 5. Testing Evidence

**Test Source:** ELAMSFaultTest.java

**Execution Reports:** target/surefire-reports/

**Screenshot:** SS-FT-01-Fault-Regression-Results.png

## 6. Conclusion

Fault testing covers invalid inputs, authentication failures,
business rule violations, and database connection exceptions.

Database failures were simulated using fault injection.
Subsequent access to the actual test database was verified
by the recovery test.

Real database shutdown and application restart recovery
were outside the testing scope.
