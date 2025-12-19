-##  How to Get the ERP System Running\!

This guide will walk you through setting up and running the University ERP system. It's a quick process, focusing on getting your dual-database environment ready and compiling the Java application.

-----

## 1\. Before You Start (The Prerequisites) 🛠️

Let's make sure your local environment is ready. You'll need:

  * **Java 11 or higher** (We recommend Java 21).
  * **Maven** (To build the project).
  * **MySQL 8.0+** (Our database).

You can quickly check if you have everything by running these commands in your terminal:

  * `java -version`
  * `mvn -version`
  * `mysql --version`

-----

## 2\. Setup: Database & Configuration

### A. Database Setup (Creating the Tables)

The system uses two separate databases (`univ_auth` for security and `univ_erp` for academic data).

You can easily set them up from your project's root directory:

```bash
# Run the three setup scripts sequentially:
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
mysql -u root -p < database/seed_with_passwords.sql
```

> 💡 *If you prefer a graphical tool, you can run these `SOURCE` commands inside **MySQL Workbench**.*

### B. Configuration (Telling the App Your Password)

You need to tell the Java application how to connect to your local MySQL instance.

1.  Open the file: `src/main/resources/db.properties`
2.  Update the **`auth.db.password`** and **`erp.db.password`** fields with your own MySQL root password.

<!-- end list -->

```properties
# Snippet from db.properties
auth.db.user=root
auth.db.password=YOUR_MYSQL_PASSWORD_HERE

erp.db.user=root
erp.db.password=YOUR_MYSQL_PASSWORD_HERE
```

-----

## 3\. Build & Run the Application

### A. Build the Project

Navigate to the main project folder in your terminal and run the Maven build command:

```bash
mvn clean compile
```

> **Tip:** If this is your first time or you run into dependency issues, run **`mvn clean install`** instead to force all libraries to download.

### B. Run the Application

The simplest way to run the application is through Maven:

```bash
# This uses the main class configured in pom.xml
mvn exec:java
```

> **Using an IDE?** If you're in **IntelliJ** or **Eclipse**, just open the project and hit the **"Run"** button on `Main.java`. The IDE handles the dependency path automatically—it's the easiest method\!

### C. Troubleshooting Login (If You Get Stuck)

If you've followed the steps but the default login credentials don't work, the password hashes might be the problem. You can easily fix it:

1.  **Generate a new hash:**
    ```bash
    mvn exec:java -Dexec.args="genhash"
    # This will print a new BCrypt hash to your console.
    ```
2.  **Update the database:** Copy the hash and manually update the records in MySQL. This resets the passwords for all default users:
    ```sql
    USE univ_auth;
    UPDATE users_auth SET password_hash = '<generated_hash>' WHERE username IN ('admin1', 'inst1', 'stu1', 'stu2');
    ```

-----

## 4\. Verify Everything Works\!

### Default Login Credentials

All default accounts below use the password **"password"**.

| Username | Role |
| :--- | :--- |
| **admin1** | Admin |
| **inst1** | Instructor |
| **stu1** | Student |
| **stu2** | Student |

### Quick Smoke Test

1.  **Login** as **`stu1`**.
2.  Go to **Course Catalog** and try to register for a course.
3.  **Logout** and **Login** as **`admin1`**.
4.  Go to the **Maintenance** tab and toggle the mode **ON**.
5.  **Logout** and **Login** as **`stu1`** again.
6.  Try registering—it should now be blocked with the **Maintenance Mode** error message\!

You're all set\! Now you can fully explore the system's functionality. Check the `README.md` for more details on features.