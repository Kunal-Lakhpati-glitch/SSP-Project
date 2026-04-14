@echo off
echo ========================================
echo MySQL Password Reset
echo ========================================
echo.
echo IMPORTANT: Run this as Administrator!
echo.

echo Step 1: Stopping MySQL service...
net stop MySQL80

echo.
echo Step 2: Starting MySQL in safe mode...
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"
start /B mysqld --skip-grant-tables --skip-networking

echo Waiting 10 seconds for MySQL to start...
timeout /t 10 /nobreak >nul

echo.
echo Step 3: Resetting password...
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -e "FLUSH PRIVILEGES; ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123';"

echo.
echo Step 4: Testing connection...
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 -e "SELECT 'Connected!' as Status;"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo SUCCESS! Password reset to: root123
    echo.
    
    echo Step 5: Creating database...
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 < "E:\SSP project\src\main\resources\schema.sql"
    
    echo.
    echo Database created!
) else (
    echo.
    echo Password reset failed. Try manually.
)

echo.
echo Step 6: Stopping MySQL...
taskkill /F /IM mysqld.exe

echo.
echo Step 7: Starting MySQL normally...
net start MySQL80

echo.
echo ========================================
echo Setup complete!
echo ========================================
pause
