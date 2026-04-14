# Pharmacy Management System - Complete Guide

## Quick Start

The application is now deployed and ready! 

### Access the Application

Open your browser and go to:
```
http://localhost:8080/pharmacy-management-1.0-SNAPSHOT/
```

### Login Credentials

**Admin Account:**
- Username: `admin`
- Password: `admin123`

**Customer Account:**
- Username: `customer`
- Password: `user123`

### To Start the Server Anytime

Run the file: `E:\SSP project\START_SERVER.bat`

## Features Overview

### For Customers

1. **Registration & Login**
   - Register a new account
   - Login with username/password
   - "Remember me" functionality for persistent login

2. **Browse Medicines**
   - View all available medicines
   - Search by name or description
   - Filter by category (Analgesics, Antibiotics, Vitamins, etc.)
   - View detailed medicine information

3. **Shopping Cart**
   - Add medicines to cart
   - Update quantities
   - Remove items
   - Clear entire cart

4. **Checkout & Orders**
   - Enter shipping address and contact
   - Place order
   - View order confirmation
   - View order history

### For Admins

1. **Admin Dashboard**
   - View total orders count
   - View total revenue
   - See recent orders

2. **Medicine Management**
   - Add new medicines
   - Edit existing medicines
   - Delete medicines
   - Update stock levels

3. **Order Management**
   - View all customer orders
   - Update order status (pending, confirmed, shipped, delivered, cancelled)

4. **User Management**
   - View all registered users

## Project Structure

```
E:\SSP project\
├── pharmacy-management-1.0-SNAPSHOT.war  (Deployed application)
├── src\
│   ├── main\
│   │   ├── java\com\pharmacy\
│   │   │   ├── model\         (Data models)
│   │   │   ├── dao\          (Database operations)
│   │   │   ├── servlet\      (Controllers)
│   │   │   └── util\         (Utilities)
│   │   ├── resources\
│   │   │   └── schema.sql    (Database schema)
│   │   └── webapp\
│   │       ├── css\          (Styles)
│   │       ├── admin\        (Admin pages)
│   │       └── *.jsp         (JSP pages)
├── pom.xml                   (Maven config)
├── START_SERVER.bat          (Quick start script)
├── SETUP_GUIDE.md           (Setup instructions)
└── db_setup.sql             (Database setup)
```

## Database Setup (If Needed)

If you encounter database errors, you'll need to set up MySQL:

1. **Reset MySQL root password** (run as Administrator in CMD):
```cmd
net stop MySQL80
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"
mysqld --init-file=E:\mysql-init.txt --console
net start MySQL80
```

2. **Run the database setup:**
```cmd
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 < "E:\SSP project\db_setup.sql"
```

3. **Update database password in code** (if needed):
   - File: `E:\SSP project\src\main\java\com\pharmacy\util\DBConnection.java`
   - Line: `private static final String PASSWORD = "root123";`

4. **Rebuild and redeploy:**
```cmd
cd "E:\SSP project"
E:\apache-maven-3.9.5\bin\mvn clean package
copy "E:\SSP project\target\pharmacy-management-1.0-SNAPSHOT.war" "C:\tomcat\webapps\"
```

5. **Restart Tomcat:**
```cmd
C:\tomcat\bin\shutdown.bat
C:\tomcat\bin\startup.bat
```

## Troubleshooting

### Application Not Loading
- Make sure Tomcat is running (check Task Manager for java.exe process)
- Wait 10-20 seconds after starting Tomcat for the app to deploy
- Try refreshing the browser

### Database Connection Error
- Ensure MySQL is running: `net start MySQL80`
- Check if the database `pharmacy_db` exists
- Verify root password in DBConnection.java

### Port 8080 Already in Use
- Stop other Tomcat instances: `taskkill /F /IM java.exe`
- Or change Tomcat port in `C:\tomcat\conf\server.xml`

### Build Errors
- Ensure JAVA_HOME is set: `set JAVA_HOME=E:\jdk-17.0.2`
- Clean and rebuild: `mvn clean package`

## Technologies Used

- **Backend:** Java Servlets, JSP
- **Database:** MySQL 8.0
- **Security:** BCrypt password hashing, Session management with cookies
- **Frontend:** Custom CSS, Responsive design
- **Server:** Apache Tomcat 10
- **Build:** Maven

## Session Management

The application uses cookies for session management:
- **PHARMACY_SESSION**: Session cookie (30 min timeout)
- **PHARMACY_REMEMBER**: Remember me cookie (7 days)

## Support

If you encounter any issues:
1. Check the setup guide: `E:\SSP project\SETUP_GUIDE.md`
2. Verify all prerequisites are installed
3. Ensure services are running (MySQL, Tomcat)
4. Check application logs: `C:\tomcat\logs\`
