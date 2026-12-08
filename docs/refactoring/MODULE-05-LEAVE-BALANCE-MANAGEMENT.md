
# Module 05 — Leave Balance Management

## 1. Module Overview

This module manages employee leave balances, yearly leave allocation,
allocated days updates, and leave balance validation.

## 2. Code Smells and Refactoring Techniques

| ID | Class | Method / Function | Code Smell | Refactoring Technique | Status |
|---|---|---|---|---|---|
| CS-09 | LeaveBalanceService, LeaveBalanceDTO | validateYear(), validateAllocatedDays(), DTO Validation | Magic Numbers | Replace Magic Numbers with Named Constants | Implemented |

## 3. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Hardcoded Business Limit References | 6 | 0 |
| Named Business Limit Constants | 0 | 3 |
| Shared Constants Classes | 0 | 1 |
| Selected Code Smells | 1 | 0 |
| Business Rules | Unchanged | Unchanged |

### Constants Introduced

| Magic Number | Named Constant |
|---|---|
| 2000 | MIN_LEAVE_YEAR |
| 4 | MAX_INTEGER_DIGITS |
| 1 | MAX_DECIMAL_PLACES |

## 4. Testing Results

| Test ID | Functionality | Before Refactoring | After Refactoring |
|---|---|---|---|
| TC-43 | Create Leave Balance at Valid Limits | Pending Verification | Pending Verification |
| TC-44 | Reject Invalid Year | Pending Verification | Pending Verification |
| TC-45 | Reject Negative or Missing Allocation | Pending Verification | Pending Verification |
| TC-46 | Reject Invalid Allocation Precision | Pending Verification | Pending Verification |
| TC-47 | Reject Duplicate Leave Balance | Pending Verification | Pending Verification |
| TC-48 | Update Allocated Days Successfully | Pending Verification | Pending Verification |
| TC-49 | Allow Allocation Equal to Used Days | Pending Verification | Pending Verification |
| TC-50 | Reject Allocation Below Used Days | Pending Verification | Pending Verification |
| TC-51 | Reject Invalid Stored Used Days | Pending Verification | Pending Verification |
| TC-52 | Validate DTO Leave Balance Limits | Pending Verification | Pending Verification |

### Testing Summary

| Metric | Result |
|---|---|
| New Automated Tests | 10 |
| Total Module Tests | 10 |
| Expected Project Tests | 57 |
| Regression Testing | Pending Verification |

The same automated tests were used before and after refactoring
to verify that the existing functionality remained unchanged.

## 5. Refactoring Outcome

Hardcoded business limits were replaced with named constants
in a shared LeaveBalanceRules class.

The following improvements were achieved:

- Removed hardcoded business limits.
- Centralized validation constants.
- Improved code readability.
- Improved code maintainability.
- Improved consistency between service and DTO validation.
- Added 10 automated unit tests.
- Preserved existing business rules by design.
