
# Final Testing Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  

## 1. Overview

Testing was performed to verify system functionality,
component integration, fault handling, and software quality.

Both automated and manual testing approaches were used.

## 2. Testing Tools

| Tool | Purpose |
|---|---|
| JUnit | Automated Testing |
| Mockito | Unit Testing and Fault Injection |
| Spring Boot Test | Integration Testing |
| Maven | Test Execution |
| MySQL | Database Verification |
| Web Browser | Manual System Testing |

## 3. Testing Summary

| Testing Activity | Test Count | Status |
|---|---:|---|
| Original Automated Tests | 19 | Passed |
| Additional Module Tests | 46 | Passed |
| Integration Tests | 7 | Passed |
| Manual System Tests | 13 | Passed |
| Additional Fault Tests | 4 | Final Results Pending |
| **Total** | **89** | **85 Confirmed Passed** |

Existing negative tests were reused for fault testing
and were not counted twice.

## 4. Review Summary

| Review Activity | Result |
|---|---|
| Personal Code Review | 5 Findings |
| Personal Design Review | 4 Findings |
| Individual Inspection | 9 Existing Findings Reviewed |
| Individual Walkthrough | 7 Workflows Reviewed |
| Peer Review | Not Conducted |

## 5. Defect Summary

| Category | Total | Resolved | Open |
|---|---:|---:|---:|
| Code Quality Issues | 11 | 11 | 0 |
| Static Review Findings | 9 | 0 | 9 |
| Testing Environment Issues | 4 | 4 | 0 |
| **Total** | **24** | **15** | **9** |

## 6. Conclusion

Testing verified the main functional workflows, service
interactions, database operations, and access control.

Refactoring improved code quality across seven modules.
Nine static review findings remain open for future improvement.

The system demonstrated satisfactory functionality within
the confirmed testing scope.
