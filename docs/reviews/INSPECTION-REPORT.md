
# Inspection Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  
**Method:** Individual Static Inspection  

## 1. Objective

Inspect the application source code to identify defects,
security risks, and maintainability issues using a checklist.

## 2. Inspection Checklist

| Inspection Area | Result |
|---|---|
| Coding Standards | Satisfactory |
| Code Readability | Satisfactory |
| Input Validation | Satisfactory in reviewed operations |
| Code Duplication | Improved through Refactoring |
| Authentication and Authorization | Improvement Required |
| Exception Handling | Improvement Required |
| Database Integrity | Satisfactory in reviewed mappings |
| Concurrency Handling | Improvement Required |
| Performance and Scalability | Improvement Required |

## 3. Inspection Findings

| ID | Finding | Severity | Reference |
|---|---|---|---|
| IN-01 | Disabled account status is not revalidated | High | CR-01 |
| IN-02 | Concurrent leave submissions may overlap | Medium | CR-02 |
| IN-03 | HTTP error status codes are not explicitly assigned | Medium | CR-03 |
| IN-04 | Direct entity binding in leave type creation | Medium | CR-04 |
| IN-05 | Inefficient in-memory employee filtering | Low | CR-05 |
| IN-06 | Missing pagination | Medium | DR-01 |
| IN-07 | Permissive default authorization policy | Medium | DR-02 |
| IN-08 | Reporting without a shared read transaction | Medium | DR-03 |
| IN-09 | Direct entity exposure to presentation layer | Low | DR-04 |

## 4. Inspection Summary

| Metric | Count |
|---|---:|
| Findings Reviewed | 9 |
| High Severity | 1 |
| Medium Severity | 6 |
| Low Severity | 2 |
| Open Findings | 9 |

## 5. Conclusion

The inspection consolidated findings from the personal
code and design reviews.

Nine potential issues were recorded for further verification
and improvement. No additional defects were claimed.

This record represents an individual static inspection,
not a formal team inspection.
