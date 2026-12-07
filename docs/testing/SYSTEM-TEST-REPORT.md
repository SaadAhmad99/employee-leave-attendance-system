
# System Testing Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  
**Status:** Completed  

## 1. Overview

System testing was performed manually to verify complete application
workflows from the end-user perspective.

The testing focused on functional requirements, business operations,
authentication, and role-based access control.

## 2. Testing Environment

| Component | Details |
|---|---|
| Testing Method | Manual Black-Box Testing |
| Application | Spring Boot |
| Browser | Google Chrome |
| Database | MySQL |
| Test Database | employee_leave_attendance_test |
| Application URL | http://127.0.0.1:8080 |
| User Roles | HR/Admin and Employee |

## 3. System Test Cases

| ID | Test Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| ST-01 | HR/Admin Login | Admin dashboard displayed | As Expected | Pass |
| ST-02 | Employee Creation | New employee saved successfully | As Expected | Pass |
| ST-03 | Employee Account Creation | Employee login account created | As Expected | Pass |
| ST-04 | Attendance Recording | Attendance recorded successfully | As Expected | Pass |
| ST-05 | Leave Balance Allocation | Leave balance allocated correctly | As Expected | Pass |
| ST-06 | Employee Login | Employee dashboard displayed | As Expected | Pass |
| ST-07 | Leave Request Submission | Leave request submitted as PENDING | As Expected | Pass |
| ST-08 | Leave Request Approval | Request status updated to APPROVED | As Expected | Pass |
| ST-09 | Remaining Leave Balance | Approved leave days deducted correctly | As Expected | Pass |
| ST-11 | Payroll Generation | Correct net salary calculated | As Expected | Pass |
| ST-12 | HR Report Generation | Relevant module records displayed | As Expected | Pass |
| ST-13 | Unauthorized Access | Employee denied access to restricted pages | As Expected | Pass |
| ST-14 | Logout | Session terminated and protected access denied | As Expected | Pass |

## 4. Testing Results

| Metric | Result |
|---|---:|
| Final System Test Cases | 13 |
| Executed | 13 |
| Passed | 13 |
| Failed | 0 |
| Pass Rate | 100% |

## 5. Testing Evidence

**Evidence Directory:**

    D:\Projects\ELAMS-Evidence\Manual-System-Testing

Screenshot evidence corresponds to the executed system test cases.

## 6. Conclusion

All 13 manual system test cases passed according to the reported
execution results.

The tested application workflows, business operations, authentication,
and access control performed as expected.

Leave request rejection was outside the final manual testing scope
but was previously verified through integration test IT-05.
