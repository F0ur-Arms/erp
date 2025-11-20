# How to Run - Quick Start Guide

## Prerequisites Check

Ensure you have:
- Java 11+ installed (`java -version`)
- Maven installed (`mvn -version`)
- MySQL/MariaDB running (`mysql --version`)

## Step-by-Step Setup

### 1. Database Setup (5 minutes)

Open MySQL command line or MySQL Workbench and run:

```sql
-- Create Auth Database
SOURCE database/create_auth_db.sql;

-- Create ERP Database
SOURCE database/create_erp_db.sql;

-- Seed Sample Data
SOURCE database/seed_with_passwords.sql;
```

Or use command line:
```bash
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
mysql -u root -p < database/seed_with_passwords.sql
```

### 2. Configure Database Connection (2 minutes)

Edit `src/main/resources/db.properties`:
```properties
auth.db.url=jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC
auth.db.user=root
auth.db.password=YOUR_MYSQL_PASSWORD

erp.db.url=jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC
erp.db.user=root
erp.db.password=YOUR_MYSQL_PASSWORD
```

### 3. Build Project (2 minutes)

```bash
cd C:\Users\downb\OneDrive\Desktop\proj
mvn clean compile
```

**OR if you need to download dependencies first:**
```bash
mvn clean install
```

### 4. Fix Passwords (If Login Fails)

If you get "Incorrect username or password", generate a proper hash:
```bash
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main" -Dexec.args="genhash"
```
Copy the printed hash and run in MySQL:
```sql
USE univ_auth;
UPDATE users_auth SET password_hash = '<generated_hash>' WHERE username IN ('admin1', 'inst1', 'inst2', 'inst3', 'stu1', 'stu2', 'stu3', 'stu4');
```

### 5. Run Application (30 seconds)

**Option 1: Using Maven exec plugin (Recommended)**
```bash
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
```

**Option 2: Create executable JAR**
```bash
mvn clean package
java -cp "target/classes;target/dependency/*" edu.univ.erp.Main
```

**Option 3: Direct Java execution (if Maven dependencies are in local repo)**
```bash
mvn dependency:copy-dependencies
java -cp "target/classes;target/dependency/*" edu.univ.erp.Main
```

**Option 4: Using your IDE (IntelliJ IDEA / Eclipse / NetBeans)**
1. Open the project in your IDE
2. Maven will auto-download dependencies
3. Right-click `Main.java` → Run As → Java Application

## Login Credentials

Use these accounts (password: `password123`):

- **Admin**: `admin1` / `password123`
- **Instructor**: `inst1` / `password123`
- **Student 1**: `stu1` / `password123`
- **Student 2**: `stu2` / `password123`

## Verifying Setup

### Check Databases Created:
```sql
SHOW DATABASES;  -- Should see univ_auth and univ_erp
USE univ_auth;
SELECT * FROM users_auth;  -- Should see 4 users
USE univ_erp;
SELECT * FROM students;  -- Should see 2 students
SELECT * FROM courses;   -- Should see 5 courses
```

### Test Application Flow:
1. Login as `stu1`
2. Go to Course Catalog tab
3. Try to register for CS101 (should succeed)
4. View My Registrations (should show CS101)
5. View Timetable (should show schedule)
6. Logout and login as `admin1`
7. Go to Maintenance tab
8. Toggle Maintenance Mode ON
9. Logout and login as `stu1`
10. Try to register (should be blocked with message)
11. Banner should appear at top

## Common Issues

**Issue**: "Maven is not installed or not in PATH"
- **Solution**: See `INSTALL_MAVEN.md` for installation instructions
- **Alternative**: Use your IDE (VS Code, IntelliJ, Eclipse) - they have built-in Maven support
- **Quick fix**: Install Maven using Chocolatey: `choco install maven`

**Issue**: "Connection refused" or "Cannot connect to database"
- **Solution**: Verify MySQL is running and check `db.properties` credentials

**Issue**: "Table doesn't exist"
- **Solution**: Re-run the database creation scripts

**Issue**: "Cannot login" or "Incorrect password"
- **Solution**: Re-run seed script to reset passwords

**Issue**: Dependencies not found
- **Solution**: Run `mvn clean install` to download all Maven dependencies
- **IDE users**: Reload Maven project in your IDE - it will download dependencies automatically

## Next Steps

After successful setup:
1. Test all three user roles
2. Try maintenance mode toggle
3. Test enrollment/registration flows
4. Export transcript (CSV/PDF)
5. Test grade entry and computation

For detailed information, see `README.md`.

