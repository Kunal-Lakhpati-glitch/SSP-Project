@echo off
echo ========================================
echo MySQL Password Reset Script
echo ========================================
echo.

echo Step 1: Stopping MySQL service...
net stop MySQL80

echo.
echo Step 2: Starting MySQL in safe mode...
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"
start /B mysqld --skip-grant-tables --skip-networking

echo Waiting for MySQL to start...
timeout /t 5 /nobreak > nul

echo.
echo Step 3: Resetting password...
echo Press ENTER when ready...
pause

mysql -u root -e "FLUSH PRIVILEGES; ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123';"

echo.
echo Step 4: Stopping MySQL...
net stop MySQL80 /y

echo.
echo Step 5: Starting MySQL normally...
net start MySQL80

echo.
echo ========================================
echo Password reset complete!
echo New password: root123
echo ========================================
pause
