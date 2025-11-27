# How to Run

## Prerequisites

Make sure you have Java 11 or higher, Maven, and MySQL installed. You can check by running:
- `java -version`
- `mvn -version`
- `mysql --version`

## Setup

### Database Setup

First, you need to create the databases. You can do this in MySQL Workbench or from the command line.

If using MySQL Workbench, open it and run:
```sql
SOURCE database/create_auth_db.sql;
SOURCE database/create_erp_db.sql;
SOURCE database/seed_with_passwords.sql;
```

Or from command line:
```bash
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
mysql -u root -p < database/seed_with_passwords.sql
```

### Database Configuration

Edit the file `src/main/resources/db.properties` and put in your MySQL username and password:

```properties
auth.db.url=jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC
auth.db.user=root
auth.db.password=YOUR_MYSQL_PASSWORD

erp.db.url=jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC
erp.db.user=root
erp.db.password=YOUR_MYSQL_PASSWORD
```

### Build the Project

Navigate to the project folder and run:
```bash
mvn clean compile
```

If dependencies aren't downloaded yet, use:
```bash
mvn clean install
```

### Fix Passwords (If Needed)

If login doesn't work, you might need to regenerate password hashes. Run:
```bash
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main" -Dexec.args="genhash"
```

This will print a hash. Copy it and run in MySQL:
```sql
USE univ_auth;
UPDATE users_auth SET password_hash = '<generated_hash>' WHERE username IN ('admin1', 'inst1', 'inst2', 'inst3', 'stu1', 'stu2', 'stu3', 'stu4');
```

### Run the Application

The easiest way is using Maven:
```bash
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
```

Or you can build a JAR and run it:
```bash
mvn clean package
java -cp "target/classes;target/dependency/*" edu.univ.erp.Main
```

If you're using an IDE like IntelliJ or Eclipse, just open the project and run Main.java. The IDE will handle dependencies automatically.

## Login Credentials

Default accounts (password is "password" for all):
- admin1 / password (Admin)
- inst1 / password (Instructor)
- stu1 / password (Student)
- stu2 / password (Student)

## Verify Everything Works

Check that databases were created:
```sql
SHOW DATABASES;
USE univ_auth;
SELECT * FROM users_auth;
USE univ_erp;
SELECT * FROM students;
SELECT * FROM courses;
```

Quick test:
1. Login as stu1
2. Go to Course Catalog
3. Try registering for a course
4. Check My Registrations to see if it appears
5. Logout and login as admin1
6. Go to Maintenance tab and toggle maintenance mode ON
7. Logout and login as stu1 again
8. Try to register - it should be blocked with a message

## Troubleshooting

Maven not found
- Install Maven or use an IDE that has it built-in
- On Windows, you can use Chocolatey: `choco install maven`

Can't connect to database
- Make sure MySQL is running
- Check your username and password in db.properties

Tables don't exist
- Run the database creation scripts again

Can't login
- Re-run the seed script to reset passwords
- Or generate new password hashes using the genhash command

Dependencies not found
- Run `mvn clean install` to download everything
- In IDE, reload the Maven project

## What to Try Next

Once everything is working:
- Test all three user roles
- Try the maintenance mode toggle
- Test registration and dropping courses
- Export a transcript
- Try entering grades as an instructor

For more details, check the README.md file.
