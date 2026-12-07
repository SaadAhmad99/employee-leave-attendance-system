
# Walkthrough Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  
**Method:** Individual Source Code Walkthrough  

## 1. Objective

Trace the application workflows to understand component
interactions, business logic, and data processing.

## 2. Walkthrough Record

| ID | Module | Execution Flow | Observation |
|---|---|---|---|
| WT-01 | Authentication | Login → Spring Security → CustomUserDetailsService → UserRepository | Password-based authentication and role assignment |
| WT-02 | Employee Management | EmployeeController → EmployeeService → EmployeeRepository | Input validation and uniqueness checks |
| WT-03 | Attendance | AttendanceController → AttendanceService → AttendanceRepository | Attendance validation and duplicate prevention |
| WT-04 | Leave Management | LeaveRequestController → LeaveRequestService → LeaveRequestRepository | Date, overlap, balance and approval checks |
| WT-05 | Leave Balance | LeaveBalanceController → LeaveBalanceService → LeaveBalanceRepository | Allocation validation and database locking |
| WT-06 | Payroll | PayrollSummaryController → PayrollSummaryService → PayrollSummaryRepository | Salary validation and net salary calculation |
| WT-07 | HR Reporting | HRReportController → HRReportService → Module Services | Combined data retrieval from multiple modules |

## 3. Detailed Workflow Example

### Leave Request Approval

1. HR/Admin submits an approval request.
2. LeaveRequestController identifies the current reviewer.
3. LeaveRequestService retrieves and locks the pending request.
4. Reviewer role and account status are validated.
5. Employee and leave type status are validated.
6. Working days and available balances are verified.
7. Leave balances are locked and updated.
8. Request status is changed to APPROVED.
9. Reviewer details and review time are recorded.
10. Updated records are saved within the transaction.

## 4. Walkthrough Summary

| Metric | Count |
|---|---:|
| Modules Traced | 7 |
| Workflows Reviewed | 7 |
| New Defects Recorded | 0 |

Existing findings are documented in the personal code
review, design review, and inspection reports.

## 5. Conclusion

The source code walkthrough explains the interaction
between controllers, services, repositories, and the database.

The reviewed workflows demonstrate structured business logic,
validation, transaction management, and role-based security.

This walkthrough is based on individual source code analysis.
No formal team walkthrough session is claimed.
