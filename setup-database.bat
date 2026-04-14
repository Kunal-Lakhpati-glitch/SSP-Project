@echo off
echo ========================================
echo Running Pharmacy Database Setup
echo ========================================
echo.

set MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.0\bin
set DB_PASSWORD=root123
set SCHEMA_FILE=%~dp0src\main\resources\schema.sql

echo Running schema.sql...
"%MYSQL_PATH%\mysql.exe" -u root -p%DB_PASSWORD% < "%SCHEMA_FILE%"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo Database setup successful!
    echo ========================================
) else (
    echo.
    echo ========================================
    echo Database setup failed!
    echo Please check your MySQL password.
    echo ========================================
)

pause
