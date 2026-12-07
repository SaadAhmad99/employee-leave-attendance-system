
# Change Request and Impact Analysis Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  

## 1. Change Request

| Attribute | Details |
|---|---|
| Change Request ID | CHR-01 |
| Module | Employee Management |
| Change Title | Database-Level Active Employee Filtering |
| Reference | Code Review Finding CR-05 |
| Priority | Low |
| Objective | Improve data retrieval efficiency |

## 2. Problem and Proposed Solution

The existing implementation retrieves all employees from
the database and filters active employees in application memory.

The proposed change retrieves only active employees directly
from the database.

## 3. Before and After Code

### Before

```java
public List<Employee> getActiveEmployees() {
    return employeeRepository.findAll().stream()
            .filter(employee -> Boolean.TRUE.equals(employee.getActive()))
            .toList();
}
```

### After

```java
public List<Employee> getActiveEmployees() {
    return employeeRepository.findByActiveTrue();
}
```

New repository method:

```java
List<Employee> findByActiveTrue();
```

## 4. Impact Analysis

| Component | Impact |
|---|---|
| EmployeeRepository | New query method |
| EmployeeService | Updated filtering implementation |
| Attendance Management | Active employee retrieval |
| Leave Balance Management | Active employee retrieval |
| Payroll Management | Active employee retrieval |
| Controllers | No code changes required |
| User Interface | No changes required |
| Database Schema | No changes required |
| Existing Functionality | Intended to remain unchanged |

**Risk Level:** Low

## 5. Change Verification

| Attribute | Details |
|---|---|
| Test Class | EmployeeFilteringTest.java |
| Testing Method | Database-backed Integration Testing |
| Expected Result | Only active employees are retrieved |
| Regression Testing | Complete automated test suite |
| Expected Automated Test Count | 77 |

## 6. Conclusion

The change moves active employee filtering from the
application layer to the database layer.

It reduces unnecessary record retrieval without requiring
changes to the user interface or database schema.

Performance improvement has not been quantitatively measured.
Final test execution results require confirmation.
