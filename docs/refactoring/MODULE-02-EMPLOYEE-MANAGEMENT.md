
# Module 02 — Employee Management

## 1. Module Overview

This module manages employee records, employee registration, updates, deactivation, searching, and employee information validation.

## 2. Code Smells and Refactoring Techniques

| ID | Class | Method / Function | Code Smell | Refactoring Technique | Status |
|---|---|---|---|---|---|
| CS-03 | EmployeeService | addEmployee(), updateEmployee() | Duplicate Code | Extract Method | Resolved |
| CS-04 | EmployeeService | validateEmployee() | Long Method | Extract Method | Resolved |

## 3. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Lines of Code — EmployeeService | 247 | 263 |
| Cyclomatic Complexity — validateEmployee() | 20 | 3 |
| Extracted Helper Methods | 0 | 6 |
| Uniqueness Validation Locations | 2 | 1 |
| Selected Code Smells | 2 | 0 |

Lines of code include blank lines and comments. Cyclomatic complexity was calculated manually for the selected method.

## 4. Testing Results

| Test ID | Functionality | Before Refactoring | After Refactoring |
|---|---|:---:|:---:|
| TC-10 | Add Valid Employee | Pass | Pass |
| TC-11 | Reject Duplicate Employee Code | Pass | Pass |
| TC-12 | Reject Duplicate Email | Pass | Pass |
| TC-13 | Update Employee With Own Code and Email | Pass | Pass |
| TC-14 | Reject Update With Duplicate Employee Code | Pass | Pass |
| TC-15 | Reject Update With Duplicate Email | Pass | Pass |
| TC-16 | Reject Blank Employee Code | Pass | Pass |
| TC-17 | Reject Blank Employee Name | Pass | Pass |
| TC-18 | Reject Invalid Email | Pass | Pass |
| TC-19 | Reject Blank Department | Pass | Pass |
| TC-20 | Reject Missing Joining Date | Pass | Pass |
| TC-21 | Reject Negative Salary | Pass | Pass |

### Testing Summary

| Metric | Before | After |
|---|---:|---:|
| Module Tests | 12 | 12 |
| Passed | 12 | 12 |
| Failed | 0 | 0 |
| Pass Rate | 100% | 100% |

Complete project regression testing was reported as completed. Detailed project-wide test output was not recorded in this report.

## 5. Refactoring Outcome

Duplicate employee code and email validation was moved into a shared method. The long validation method was divided into five smaller methods.

The following improvements were achieved:

- Removed duplicate code.
- Reduced method complexity.
- Improved code readability.
- Improved code maintainability.
- Added 12 automated unit tests.
- Maintained existing tested functionality.

## 6. Repository Information

| Attribute | Details |
|---|---|
| Git Branch | QA-refactoring |
| Identified Code Smells | 2 |
| Resolved Code Smells | 2 |
| Refactoring Status | Completed |
| Module Testing Status | Passed |
| Module Status | Completed |
