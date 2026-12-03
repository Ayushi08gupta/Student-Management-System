# Student Management System

A beginner-friendly Java 21 console application that stores student records in MySQL 8.0 using JDBC, Maven, and MySQL Connector/J. The application supports adding, listing, searching, updating, and deleting students. It does not insert sample records automatically.

## Project layout

```text
student-management-system/
├── pom.xml
├── sql/
│   └── schema.sql
└── src/
    └── main/java/com/example/studentmanagement/
        ├── Main.java
        ├── dao/
        │   ├── DuplicateEmailException.java
        │   └── StudentDAO.java
        ├── model/
        │   └── Student.java
        └── util/
            └── DBConnection.java
```

## 1. Check Java 21 and Maven

Open the VS Code terminal (Terminal > New Terminal) and run:

```powershell
java -version
mvn -version
```

The Java version should begin with `21`. If Java is missing or is an older version, install a Java 21 JDK (for example, Eclipse Temurin 21), restart VS Code, and check again. Install Apache Maven if `mvn` is not recognized; VS Code's Java extensions can also help create and manage Maven projects.

## 2. Install MySQL

If MySQL is not already installed, install **MySQL Community Server 8.0** using the official MySQL Installer for Windows. Select MySQL Server and, optionally, MySQL Workbench. During setup, set and remember the MySQL `root` password; keep the server service running.

Open MySQL Workbench and connect to your local MySQL server, or use another MySQL client. The database account used by the application needs permission to create, read, update, and delete rows in `student_management`.

## 3. Open or create the Maven project in VS Code

This project uses the standard Maven directory layout. Open this project folder in VS Code (`File > Open Folder`), and install the **Extension Pack for Java** if prompted. To start from an empty folder instead, use `Ctrl+Shift+P` > **Java: Create Java Project** > **Maven**, then put the files from this project in the matching paths.

## 4. Configure MySQL Connector/J

The `pom.xml` already declares MySQL Connector/J. Maven downloads the driver the first time the project is built. No manual JAR download or IDE classpath setup is required.

## 5. Create the database and table

In MySQL Workbench, open `sql/schema.sql` from this project and execute the full script (the lightning-bolt **Execute** button). It creates the `student_management` database and the `students` table if they do not already exist. The table has an auto-increment `student_id`, a unique email address, and age and marks constraints. The schema script creates no student records.

Alternatively, if the MySQL command-line client is installed, run this in PowerShell from the project folder:

```powershell
Get-Content -Raw .\sql\schema.sql | mysql -u root -p
```

Enter the MySQL password when prompted.

## 6. Set database connection details securely

The application reads `DB_USERNAME` and `DB_PASSWORD` from environment variables. `DB_URL` is optional; by default the application connects to `jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC`.

For a one-terminal PowerShell session, set the values before running Maven:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
# Optional if MySQL is not on localhost:3306:
$env:DB_URL = "jdbc:mysql://localhost:3306/student_management?serverTimezone=UTC"
```

Replace the example password with your own local MySQL password. Do not put real credentials in source code, `pom.xml`, or a committed settings file. These PowerShell variables last only for the current terminal session. If you use a separate terminal, set them there too.

You can instead set persistent Windows user environment variables through **Settings > System > About > Advanced system settings > Environment Variables**. Restart VS Code after setting persistent variables so its terminal inherits them.

## 7. Compile and run

From the project root, in the same PowerShell terminal where the environment variables are set:

```powershell
mvn clean compile
mvn exec:java
```

Or use **Terminal > Run Build Task** / a VS Code Maven action to compile, then run the configured main class `com.example.studentmanagement.Main`. The program checks the database connection at startup and displays a helpful error if configuration or connectivity is missing.

## 8. Troubleshooting JDBC connections

- **`DB_USERNAME` or `DB_PASSWORD` is not set:** Set both variables in the PowerShell session that runs Maven. An empty password is allowed; set it explicitly with `$env:DB_PASSWORD = ""`.
- **Access denied / MySQL error 1045:** Confirm the username and password, and that this MySQL account can access the local server and database.
- **Connection refused / Communications link failure:** Confirm the MySQL80 service is running, and check the host and port (default is `localhost:3306`). If your server uses another port, update `DB_URL`.
- **Unknown database `student_management`:** Run `sql/schema.sql` in Workbench or the MySQL client.
- **Table `students` does not exist:** Confirm the schema script completed successfully in the `student_management` database.
- **Maven cannot resolve the Connector/J dependency:** Check your internet connection and retry `mvn clean compile`. Maven needs to download the driver on the first build.
- **Duplicate email:** Each student must have a different email address. The application reports the conflict and returns to the menu.

## Testing the features

Start the program with `mvn exec:java` after setting the database variables. The following are sample interaction excerpts; the generated ID depends on your database contents.

### Main menu and add a student

```text
Connected to the student_management database.

=== Student Management System ===
1. Add Student
2. View All Students
3. Search Student by ID
4. Update Student Details
5. Delete Student
6. Exit
Choose an option: 1

--- Add Student ---
Full name: Asha Patel
Age (1-120): 20
Gender: Female
Email: asha@example.com
Phone number: 9876543210
Course: Computer Science
Marks (0-100): 89.5
Student added successfully. Student ID: 1
```

Try adding another student with `asha@example.com` to check duplicate-email handling.

### View all students

```text
Choose an option: 2

--- All Students ---
ID    | Name                      | Age | Gender               | Email                          | Phone           | Course               | Marks
1     | Asha Patel                | 20  | Female               | asha@example.com               | 9876543210      | Computer Science     | 89.50
```

### Search for an existing student

```text
Choose an option: 3
Student ID: 1
ID    | Name                      | Age | Gender               | Email                          | Phone           | Course               | Marks
1     | Asha Patel                | 20  | Female               | asha@example.com               | 9876543210      | Computer Science     | 89.50
```

### Search for a nonexistent student

```text
Choose an option: 3
Student ID: 9999
No student found with ID 9999.
```

### Update student details

Enter the student's ID, then enter any fields to change. Press Enter at a field prompt to keep its displayed value.

```text
Choose an option: 4
Student ID: 1
Press Enter to keep the current value shown in brackets.
Full name [Asha Patel]: Asha P.
Age [20]:
Gender [Female]:
Email [asha@example.com]:
Phone number [9876543210]:
Course [Computer Science]: Data Science
Marks [89.5]: 92
Student details updated successfully.
```

### Delete a student

```text
Choose an option: 5
Student ID: 1
Student deleted successfully.
```

### Invalid input and exit

Try a non-number menu choice, an invalid student ID, an age outside `1-120`, marks outside `0-100`, or a malformed email. The program shows a validation message and prompts again without crashing. Then select option 6:

```text
Choose an option: hello
Please enter a menu option from 1 to 6.
...
Choose an option: 6
Goodbye!
```

Each operation returns to the main menu. For a full CRUD check, add a student, view the list, search by the returned ID, update it, view it again, delete it, and search for that ID once more.
