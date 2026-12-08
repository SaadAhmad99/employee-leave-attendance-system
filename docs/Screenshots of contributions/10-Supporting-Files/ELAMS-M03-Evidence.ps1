param(
    [Parameter(Mandatory=$true)]
    [ValidateSet('Before','After')][string]$Phase,
    [string]$Project = 'D:\Projects\employee-leave-attendance-system',
    [string]$Evidence = 'D:\Projects\ELAMS-Evidence',
    [switch]$FullRegression
)
$ErrorActionPreference = 'Stop'
if ($FullRegression -and $Phase -ne 'After') { throw 'Use -FullRegression with After only.' }
Set-Location -LiteralPath $Project
if (-not (Test-Path '.\mvnw.cmd')) { throw 'Maven wrapper not found.' }
if ((git branch --show-current).Trim() -ne 'QA-refactoring') { throw 'Switch to QA-refactoring first.' }
$root = Join-Path $Evidence 'Module-03-Attendance'
$folder = Join-Path $root $Phase
New-Item -ItemType Directory -Force -Path $folder | Out-Null
$baseline = Join-Path $root 'baseline.json'
$src = 'src\main\java\com\elams\employeeleaveattendance'
$testDir = 'src\test\java\com\elams\employeeleaveattendance\service'
$test = Join-Path $testDir 'AttendanceRefactoringTest.java'
$originalTest = Join-Path $testDir 'AttendanceServiceTest.java'
$sourceFiles = @((Join-Path $src 'service\AttendanceService.java'), (Join-Path $src 'controller\AttendanceController.java'))
$testSource = @'
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.controller.AttendanceController;
import com.elams.employeeleaveattendance.dto.AttendanceDTO;
import com.elams.employeeleaveattendance.entity.Attendance;
import com.elams.employeeleaveattendance.entity.AttendanceStatus;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.repository.AttendanceRepository;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceRefactoringTest {
    @Mock private AttendanceRepository attendanceRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private AttendanceService controllerService;
    @Mock private EmployeeService employeeService;
    @Mock private CurrentUserService currentUserService;
    private AttendanceService service;
    private AttendanceController controller;
    private Employee employee;
    private final LocalDate date = LocalDate.of(2025, 1, 1);

    @BeforeEach
    void setUp() {
        service = new AttendanceService(attendanceRepository, employeeRepository);
        controller = new AttendanceController(controllerService, employeeService, currentUserService);
        employee = new Employee();
        employee.setId(10L);
        employee.setActive(true);
    }

    @Test
    void rejectsMissingDate() {
        assertEquals("Attendance date is required.", assertThrows(IllegalArgumentException.class,
                () -> service.recordAttendance(10L, null, AttendanceStatus.PRESENT)).getMessage());
        verifyNoInteractions(attendanceRepository, employeeRepository);
    }

    @Test
    void rejectsMissingStatus() {
        assertEquals("Attendance status is required.", assertThrows(IllegalArgumentException.class,
                () -> service.recordAttendance(10L, date, null)).getMessage());
        verifyNoInteractions(attendanceRepository, employeeRepository);
    }

    @Test
    void rejectsMissingEmployee() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.empty());
        assertEquals("Employee not found.", assertThrows(IllegalArgumentException.class,
                () -> service.recordAttendance(10L, date, AttendanceStatus.PRESENT)).getMessage());
        verifyNoInteractions(attendanceRepository);
    }

    @Test
    void rejectsUpdateWithoutStatus() {
        assertEquals("Attendance status is required.", assertThrows(IllegalArgumentException.class,
                () -> service.updateAttendance(1L, null)).getMessage());
        verifyNoInteractions(attendanceRepository, employeeRepository);
    }

    @Test
    void updatesAttendanceStatus() {
        Attendance attendance = new Attendance();
        attendance.setId(1L);
        attendance.setStatus(AttendanceStatus.PRESENT);
        when(attendanceRepository.findById(1L)).thenReturn(Optional.of(attendance));
        when(attendanceRepository.save(attendance)).thenReturn(attendance);
        assertEquals(AttendanceStatus.LATE, service.updateAttendance(1L, AttendanceStatus.LATE).getStatus());
        verify(attendanceRepository).save(attendance);
    }

    @Test
    void rejectsMissingEmployeeWhenListing() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.empty());
        assertEquals("Employee not found.", assertThrows(IllegalArgumentException.class,
                () -> service.getAttendanceByEmployee(10L)).getMessage());
        verifyNoInteractions(attendanceRepository);
    }

    @Test
    void listsAttendanceByEmployee() {
        List<Attendance> records = List.of(new Attendance());
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployee(employee)).thenReturn(records);
        assertEquals(records, service.getAttendanceByEmployee(10L));
    }

    @Test
    void rejectsMissingDateWhenListing() {
        assertEquals("Attendance date is required.", assertThrows(IllegalArgumentException.class,
                () -> service.getAttendanceByDate(null)).getMessage());
        verifyNoInteractions(attendanceRepository, employeeRepository);
    }

    @Test
    void displaysNewAttendanceForm() {
        when(employeeService.getActiveEmployees()).thenReturn(List.of(employee));
        ExtendedModelMap model = new ExtendedModelMap();
        assertEquals("attendance/form", controller.showAttendanceForm(model));
        assertInstanceOf(AttendanceDTO.class, model.get("attendance"));
        assertFormOptions(model);
    }

    @Test
    void restoresFormOptionsOnBindingError() {
        AttendanceDTO dto = validDto();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(dto, "attendance");
        errors.reject("invalid", "Invalid input");
        when(employeeService.getActiveEmployees()).thenReturn(List.of(employee));
        ExtendedModelMap model = new ExtendedModelMap();
        assertEquals("attendance/form", controller.recordAttendance(dto, errors, model));
        assertFormOptions(model);
        verifyNoInteractions(controllerService);
    }

    @Test
    void restoresFormOptionsOnServiceError() {
        AttendanceDTO dto = validDto();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(dto, "attendance");
        when(employeeService.getActiveEmployees()).thenReturn(List.of(employee));
        when(controllerService.recordAttendance(10L, date, AttendanceStatus.PRESENT))
                .thenThrow(new IllegalArgumentException("Attendance already exists."));
        ExtendedModelMap model = new ExtendedModelMap();
        assertEquals("attendance/form", controller.recordAttendance(dto, errors, model));
        assertFormOptions(model);
        assertTrue(errors.hasErrors());
        assertEquals("attendance.error", errors.getGlobalError().getCode());
        assertEquals("Attendance already exists.", errors.getGlobalError().getDefaultMessage());
    }

    @Test
    void redirectsAfterSuccessfulRecording() {
        AttendanceDTO dto = validDto();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(dto, "attendance");
        assertEquals("redirect:/attendance", controller.recordAttendance(dto, errors, new ExtendedModelMap()));
        verify(controllerService).recordAttendance(10L, date, AttendanceStatus.PRESENT);
        verifyNoInteractions(employeeService);
    }

    private AttendanceDTO validDto() {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setEmployeeId(10L);
        dto.setAttendanceDate(date);
        dto.setStatus(AttendanceStatus.PRESENT);
        return dto;
    }

    private void assertFormOptions(ExtendedModelMap model) {
        assertEquals(List.of(employee), model.get("employees"));
        assertArrayEquals(AttendanceStatus.values(), (AttendanceStatus[]) model.get("statuses"));
    }
}
'@
if ($Phase -eq 'Before') {
    if (Test-Path $baseline) { throw 'A successful Before baseline already exists. Do not overwrite it.' }
    $changes = @(git status --porcelain -- $sourceFiles)
    if ($changes.Count -gt 0) { throw 'Attendance production files already have uncommitted changes. Verify original code first.' }
    if (Test-Path $test) {
        if ((Get-Content -LiteralPath $test -Raw).Trim() -ne $testSource.Trim()) {
            throw 'AttendanceRefactoringTest.java already exists with different contents. No file overwritten.'
        }
    } else {
        New-Item -ItemType Directory -Force -Path $testDir | Out-Null
        [IO.File]::WriteAllText((Join-Path $Project $test), $testSource + [Environment]::NewLine, (New-Object System.Text.UTF8Encoding($false)))
    }
} else {
    if (-not (Test-Path $baseline)) { throw 'Run a successful Before phase first.' }
    $saved = Get-Content -LiteralPath $baseline -Raw | ConvertFrom-Json
    foreach ($entry in $saved.TestFiles) {
        if ((Get-FileHash -LiteralPath $entry.Path).Hash -ne $entry.Hash) { throw "Test changed since Before: $($entry.Path)" }
    }
    foreach ($entry in $saved.SourceFiles) {
        if ((Get-FileHash -LiteralPath $entry.Path).Hash -eq $entry.Hash) { throw "Refactoring not detected in $($entry.Path)" }
    }
}
$sourceInfo = @($sourceFiles | ForEach-Object {
    Copy-Item -LiteralPath $_ -Destination $folder -Force
    [pscustomobject]@{ Path = $_; LOC = @(Get-Content -LiteralPath $_).Count; Hash = (Get-FileHash -LiteralPath $_).Hash }
})
$testInfo = @(@($originalTest, $test) | ForEach-Object {
    [pscustomobject]@{ Path = $_; Hash = (Get-FileHash -LiteralPath $_).Hash }
})
$sourceInfo | Export-Csv (Join-Path $folder 'source-metrics.csv') -NoTypeInformation
 git --no-pager diff -- $sourceFiles | Out-File (Join-Path $folder 'production-diff.txt') -Encoding utf8
 git rev-parse HEAD | Out-File (Join-Path $folder 'base-commit.txt') -Encoding utf8

function Save-Screenshot([string]$Path) {
    try {
        Add-Type -AssemblyName System.Windows.Forms
        Add-Type -AssemblyName System.Drawing
        if (-not ('ElamsScreen.Native' -as [type])) {
            Add-Type -Namespace ElamsScreen -Name Native -MemberDefinition '[System.Runtime.InteropServices.DllImport("user32.dll")] public static extern System.IntPtr GetForegroundWindow();'
        }
        Start-Sleep -Seconds 2
        $screen = [System.Windows.Forms.Screen]::FromHandle([ElamsScreen.Native]::GetForegroundWindow())
        $bounds = $screen.Bounds
        $bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
        try {
            $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
            try {
                $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
                $bitmap.Save($Path, [System.Drawing.Imaging.ImageFormat]::Png)
            } finally { $graphics.Dispose() }
        } finally { $bitmap.Dispose() }
        Write-Host "Screenshot saved: $Path"
    } catch { Write-Warning "Screenshot failed: $($_.Exception.Message). Real logs are still saved." }
}

function Invoke-EvidenceTests([string]$Label, [string]$OutDir, [string[]]$MavenArgs, [bool]$ModuleOnly) {
    New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
    $log = Join-Path $OutDir 'maven-test.log'
    $oldPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & .\mvnw.cmd @MavenArgs 2>&1 | Tee-Object -FilePath $log | Out-Host
        $exit = $LASTEXITCODE
    } finally { $ErrorActionPreference = $oldPreference }
    $reports = Join-Path $OutDir 'surefire-reports'
    if (Test-Path $reports) { Remove-Item -LiteralPath $reports -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $reports | Out-Null
    $xmlFiles = @(Get-ChildItem 'target\surefire-reports\TEST-*.xml' -ErrorAction SilentlyContinue)
    if ($ModuleOnly) { $xmlFiles = @($xmlFiles | Where-Object { $_.Name -match '\.(AttendanceServiceTest|AttendanceRefactoringTest)\.xml$' }) }
    $rows = @()
    foreach ($file in $xmlFiles) {
        Copy-Item -LiteralPath $file.FullName -Destination $reports
        $doc = [xml](Get-Content -LiteralPath $file.FullName -Raw)
        foreach ($case in @($doc.testsuite.testcase)) {
            if ($null -eq $case) { continue }
            $status = if ($case.SelectSingleNode('failure')) { 'Fail' } elseif ($case.SelectSingleNode('error')) { 'Error' } elseif ($case.SelectSingleNode('skipped')) { 'Skipped' } else { 'Pass' }
            $rows += [pscustomobject]@{ Class = $case.classname; Test = $case.name; Result = $status }
        }
    }
    if ($rows.Count -gt 0) { $rows | Export-Csv (Join-Path $OutDir 'test-results.csv') -NoTypeInformation }
    $passed = @($rows | Where-Object Result -eq 'Pass').Count
    $failed = @($rows | Where-Object Result -eq 'Fail').Count
    $errors = @($rows | Where-Object Result -eq 'Error').Count
    $skipped = @($rows | Where-Object Result -eq 'Skipped').Count
    $ok = ($exit -eq 0 -and $rows.Count -gt 0 -and $passed -eq $rows.Count -and (-not $ModuleOnly -or $rows.Count -eq 16))
    $summary = @('ELAMS | Module 03 - Attendance Management', "Phase: $Label | CS-05 Long Method | CS-06 Duplicate Code", "Date: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')", "Tests: $($rows.Count) | Passed: $passed | Failed: $failed | Errors: $errors | Skipped: $skipped", "Maven exit code: $exit", "Result: $(if ($ok) {'PASS'} else {'CHECK / FAIL'})", "Evidence: $OutDir")
    $summary | Set-Content (Join-Path $OutDir 'summary.txt') -Encoding UTF8
    Write-Host "`n============================================="
    $summary | ForEach-Object { Write-Host $_ }
    Write-Host '============================================='
    Save-Screenshot (Join-Path $OutDir 'test-result.png')
    return $ok
}
# The Maven output goes to the host, not the function return value.

$ok = Invoke-EvidenceTests $Phase $folder @('-Dtest=AttendanceServiceTest,AttendanceRefactoringTest','clean','test') $true
if (-not $ok) { throw 'Tests failed or the expected 16 module tests were not executed. Check the saved evidence.' }
if ($Phase -eq 'Before') {
    [pscustomobject]@{ SourceFiles = $sourceInfo; TestFiles = $testInfo } | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $baseline -Encoding UTF8
} else {
    $comparison = foreach ($entry in $sourceInfo) {
        $old = $saved.SourceFiles | Where-Object Path -eq $entry.Path
        [pscustomobject]@{ File = (Split-Path $entry.Path -Leaf); BeforeLOC = $old.LOC; AfterLOC = $entry.LOC; Change = ($entry.LOC - $old.LOC) }
    }
    $comparison | Export-Csv (Join-Path $root 'before-after-metrics.csv') -NoTypeInformation
    $comparison | Format-Table -AutoSize | Out-Host
    if ($FullRegression) {
        $fullOk = Invoke-EvidenceTests 'Full Regression' (Join-Path $root 'Full-Regression') @('clean','test') $false
        if (-not $fullOk) { throw 'Full regression did not pass. Check saved evidence.' }
    }
}
Write-Host "Completed. Evidence saved under $root"
