
# Personal Design Review Report

**Project:** Employee Leave and Attendance Management System (ELAMS)  
**Prepared By:** Javed Ali  
**Version:** 1.0  
**Review Method:** Assisted Static Design Review  

## 1. Objective

Evaluate the system architecture, component relationships,
design principles, security, and maintainability.

## 2. Architecture Overview

The application follows a layered architecture:

    Presentation Layer (Thymeleaf)
              |
    Controller Layer
              |
    Service Layer
              |
    Repository Layer
              |
    MySQL Database

Each layer has a defined responsibility. Spring Security
provides authentication and role-based authorization.

## 3. Design Review Checklist

| Design Criteria | Assessment |
|---|---|
| Layered Architecture | Satisfactory |
| Separation of Concerns | Satisfactory |
| Encapsulation | Satisfactory |
| Dependency Injection | Satisfactory |
| Single Responsibility Principle | Improved through Refactoring |
| Loose Coupling | Partially Satisfactory |
| Database Integrity | Satisfactory in reviewed entity mappings |
| Transaction Management | Satisfactory in core write operations |
| Security Design | Improvement Required |
| Scalability | Improvement Required |
| Maintainability | Satisfactory |

## 4. Design Findings

| ID | Design Area | Finding | Severity | Recommended Improvement | Status |
|---|---|---|---|---|---|
| DR-01 | Scalability | Unpaginated employee and leave request listings | Medium | Introduce pagination | Open |
| DR-02 | Security | Unspecified routes allow authenticated access | Medium | Adopt explicit authorization and deny-by-default rules | Open |
| DR-03 | Reporting | Report data is retrieved without a shared read transaction | Medium | Define a consistent reporting transaction strategy | Open |
| DR-04 | Layer Coupling | JPA entities are directly exposed to presentation models | Low | Introduce dedicated view DTOs where appropriate | Open |

## 5. Review Summary

| Metric | Count |
|---|---:|
| Design Criteria Reviewed | 11 |
| Design Findings | 4 |
| High Severity | 0 |
| Medium Severity | 3 |
| Low Severity | 1 |

## 6. Conclusion

ELAMS follows a structured layered architecture with
dependency injection, separation of responsibilities,
transaction management, and role-based security.

Four design improvement areas were identified to improve
scalability, security, data consistency, and maintainability.

The findings are based on static source code inspection.
Runtime verification and corrective implementation are pending.