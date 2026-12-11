# CHANGELOG — Khalid Khan (24P-3004), Chapters 2–4

**Project:** Employee Leave and Attendance Management System (ELAMS)
**Repository reviewed:** `https://github.com/SaadAhmad99/employee-leave-attendance-system` (branch `main`)
**Scope:** Requirements (Ch. 2), System design (Ch. 3), Architecture (Ch. 4) only.

## Evidence used for verification

- `README.md` — project scope, roles, technologies, leave rules, payroll limitation.
- `database/elams_database.sql` — seven MySQL tables, keys, foreign keys, unique constraints.
- `04_Technical_Reference/entities/*.java` — the seven JPA entities and three enumerations.
- `src/main/java/.../service/*.java` — `LeaveRequestService`, `AttendanceService`, `LeaveBalanceService`,
  `PayrollSummaryService`, `UserAccountService`, `EmployeeService`, `LeaveTypeService`, `CurrentUserService`,
  `CustomUserDetailsService`.
- `src/main/java/.../repository/*.java`, `controller/*.java`, `config/SecurityConfig.java`,
  `config/AdminAccountInitializer.java`, `application.properties`, `pom.xml`.
- `src/test/java/.../service/*ServiceTest.java` — unit-test evidence for the traceability matrix.
- Supplied baseline chapters and diagram PNGs in this work package.

## What was checked

| Area | Result |
|---|---|
| FR-01 … FR-16 | Verified against controllers, services, repositories and templates. |
| NFR-01 … NFR-10 | Consistent with the implemented security, validation, transactions, logging and configuration. No invented numeric targets. |
| Actors and use cases | Two roles (`HR_ADMIN`, `EMPLOYEE`); all use cases in Figure 2.1 mapped and role restrictions checked in `SecurityConfig`. |
| Domain model, UML class diagram | Seven entities, three enumerations and multiplicities confirmed against entity sources and SQL. |
| ER diagram | Table names, columns, primary keys, foreign keys and unique constraints match `elams_database.sql`. |
| Workflow diagrams | Leave submission, HR approval/rejection and HR attendance sequences/activities match the service logic. |
| Architecture | Layered Spring Boot monolith confirmed by `pom.xml`, `application.properties`, packages and `SecurityConfig`; alternatives compared on the six required attributes. |
| Traceability matrix | Implementation locations and verification evidence checked against real files and tests. |

## Corrections made

1. **Use-case diagram — wrong actor association (corrected PNG supplied).**
   The supplied `01_Use_Case_Diagram.png` drew an association from **Employee** to **"View HR reports"**.
   `SecurityConfig` restricts `/hr/reports/**` to `ROLE_HR_ADMIN`, and `HRReportController` is an HR-only
   controller. The association was removed in
   `Corrected_Diagrams/01_Use_Case_Diagram_Corrected.png`. All other associations, ovals and actors are unchanged.

2. **Architecture comparison figure — inconsistent alternative name (corrected PNG supplied).**
   `12_Architecture_Alternatives_Comparison.png` labelled its first column "Flat / Tightly Coupled Monolith",
   while Chapter 4 compares **layered monolith vs two-tier vs microservices**. The header was relabelled
   **"Two-tier"** in `Corrected_Diagrams/12_Architecture_Alternatives_Comparison_Corrected.png`; no scores,
   rows or other cells were changed. Chapter 4 now explains that the two-tier option is the flat/tightly
   coupled alternative described by that column.

3. **FR-05 only partly implemented (documented, not changed in code).**
   FR-05 requires HR/Admin to "define and maintain leave types". `LeaveTypeService` and `LeaveTypeController`
   provide **create** and **list** only; there is no update or deactivate operation even though the entity and
   table have an `active` flag. Recorded as a verification note in Chapter 2, a row note in the use-case table
   and a CHANGELOG entry. No application code was modified.

4. **Business rules were implicit in the baseline (section added).**
   The assignment requires explicit business rules and constraints. The baseline Chapter 2 described them only
   informally. Added section **2.5.1 Business rules and constraints** with BR-01…BR-10, each with the exact
   implementation evidence (attendance ownership and statuses, duplicate prevention, leave statuses, full-day
   leave, weekend exclusion, no public-holiday exclusion, approval-only deduction, payroll-summary scope,
   overlap prevention).

5. **Use-case table incomplete (expanded).**
   The baseline table listed six combined use cases although Figure 2.1 shows fifteen. Expanded it to cover
   login/logout, dashboard, employee accounts, leave-type and leave-balance management, attendance viewing,
   own leave-request and attendance viewing, and HR reports — each with actor, precondition and result.

6. **Traceability evidence for FR-15/FR-16 (corrected).**
   The baseline attributed an "HR reports screenshot" to FR-15 (payroll). FR-15 now points to the payroll
   summary page and `PayrollSummaryServiceTest`; FR-16 points to the HR reports page and `HRReportController`.
   A verification note records that all implementation locations resolve to real files and tests.

7. **Verification/design notes added (no factual rewrite).**
   Chapters 2–4 now state what evidence was checked: FR verification, class-diagram multiplicities, ERD-to-SQL
   match, pessimistic locks and transaction boundary, the exact request flow, and the six stated reasons for
   selecting the layered monolith.

## What was deliberately NOT changed

- No Java controller, service, repository, entity, configuration, template or SQL file was modified.
- No other chapter (1, 5, 6, 7, 8 or 9) and no master report was edited.
- No requirement ID, functional requirement text, entity name, relationship, status value, database column,
  architecture score or priority was invented or altered. Where the implementation is incomplete, the gap is
  documented rather than silently corrected in code.
- The remaining diagram PNGs (domain model, class diagram, ERD, layered architecture, three sequence diagrams,
  two activity diagrams) were verified and retained unchanged.

## Submission branch

`khalid-requirements-design` — files under `contributions/khalid/`; Pull request opened to `main` for Saad's review.
