# ========================================
# Pharmacy Management System - Setup Guide
# ========================================

## Prerequisites

1. **Java 8 or higher** - Already installed ✓
2. **MySQL 8.0** - Already installed and running ✓
3. **Maven 3.9.5** - Just installed ✓

## Database Setup

### Step 1: Reset MySQL Root Password

Since we couldn't connect to MySQL, you need to reset the root password:

1. Open Command Prompt as Administrator
2. Run these commands:

```cmd
net stop MySQL80
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"
mysqld --init-file=C:\mysql-init.txt --console
```

3. Create a file `C:\mysql-init.txt` with:
```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123';
FLUSH PRIVILEGES;
```

4. In another Command Prompt (as Admin):
```cmd
net start MySQL80
```

5. Test the connection:
```cmd
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 -e "SELECT 1;"
```

### Step 2: Create the Database

Once connected, run:
```cmd
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 < "E:\SSP project\src\main\resources\schema.sql"
```

Or copy-paste the contents of `schema.sql` into MySQL.

## Build the Project

1. Open Command Prompt
2. Navigate to project:
```cmd
cd "E:\SSP project"
```

3. Build with Maven:
```cmd
set Path=%Path%;E:\apache-maven-3.9.5\bin
mvn clean package
```

4. The WAR file will be created at:
```
target\pharmacy-management-1.0-SNAPSHOT.war
```

## Deploy to Tomcat

1. Download Apache Tomcat 10 from: https://tomcat.apache.org/download-10.cgi
2. Extract to: `C:\tomcat`
3. Copy the WAR file to: `C:\tomcat\webapps\`
4. Start Tomcat:
```cmd
C:\tomcat\bin\startup.bat
```

5. Access the application:
```
http://localhost:8080/pharmacy-management-1.0-SNAPSHOT/
```

## Test Accounts

- **Admin Login:**
  - Username: `admin`
  - Password: `admin123`

- **Customer Login:**
  - Username: `customer`
  - Password: `user123`

## Project Structure

```
pharmacy-app/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/pharmacy/
│   │   │   ├── model/        # Data models
│   │   │   ├── dao/         # Database operations
│   │   │   ├── servlet/     # Controllers
│   │   │   └── util/        # Utilities
│   │   ├── resources/
│   │   │   └── schema.sql   # Database schema
│   │   └── webapp/
│   │       ├── css/         # Styles
│   │       ├── admin/       # Admin pages
│   │       └── *.jsp        # JSP pages
└── target/                  # Built files
```

## Features

- User registration and login
- Session management with cookies
- Remember me functionality
- Browse medicines by category
- Search medicines
- Shopping cart
- Checkout and order placement
- Order history
- Admin panel for managing medicines and orders

## Troubleshooting

### MySQL Connection Issues
- Make sure MySQL service is running: `net start MySQL80`
- Check if port 3306 is not blocked
- Try resetting the root password as shown above

### Maven Issues
- Make sure JAVA_HOME is set: `set JAVA_HOME=C:\Program Files\Java\jre1.8.0_351`
- Clean and rebuild: `mvn clean install`

### Tomcat Issues
- Check logs in: `C:\tomcat\logs\`
- Make sure no other service is using port 8080
