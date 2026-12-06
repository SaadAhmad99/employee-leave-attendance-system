
# Module 04 — Leave Management

## 1. Module Overview

This module manages leave requests, leave types, leave approval, leave rejection, working-day calculation, and leave balance validation.

## 2. Code Smells and Refactoring Techniques

| ID | Class | Method / Function | Code Smell | Refactoring Technique | Status |
|---|---|---|---|---|---|
| CS-07 | LeaveRequestService | submitLeaveRequest() | Long Parameter List | Introduce Parameter Object | Implemented |
| CS-08 | LeaveRequestService | calculateWorkingDaysByYear() | Conditional Readability | Decompose Conditional | Implemented |

## 3. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Leave Submission Method Parameters | 5 | 1 |
| Parameter Objects | 0 | 1 |
| Cyclomatic Complexity — calculateWorkingDaysByYear() | 4 | 3 |
| Extracted Conditional Methods | 0 | 1 |
| Selected Code Smells | 2 | 0 |
| Available Module Tests | 10 | 10 |

### Lines of Code Changes

| Class | Lines Added | Lines Removed | Net Change |
|---|---:|---:|---:|
| LeaveRequestService | 17 | 10 | +7 |
| LeaveRequestController | 6 | 3 | +3 |

The LOC changes were measured using Git diff. The new LeaveRequestData file was not included in these measurements.

Cyclomatic complexity was calculated manually for the selected method.

## 4. Testing Results

| Test ID | Functionality | Before Refactoring | After Refactoring |
|---|---|:---:|:---:|
| TC-33 | Submit Valid Leave Request | Pending Verification | Pending Verification |
| TC-34 | Reject Invalid Date Range | Pending Verification | Pending Verification |
| TC-35 | Reject Overlapping Leave Request | Pending Verification | Pending Verification |
| TC-36 | Deduct Leave Balance After Approval | Pending Verification | Pending Verification |
| TC-37 | Preserve Leave Balance After Rejection | Pending Verification | Pending Verification |
| TC-38 | Reject Insufficient Leave Balance | Pending Verification | Pending Verification |
| TC-39 | Reject Unauthorized Reviewer | Pending Verification | Pending Verification |
| TC-40 | Reject Weekend-Only Leave Request | Pending Verification | Pending Verification |
| TC-41 | Exclude Weekends From Leave Days | Pending Verification | Pending Verification |
| TC-42 | Preserve Leave Request Details | Pending Verification | Pending Verification |

### Testing Summary

| Metric | Result |
|---|---|
| Existing Tests | 7 |
| New Tests | 3 |
| Total Module Tests | 10 |
| Expected Project Tests | 47 |
| Regression Testing | Pending Verification |

Existing tests were updated to support the new parameter object without changing their test scenarios.

## 5. Refactoring Outcome

Five method parameters were grouped into a single LeaveRequestData object. The working-day condition was moved into a separate isWorkingDay() method.

The following improvements were achieved:

- Reduced the number of method parameters.
- Improved method structure.
- Simplified conditional logic.
- Improved code readability.
- Improved code maintainability.
- Added three automated unit tests.
- Kept existing business rules unchanged by design.

## 6. Repository Information

| Attribute | Details |
|---|---|
| Git Branch | QA-refactoring |
| Identified Code Smells | 2 |
| Addressed Code Smells | 2 |
| Refactoring Status | Completed |
| Testing Status | Pending Verification |
| Module Status | Implementation Completed |
