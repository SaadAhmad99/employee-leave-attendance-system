
# Defect Summary Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  

## 1. Overview

This report consolidates issues identified during testing,
refactoring, code review, design review, and inspection.

## 2. Resolved Code Quality Issues

| Module | Issues Identified | Resolved |
|---|---:|---:|
| Authentication | 2 | 2 |
| Employee Management | 2 | 2 |
| Attendance Management | 2 | 2 |
| Leave Management | 2 | 2 |
| Leave Balance Management | 1 | 1 |
| Payroll Management | 1 | 1 |
| Dashboard and HR Reporting | 1 | 1 |
| **Total** | **11** | **11** |

All identified code smells were addressed through refactoring.
These were code quality issues, not necessarily functional defects.

## 3. Open Findings

| ID | Finding | Severity | Reference | Status |
|---|---|---|---|---|
| DF-01 | Disabled account status is not revalidated | High | CR-01 | Open |
| DF-02 | Concurrent leave submissions may overlap | Medium | CR-02 | Open |
| DF-03 | Missing explicit HTTP error status codes | Medium | CR-03 | Open |
| DF-04 | Direct entity binding in leave type creation | Medium | CR-04 | Open |
| DF-05 | Inefficient in-memory employee filtering | Low | CR-05 | Open |
| DF-06 | Missing pagination | Medium | DR-01 | Open |
| DF-07 | Permissive default authorization policy | Medium | DR-02 | Open |
| DF-08 | Reporting without a shared read transaction | Medium | DR-03 | Open |
| DF-09 | Direct entity exposure to presentation layer | Low | DR-04 | Open |

These findings were identified through static review.
Runtime reproduction and corrective implementation are pending.

## 4. Testing Environment Issues

| ID | Issue | Resolution | Status |
|---|---|---|---|
| ENV-01 | Missing Selenium dependency | Installed required dependency | Resolved |
| ENV-02 | Application connection refused | Restored application startup | Resolved |
| ENV-03 | Missing database environment variables | Configured database credentials | Resolved |
| ENV-04 | Maven could not locate fault test class | Corrected test file location | Resolved |

Environment issues are not counted as application defects.

## 5. Defect and Finding Summary

| Category | Total | Resolved | Open |
|---|---:|---:|---:|
| Code Quality Issues | 11 | 11 | 0 |
| Static Review Findings | 9 | 0 | 9 |
| Testing Environment Issues | 4 | 4 | 0 |
| **Total** | **24** | **15** | **9** |

### Open Findings by Severity

| Severity | Count |
|---|---:|
| High | 1 |
| Medium | 6 |
| Low | 2 |
| **Total** | **9** |

## 6. Conclusion

Eleven code quality issues were resolved through refactoring,
and four testing environment issues were resolved.

Nine static review findings remain open for future
verification and improvement.

Inspection findings were not counted separately because
they duplicate existing code and design review findings.
