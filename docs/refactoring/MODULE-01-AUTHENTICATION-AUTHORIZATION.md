
# Module 01 — Authentication and Authorization

## 1. Module Overview

This module manages user login, logout, employee account creation, password hashing, and role-based access. It uses Spring Security and follows a layered architecture.

## 2. Code Smells and Refactoring Techniques

| ID | Class | Method / Function | Code Smell | Refactoring Technique | Status |
|---|---|---|---|---|---|
| CS-01 | UserAccountService | createEmployeeAccount() | Long Method | Extract Method | Resolved |
| CS-02 | DashboardController, GlobalViewModelAdvice | showDashboard(), addGlobalViewAttributes() | Duplicate Code | Remove Duplicate Code | Resolved |

## 3. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Lines of Code — UserAccountService | 85 | 107 |
| Lines of Code — DashboardController | 33 | 14 |
| Total Lines of Code | 118 | 121 |
| Cyclomatic Complexity — createEmployeeAccount() | 8 | 1 |
| Extracted Helper Methods | 0 | 4 |
| Duplicate Model Attributes | 4 | 0 |
| Selected Code Smells | 2 | 0 |

Lines of code include blank lines and comments from the two modified classes. Cyclomatic complexity was calculated manually for the selected method.

## 4. Testing Results

| Test ID | Functionality | Before Refactoring | After Refactoring |
|---|---|:---:|:---:|
| TC-01 | Employee Account Creation | Pass | Pass |
| TC-02 | Short Password Rejection | Pass | Pass |
| TC-03 | Duplicate Username Rejection | Pass | Pass |
| TC-04 | Blank Username Rejection | Pass | Pass |
| TC-05 | Employee Not Found | Pass | Pass |
| TC-06 | Inactive Employee Validation | Pass | Pass |
| TC-07 | Existing Account Validation | Pass | Pass |
| TC-08 | HR Admin Dashboard | Pass* | Pass* |
| TC-09 | Employee Dashboard | Pass* | Pass* |

### Testing Summary

| Metric | Result |
|---|---|
| Existing Tests | 3 |
| New Tests | 6 |
| Total Module Tests | 9 |
| Module Regression Testing | Passed* |
| Complete Project Regression Testing | Passed* |

*Dashboard and complete regression testing results were confirmed by the developer.

## 5. Refactoring Outcome

The long method was divided into four smaller helper methods. Duplicate code was removed from DashboardController.

The following improvements were achieved:

- Reduced method complexity.
- Removed duplicate code.
- Improved code structure.
- Made the code easier to read and maintain.
- Added six new automated tests.
- Maintained existing tested functionality.

## 6. Repository Information

| Attribute | Details |
|---|---|
| Git Branch | QA-refactoring |
| Commit ID | 5c29e1b |
| Identified Code Smells | 2 |
| Resolved Code Smells | 2 |
| Refactoring Status | Completed |
| Testing Status | Passed |
| Module Status | Completed |
