@echo off
REM ====================================================
REM  Dream Portal Tests — Easy Run Script (Windows)
REM  Usage: Double-click or run from command prompt
REM ====================================================

REM Verify/Detect JAVA_HOME
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [INFO] JAVA_HOME is not set or invalid. Searching for installed JDK...
    for /d %%d in ("C:\Program Files\Java\jdk-*") do (
        if exist "%%d\bin\java.exe" (
            set "JAVA_HOME=%%d"
        )
    )
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [WARNING] Java Development Kit JDK could not be automatically detected.
    echo Please ensure JAVA_HOME environment variable is set correctly.
) else (
    echo [INFO] Using JDK: %JAVA_HOME%
)

SET PROJECT=%~dp0
SET MVN=%PROJECT%maven\apache-maven-3.9.6\bin\mvn.cmd

if not exist "%MVN%" (
    where mvn >nul 2>nul
    if errorlevel 0 (
        SET MVN=mvn
    ) else (
        echo [WARNING] Local Maven not found and 'mvn' is not on system PATH.
    )
)

echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║        Dream Portal Test Automation Suite               ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [1] Run ALL tests
echo [2] Run Home Page tests only
echo [3] Run Dreams Diary tests only
echo [4] Run Dreams Total tests only
echo [5] Run AI Validation tests only
echo [6] Run ALL tests (headless)
echo [7] Generate + open Allure report
echo [Q] Quit
echo.
set /p choice=Enter your choice: 

if /i "%choice%"=="1" goto run_all
if /i "%choice%"=="2" goto run_home
if /i "%choice%"=="3" goto run_diary
if /i "%choice%"=="4" goto run_total
if /i "%choice%"=="5" goto run_ai
if /i "%choice%"=="6" goto run_headless
if /i "%choice%"=="7" goto allure_report
if /i "%choice%"=="Q" goto end

:run_all
echo Running ALL tests...
%MVN% clean test -f "%PROJECT%\pom.xml"
goto report_prompt

:run_home
echo Running Home Page tests...
%MVN% clean test -Dtest=HomePageTest -f "%PROJECT%\pom.xml"
goto report_prompt

:run_diary
echo Running Dreams Diary tests...
%MVN% clean test -Dtest=DreamsDiaryTest -f "%PROJECT%\pom.xml"
goto report_prompt

:run_total
echo Running Dreams Total tests...
%MVN% clean test -Dtest=DreamsTotalTest -f "%PROJECT%\pom.xml"
goto report_prompt

:run_ai
echo Running AI Validation tests...
%MVN% clean test -Dtest=AIDreamValidationTest -f "%PROJECT%\pom.xml"
goto report_prompt

:run_headless
echo Running ALL tests in headless mode...
%MVN% clean test -Dheadless=true -f "%PROJECT%\pom.xml"
goto report_prompt

:allure_report
echo Generating Allure report...
%MVN% allure:serve -f "%PROJECT%\pom.xml"
goto end

:report_prompt
echo.
set /p view=Tests done! Open Allure report? (Y/N): 
if /i "%view%"=="Y" %MVN% allure:serve -f "%PROJECT%\pom.xml"

:end
echo.
echo Goodbye!
pause
