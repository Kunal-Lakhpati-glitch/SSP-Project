@echo off
echo Starting Pharmacy Management System...
echo.

echo Setting JAVA_HOME...
set JAVA_HOME=E:\jdk-17.0.2
set JRE_HOME=E:\jdk-17.0.2
set PATH=%JAVA_HOME%\bin;%PATH%

echo Starting Tomcat...
cd /d C:\tomcat\bin
call startup.bat

echo.
echo Waiting for server to start...
timeout /t 10 /nobreak

echo.
echo Opening browser...
start http://localhost:8080/pharmacy-management-1.0-SNAPSHOT/

echo.
echo Pharmacy Management System is starting!
echo Access at: http://localhost:8080/pharmacy-management-1.0-SNAPSHOT/
echo.
echo Login credentials:
echo   Admin:    admin / admin123
echo   Customer: customer / user123
echo.
pause
