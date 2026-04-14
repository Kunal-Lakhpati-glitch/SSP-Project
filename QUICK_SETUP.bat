@echo off
setlocal enabledelayedexpansion

echo ========================================
echo Pharmacy Management System - Setup
echo ========================================
echo.

:: Check if running as administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo ERROR: Please run this script as Administrator
    echo Right-click on this file and select "Run as administrator"
    pause
    exit /b 1
)

:: Set MySQL path
set MYSQL_PATH=C:\Program Files\MySQL\MySQL Server 8.0\bin
set MYSQL_SERVICE=MySQL80

echo Step 1: Checking MySQL installation...
sc query %MYSQL_SERVICE% | find "RUNNING" >nul
if %errorLevel% neq 0 (
    echo Starting MySQL service...
    net start %MYSQL_SERVICE%
    timeout /t 3 /nobreak >nul
)

echo.
echo Step 2: Testing MySQL connection...
echo.
echo If the password reset doesn't work, please manually reset:
echo 1. Stop MySQL service: net stop MySQL80
echo 2. Run: mysqld --console --init-file="E:\mysql-init.txt"
echo 3. Start MySQL: net start MySQL80
echo.

:: Try common passwords
set CONNECTED=0
for %%p in (root123 password root admin123 "") do (
    if !CONNECTED! equ 0 (
        echo Testing password: %%p
        "%MYSQL_PATH%\mysql.exe" -u root -p%%p -e "SELECT 1;" >nul 2>&1
        if !errorLevel! equ 0 (
            echo SUCCESS: Connected with password: %%p
            set CONNECTED=1
            set DBPASS=%%p
        )
    )
)

if !CONNECTED! equ 0 (
    echo.
    echo Could not connect to MySQL with any common password.
    echo.
    echo Please reset your MySQL root password manually:
    echo 1. Stop MySQL: net stop MySQL80
    echo 2. Run in Command Prompt:
    echo    cd "%MYSQL_PATH%"
    echo    mysqld --init-file=E:\mysql-init.txt --console
    echo 3. Start MySQL: net start MySQL80
    echo 4. Re-run this script
    echo.
    echo The password will be set to: root123
    pause
    exit /b 1
)

echo.
echo Step 3: Creating database...
"%MYSQL_PATH%\mysql.exe" -u root -p!DBPASS! < "E:\SSP project\src\main\resources\schema.sql"
if %errorLevel% equ 0 (
    echo Database created successfully!
) else (
    echo Warning: Some database objects may already exist
)

echo.
echo Step 4: Checking Maven...
if not exist "E:\apache-maven-3.9.5\bin\mvn.cmd" (
    echo Maven not found at E:\apache-maven-3.9.5
    echo Please install Maven first
    pause
    exit /b 1
)

echo.
echo Step 5: Building project...
cd /d "E:\SSP project"
set PATH=E:\apache-maven-3.9.5\bin;%PATH%
call mvn clean package -DskipTests
if %errorLevel% equ 0 (
    echo.
    echo ========================================
    echo Build successful!
    echo WAR file: E:\SSP project\target\pharmacy-management-1.0-SNAPSHOT.war
    echo ========================================
) else (
    echo Build failed. Check the errors above.
)

echo.
echo Step 6: Downloading Tomcat...
if not exist "C:\tomcat" (
    echo Downloading Apache Tomcat 10...
    powershell -Command "Invoke-WebRequest -Uri 'https://dlcdn.apache.org/tomcat/tomcat-10/v10.1.18/bin/apache-tomcat-10.1.18-windows-x64.zip' -OutFile 'C:\tomcat.zip'"
    echo Extracting Tomcat...
    powershell -Command "Expand-Archive -Path 'C:\tomcat.zip' -DestinationPath 'C:\' -Force"
    move "C:\apache-tomcat-10.1.18" "C:\tomcat"
    del "C:\tomcat.zip"
)

echo.
echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Deploy the WAR file to Tomcat:
echo    copy "E:\SSP project\target\pharmacy-management-1.0-SNAPSHOT.war" "C:\tomcat\webapps\"
echo.
echo 2. Start Tomcat:
echo    C:\tomcat\bin\startup.bat
echo.
echo 3. Access the application:
echo    http://localhost:8080/pharmacy-management-1.0-SNAPSHOT/
echo.
echo 4. Login credentials:
echo    Admin: admin / admin123
echo    Customer: customer / user123
echo.
pause
