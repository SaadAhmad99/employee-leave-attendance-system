
# Module 07 — Dashboard and HR Reporting

## 1. Module Overview

This module manages dashboard views and HR reports, including
employee details, attendance records, leave requests, and
monthly payroll summaries.

## 2. Code Smells and Refactoring Techniques

| ID | Class | Method / Function | Code Smell | Refactoring Technique | Status |
|---|---|---|---|---|---|
| CS-11 | HRReportController | showReports() | Mixed Responsibilities | Extract Class | Implemented |

## 3. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Direct Controller Service Dependencies | 4 | 1 |
| Dedicated Report Service Classes | 0 | 1 |
| Service Aggregation Calls in Controller | 4 | 1 |
| Report Data Objects | 0 | 1 |
| Report Filters | 3 | 3 |
| Model Attributes | 7 | 7 |
| Selected Design Smells | 1 | 0 |

## 4. Testing Results

| Test ID | Functionality | Before Refactoring | After Refactoring |
|---|---|---|---|
| TC-61 | Display Reports With Explicit Filters | Pending Verification | Pending Verification |
| TC-62 | Apply Default Date Filters | Pending Verification | Pending Verification |
| TC-63 | Derive Default Month From Selected Date | Pending Verification | Pending Verification |
| TC-64 | Preserve Explicit Year and Month Filters | Pending Verification | Pending Verification |

### Testing Summary

| Metric | Result |
|---|---|
| Existing Dashboard Tests | 2 |
| New Automated Tests | 4 |
| Total Module Tests | 6 |
| Expected Project Tests | 65 |
| Regression Testing | Pending Verification |

Existing dashboard tests were retained. The HR reporting
test setup was updated to support the new service class
without changing the test scenarios or assertions.

## 5. Refactoring Outcome

Report data aggregation was extracted from HRReportController
into a separate HRReportService class.

The following improvements were achieved:

- Improved separation of concerns.
- Improved adherence to the Single Responsibility Principle.
- Reduced direct controller dependencies.
- Centralized report data aggregation.
- Improved code maintainability.
- Added four automated tests.
- Preserved existing report filters and model attributes by design.
