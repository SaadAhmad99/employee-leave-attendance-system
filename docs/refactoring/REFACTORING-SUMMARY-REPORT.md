
# Complete Refactoring Summary Report

## Employee Leave and Attendance Management System (ELAMS)

| Attribute | Details |
|---|---|
| Project | Employee Leave and Attendance Management System |
| Course | Software Construction and Development |
| Prepared By | Javed Ali |
| Git Branch | QA-refactoring |
| Modules Covered | 7 |
| Identified Code Smells | 11 |
| Report Version | 1.0 |

## 1. Introduction

Refactoring is the process of improving the internal structure of
existing software without changing its external functionality.

The ELAMS source code was reviewed module by module to identify
code smells and improve code quality, readability, maintainability,
and separation of responsibilities.

## 2. Refactoring Objectives

The main objectives of refactoring were:

- Improve source code readability.
- Remove unnecessary code duplication.
- Reduce method complexity.
- Improve separation of responsibilities.
- Centralize common business rules.
- Improve code reusability and maintainability.
- Increase automated test coverage.
- Preserve existing system functionality.

## 3. Refactoring Methodology

A systematic module-based refactoring process was followed.

| Step | Activity |
|---|---|
| 1 | Review existing source code |
| 2 | Identify code smells |
| 3 | Select suitable refactoring techniques |
| 4 | Capture before-refactoring evidence |
| 5 | Prepare and execute characterization tests |
| 6 | Refactor the selected source code |
| 7 | Execute post-refactoring tests |
| 8 | Perform complete regression testing |
| 9 | Record changes using Git |
| 10 | Prepare module documentation |

Each module was handled separately to reduce the risk of
unnecessary changes and maintain a structured development process.

## 4. Module-wise Refactoring Summary

| Module ID | Module Name | Code Smells Addressed | New Tests Written |
|---|---|---:|---:|
| M-01 | Authentication and Authorization | 2 | 6 |
| M-02 | Employee Management | 2 | 12 |
| M-03 | Attendance Management | 2 | 7 |
| M-04 | Leave Management | 2 | 3 |
| M-05 | Leave Balance Management | 1 | 10 |
| M-06 | Payroll Management | 1 | 4 |
| M-07 | Dashboard and HR Reporting | 1 | 4 |
| Total | 7 Modules | 11 | 46 |

## 5. Consolidated Code Smell Register

| ID | Module | Class | Method / Function | Code Smell | Refactoring Technique |
|---|---|---|---|---|---|
| CS-01 | Authentication | UserAccountService | createEmployeeAccount() | Long Method | Extract Method |
| CS-02 | Authentication | DashboardController, GlobalViewModelAdvice | showDashboard(), addGlobalViewAttributes() | Duplicate Code | Consolidate Duplicate Code |
| CS-03 | Employee | EmployeeService | addEmployee(), updateEmployee() | Duplicate Code | Extract Method |
| CS-04 | Employee | EmployeeService | validateEmployee() | Long Method | Extract Method |
| CS-05 | Attendance | AttendanceService | recordAttendance() | Long Method | Extract Method |
| CS-06 | Attendance | AttendanceController | showAttendanceForm(), recordAttendance() | Duplicate Code | Extract Method |
| CS-07 | Leave | LeaveRequestService | submitLeaveRequest() | Long Parameter List | Introduce Parameter Object |
| CS-08 | Leave | LeaveRequestService | calculateWorkingDaysByYear() | Conditional Readability | Decompose Conditional |
| CS-09 | Leave Balance | LeaveBalanceService, LeaveBalanceDTO | Validation Logic | Magic Numbers | Replace Magic Numbers with Named Constants |
| CS-10 | Payroll | PayrollSummaryService | createPayrollSummary(), updatePayrollSummary() | Duplicate Code | Extract Method |
| CS-11 | HR Reporting | HRReportController | showReports() | Mixed Responsibilities | Extract Class |

## 6. Refactoring Techniques Used

### 6.1 Extract Method

Large or repeated code blocks were moved into separate helper
methods to improve readability, reusability, and maintainability.

Applied to:

- CS-01
- CS-03
- CS-04
- CS-05
- CS-06
- CS-10

### 6.2 Consolidate Duplicate Code

Repeated functionality was centralized into an existing component.

Duplicate dashboard model attributes were removed from
DashboardController and managed through GlobalViewModelAdvice.

Applied to CS-02.

### 6.3 Introduce Parameter Object

Related method parameters were grouped into a single object.

The LeaveRequestData record was introduced to reduce the number
of parameters in the leave submission method from five to one.

Applied to CS-07.

### 6.4 Decompose Conditional

A conditional expression was moved into a clearly named
helper method.

The isWorkingDay() method was introduced to simplify
working-day calculation.

Applied to CS-08.

### 6.5 Replace Magic Numbers with Named Constants

Hardcoded business limits were replaced with meaningful
named constants.

The LeaveBalanceRules class was introduced to centralize
validation limits used by the service and DTO.

Applied to CS-09.

### 6.6 Extract Class

A separate class was introduced to handle a specific
responsibility.

HRReportService was created to separate report data
aggregation from HTTP request handling.

Applied to CS-11.

## 7. Before and After Comparison

| ID | Before Refactoring | After Refactoring |
|---|---|---|
| CS-01 | Large account creation method | Account creation logic divided into helper methods |
| CS-02 | Repeated dashboard model attributes | Centralized global model attributes |
| CS-03 | Repeated employee uniqueness validation | Shared validateUniqueEmployeeFields() method |
| CS-04 | Large employee validation method | Separate validation helper methods |
| CS-05 | Large attendance recording method | Smaller responsibility-based methods |
| CS-06 | Repeated attendance form preparation | Shared populateAttendanceForm() method |
| CS-07 | Five separate method parameters | Single LeaveRequestData parameter object |
| CS-08 | Inline weekend condition | Separate isWorkingDay() method |
| CS-09 | Hardcoded validation limits | Shared named constants |
| CS-10 | Repeated payroll calculation and assignment | Shared applyPayrollDetails() method |
| CS-11 | Report aggregation inside controller | Separate HRReportService class |

### 7.1 Selected Improvement Metrics

| Metric | Before | After |
|---|---:|---:|
| Leave Submission Method Parameters | 5 | 1 |
| Working-Day Method Cyclomatic Complexity | 4 | 3 |
| Hardcoded Leave Balance Limit References | 6 | 0 |
| Named Leave Balance Constants | 0 | 3 |
| Net Salary Calculation Locations | 2 | 1 |
| Direct HR Report Controller Dependencies | 4 | 1 |
| Dedicated HR Report Service Classes | 0 | 1 |

Cyclomatic complexity was calculated manually for the selected
working-day calculation method. The extracted helper method
contains the original conditional logic.

## 8. Testing and Regression Results

Automated tests were prepared to verify existing functionality
before and after refactoring.

JUnit and Mockito were used for service and controller testing.
Spring MockMvc was also used for dashboard controller testing.

### 8.1 Module-wise Test Inventory

| Module | New Tests Written | Expected Cumulative Project Tests |
|---|---:|---:|
| Initial Baseline | 0 | 19 |
| Authentication and Authorization | 6 | 25 |
| Employee Management | 12 | 37 |
| Attendance Management | 7 | 44 |
| Leave Management | 3 | 47 |
| Leave Balance Management | 10 | 57 |
| Payroll Management | 4 | 61 |
| Dashboard and HR Reporting | 4 | 65 |

### 8.2 Overall Testing Summary

| Metric | Result |
|---|---|
| Original Automated Tests | 19 |
| New Automated Tests Written | 46 |
| Expected Total Automated Tests | 65 |
| Baseline Test Execution | 19 Passed |
| Final Regression Test Execution | Pending Verification |
| Final Test Failures | Pending Verification |
| Final Test Errors | Pending Verification |
| Final Build Status | Pending Verification |

### 8.3 Testing Tools

| Tool | Purpose |
|---|---|
| JUnit | Automated unit testing |
| Mockito | Mocking dependencies |
| Spring MockMvc | Controller testing |
| Maven | Build and test execution |
| Maven Surefire | Test execution and result reporting |

## 9. Refactoring Evidence

Individual module reports contain detailed code smell descriptions,
before and after comparisons, refactoring techniques, and test cases.

### 9.1 Evidence Register

| Evidence ID | Module | Evidence |
|---|---|---|
| EV-01 | Authentication and Authorization | Source code, tests, screenshots and module report |
| EV-02 | Employee Management | Source code, tests, screenshots and module report |
| EV-03 | Attendance Management | Source code, tests, screenshots and module report |
| EV-04 | Leave Management | Source code, tests, screenshots and module report |
| EV-05 | Leave Balance Management | Source code, tests, screenshots and module report |
| EV-06 | Payroll Management | Source code, tests, screenshots and module report |
| EV-07 | Dashboard and HR Reporting | Source code, tests, screenshots and module report |

### 9.2 Evidence Locations

| Evidence Type | Location |
|---|---|
| Module Documentation | docs/refactoring/ |
| Application Source Code | src/main/java/ |
| Automated Tests | src/test/java/ |
| Maven Test Reports | target/surefire-reports/ |
| Refactoring Screenshots | ELAMS-Evidence/ |
| Version Control | GitHub Repository |

The evidence register identifies the required evidence for
each module. Screenshots and test reports must be checked
against the actual saved evidence before final submission.

## 10. Git Contributions

Refactoring activities were organized using a dedicated
QA-refactoring branch.

Separate commits were used for testing, refactoring, and
documentation where possible. Interdependent implementation
and test changes were grouped into single commits where needed.

| Attribute | Details |
|---|---|
| Version Control System | Git |
| Repository Hosting | GitHub |
| Development Branch | QA-refactoring |
| Test Commit Prefix | test |
| Refactoring Commit Prefix | refactor |
| Documentation Commit Prefix | docs |

Repository:

https://github.com/SaadAhmad99/employee-leave-attendance-system

## 11. Refactoring Outcomes

### 11.1 Readability

Large methods were divided into smaller, clearly named methods.
Complex expressions were replaced with meaningful method calls.

### 11.2 Maintainability

Repeated code and hardcoded business limits were centralized,
reducing the number of locations requiring future modification.

### 11.3 Reusability

Common validation, calculation, and form preparation logic
was extracted into reusable methods.

### 11.4 Separation of Concerns

Report data aggregation was separated from the controller,
improving responsibility allocation between application layers.

### 11.5 Testability

A total of 46 additional automated tests were written to
improve verification of existing application functionality.

### 11.6 Software Evolution

The improved source code structure provides a more
maintainable foundation for future system modifications
and additional requirements.

## 12. Conclusion

The ELAMS refactoring activities covered seven functional
modules and addressed eleven selected code smells using
six refactoring techniques.

The changes focused on improving readability,
maintainability, reusability, and separation of concerns
without intentionally changing existing business functionality.

A total of 46 additional automated tests were written,
bringing the expected automated test inventory to 65 tests.

The final regression test results and repository evidence
must be verified before declaring the refactoring phase
fully completed.
