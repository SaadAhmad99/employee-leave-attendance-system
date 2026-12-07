
# Software Test Plan

## Employee Leave and Attendance Management System (ELAMS)

| Attribute | Details |
|---|---|
| Project | Employee Leave and Attendance Management System |
| Course | Software Construction and Development |
| Prepared By | Javed Ali |
| Version | 1.0 |
| Git Branch | QA-refactoring |
| Status | Active |

## 1. Introduction

This test plan defines the testing objectives, scope, strategy,
environment, tools, responsibilities, and completion criteria
for the ELAMS application.

This document formalizes the testing strategy followed during
the refactoring phase and defines the approach for the remaining
integration, system, and fault testing activities.

Unit and regression testing were performed during the module-wise
refactoring process before this formal test plan was documented.

## 2. Testing Objectives

- Verify system functionality against requirements.
- Validate existing business rules.
- Identify software defects.
- Verify input validation and exception handling.
- Ensure existing functionality remains unchanged after refactoring.
- Verify interactions between application components.
- Improve software reliability and maintainability.

## 3. Testing Scope

### 3.1 In-Scope Modules

| Module ID | Module Name |
|---|---|
| M-01 | Authentication and Authorization |
| M-02 | Employee Management |
| M-03 | Attendance Management |
| M-04 | Leave Management |
| M-05 | Leave Balance Management |
| M-06 | Payroll Management |
| M-07 | Dashboard and HR Reporting |

### 3.2 Out-of-Scope Testing

- Large-scale performance and load testing.
- Advanced security penetration testing.
- Mobile application testing.
- External payroll and banking integrations.

## 4. Testing Strategy

| Testing Type | Purpose | Current Status |
|---|---|---|
| Unit Testing | Verify individual methods and components | Completed |
| Regression Testing | Verify existing functionality after refactoring | Completed |
| Integration Testing | Verify interactions between components | Planned |
| System Testing | Verify complete application workflows | Planned |
| Fault Testing | Verify invalid inputs and failure handling | Partially Completed |

### 4.1 Unit Testing

Individual service methods and controller components were
tested using JUnit and Mockito.

Mock objects were used to isolate dependencies and verify
individual business operations.

A total of 46 additional automated tests were prepared
across seven application modules.

### 4.2 Regression Testing

Regression testing was performed during the refactoring phase
to verify that existing functionality remained unchanged.

The following approach was followed:

1. Identify code smells.
2. Prepare relevant automated tests.
3. Execute pre-refactoring tests.
4. Implement refactoring changes.
5. Execute post-refactoring tests.
6. Execute complete project regression tests.

The complete regression testing activity was performed
after the final refactoring module.

### 4.3 Integration Testing

Integration testing will verify communication between
application components, including:

- Controllers and services.
- Services and repositories.
- Repositories and the database.
- Interactions between functional modules.

### 4.4 System Testing

System testing will verify complete application workflows
from the perspective of HR administrators and employees.

The main application workflows will be evaluated against
their functional requirements.

### 4.5 Fault Testing

Fault testing evaluates system behavior under invalid
inputs and exceptional conditions.

Existing automated tests already cover several scenarios,
including:

- Invalid input values.
- Missing records.
- Duplicate records.
- Insufficient leave balances.
- Unauthorized operations.
- Invalid salary values.
- Business rule violations.

Additional system-level fault scenarios will be evaluated
to complete fault testing coverage.

## 5. Testing Techniques

| Technique | Application |
|---|---|
| White-Box Testing | Internal logic and method-level testing |
| Black-Box Testing | Application functionality and workflows |
| Boundary Value Analysis | Minimum and maximum input limits |
| Equivalence Partitioning | Valid and invalid input categories |
| Positive Testing | Valid operations |
| Negative Testing | Invalid operations and exceptions |
| Characterization Testing | Existing behavior before refactoring |

## 6. Testing Tools

| Tool | Purpose |
|---|---|
| JUnit | Automated unit testing |
| Mockito | Dependency mocking |
| Spring MockMvc | Controller testing |
| Maven | Build and test execution |
| Maven Surefire | Automated test result reporting |
| Web Browser | Manual system testing |
| MySQL Workbench | Database verification |
| Git and GitHub | Version control and evidence |
| Visual Studio Code | Test development |

## 7. Test Environment

| Component | Environment |
|---|---|
| Operating System | Windows |
| Programming Language | Java 17 |
| Application Framework | Spring Boot |
| Database | MySQL |
| Build Tool | Maven Wrapper |
| Frontend | HTML, CSS, JavaScript and Thymeleaf |
| IDE | Visual Studio Code |
| Testing Environment | Local Development Environment |

## 8. Test Inventory

| Module | Additional Automated Tests |
|---|---:|
| Authentication and Authorization | 6 |
| Employee Management | 12 |
| Attendance Management | 7 |
| Leave Management | 3 |
| Leave Balance Management | 10 |
| Payroll Management | 4 |
| Dashboard and HR Reporting | 4 |
| Total | 46 |

### Overall Test Inventory

| Metric | Count |
|---|---:|
| Original Automated Tests | 19 |
| Additional Automated Tests | 46 |
| Expected Total Automated Tests | 65 |
| Modules Covered | 7 |

The final test count and execution results are recorded
in the automated test execution evidence.

## 9. Testing Schedule

| Phase | Activity | Status |
|---|---|---|
| Phase 1 | Baseline Testing | Completed |
| Phase 2 | Test Case Development | Completed |
| Phase 3 | Pre-Refactoring Testing | Completed |
| Phase 4 | Refactoring Implementation | Completed |
| Phase 5 | Post-Refactoring Testing | Completed |
| Phase 6 | Complete Regression Testing | Completed |
| Phase 7 | Formal Test Plan Documentation | Completed |
| Phase 8 | Integration Testing | Planned |
| Phase 9 | System Testing | Planned |
| Phase 10 | Additional Fault Testing | Planned |
| Phase 11 | Final Testing Report | Planned |

## 10. Entry Criteria

Testing activities require:

- Available application source code.
- Installed project dependencies.
- Configured testing environment.
- Available functional requirements.
- Prepared test cases and test data.
- Successful application build.

## 11. Exit Criteria

Testing is considered complete when:

- All planned test cases have been executed.
- Critical functional requirements have been verified.
- No unresolved critical defects remain.
- Automated regression tests pass successfully.
- Integration, system, and fault testing are completed.
- Test results and supporting evidence are documented.
- Required reviews are completed.

## 12. Testing Responsibilities

| Responsibility | Assigned Member |
|---|---|
| Test Planning | Javed Ali |
| Unit Testing | Javed Ali |
| Regression Testing | Javed Ali |
| Integration Testing | Javed Ali |
| System Testing | Javed Ali |
| Fault Testing | Javed Ali |
| Defect Documentation | Javed Ali |
| Testing Report Preparation | Javed Ali |
| Peer Review | Project Team Members |

## 13. Defect Management

Identified defects will be documented using the following
information:

- Defect ID
- Module name
- Defect description
- Steps to reproduce
- Expected result
- Actual result
- Severity
- Status
- Resolution

Resolved defects will be retested to verify their corrections.

## 14. Risks and Mitigation

| Risk | Mitigation |
|---|---|
| Unexpected regression defects | Execute regression tests |
| Invalid test data | Use controlled test data |
| Database connection failure | Verify database configuration |
| Insufficient test coverage | Review requirements and test cases |
| Conflicting team changes | Maintain separate Git branches |
| Missing testing evidence | Preserve screenshots and test reports |

## 15. Testing Deliverables

| Deliverable | Status |
|---|---|
| Software Test Plan | Prepared |
| Automated Unit Test Files | Completed |
| Module-wise Testing Reports | Prepared |
| Regression Testing | Completed |
| Refactoring Summary Report | Prepared |
| Integration Test Report | Planned |
| System Test Report | Planned |
| Fault Test Report | Planned |
| Defect Summary Report | Planned |
| Final Testing Report | Planned |

## 16. Conclusion

The ELAMS testing process follows a structured approach
to verify software functionality, reliability, and maintainability.

Unit and regression testing were performed throughout
the module-wise refactoring phase.

This test plan formally documents the completed testing
strategy and establishes the scope and completion criteria
for the remaining testing activities.
