# Library Book Management System

A complete web-based Library Book Management System built with **Java Servlets**, **JSP**, and **XML** for data storage. The system manages books, users, and book issue/return records without requiring an external database server.

## 📋 Features

- **User Authentication**: Secure login system with role-based access (Librarian/Student)
- **Book Management**: Add, edit, delete, and search books
- **Book Issuance**: Issue books to students with automatic due date calculation (14 days)
- **Book Returns**: Return books with automatic fine calculation for overdue items ($1 per day)
- **Role-Based Dashboard**:
  - **Librarian Dashboard**: Full access to all book management features
  - **Student Dashboard**: View personal issued books and their status
- **XML-Based Persistence**: All data stored in XML files (no external database required)
- **Security**: Authentication filter prevents unauthorized access

## 🛠 Technology Stack

- **Backend**: Java Servlets, JSP
- **Data Persistence**: XML files with JAXB (Jakarta XML Binding)
- **Frontend**: JSP with JSTL (JSP Standard Tag Library) and EL (Expression Language)
- **Server**: Apache Tomcat 10+ (Jakarta EE 9+)

## 📦 Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK)**: Version 11 or higher
2. **Apache Tomcat**: Version 10.0 or higher (for Jakarta EE 9+ support)
3. **Build Tool** (Optional): Maven or Gradle (for dependency management)
4. **IDE** (Recommended): Eclipse, IntelliJ IDEA, or NetBeans

## 📁 Project Structure

```
javaProject/
├── src/
│   └── com/
│       ├── dao/              # Data Access Objects (XML persistence)
│       │   ├── BookDAO.java
│       │   ├── IssueDAO.java
│       │   └── UserDAO.java
│       ├── filters/          # Security filters
│       │   └── AuthenticationFilter.java
│       ├── models/           # Entity classes (POJOs)
│       │   ├── Book.java
│       │   ├── Books.java
│       │   ├── IssueRecord.java
│       │   ├── IssueRecords.java
│       │   ├── User.java
│       │   └── Users.java
│       ├── servlets/         # Controller servlets
│       │   ├── BookServlet.java
│       │   ├── IssueServlet.java
│       │   ├── LoginServlet.java
│       │   ├── LogoutServlet.java
│       │   └── ReturnServlet.java
│       └── util/             # Utility classes
│           └── DAOFactory.java
├── webapp/
│   ├── WEB-INF/
│   │   ├── data/             # XML data files
│   │   │   ├── books.xml
│   │   │   ├── issued.xml
│   │   │   └── users.xml
│   │   └── web.xml           # Web application configuration
│   ├── footer.jsp
│   ├── header.jsp
│   ├── index.jsp
│   ├── librarian_dashboard.jsp
│   ├── login.jsp
│   └── student_dashboard.jsp
└── README.md
```

## 🚀 Setup Instructions

### Step 1: Clone or Download the Project

```bash
# If using Git
git clone <repository-url>
cd javaProject
```

### Step 2: Configure Dependencies

Since JAXB was removed from JDK 11+, you need to add the following dependencies:

#### Option A: Using Maven

Create a `pom.xml` file in the project root:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.library</groupId>
    <artifactId>library-management-system</artifactId>
    <version>1.0.0</version>
    <packaging>war</packaging>
    
    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    
    <dependencies>
        <!-- Jakarta Servlet API -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>6.0.0</version>
            <scope>provided</scope>
        </dependency>
        
        <!-- Jakarta JSP API -->
        <dependency>
            <groupId>jakarta.servlet.jsp</groupId>
            <artifactId>jakarta.servlet.jsp-api</artifactId>
            <version>3.1.1</version>
            <scope>provided</scope>
        </dependency>
        
        <!-- JAXB API -->
        <dependency>
            <groupId>jakarta.xml.bind</groupId>
            <artifactId>jakarta.xml.bind-api</artifactId>
            <version>4.0.1</version>
        </dependency>
        
        <!-- JAXB Implementation -->
        <dependency>
            <groupId>org.glassfish.jaxb</groupId>
            <artifactId>jaxb-runtime</artifactId>
            <version>4.0.2</version>
        </dependency>
        
        <!-- JSTL API -->
        <dependency>
            <groupId>jakarta.servlet.jsp.jstl</groupId>
            <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
            <version>3.0.0</version>
        </dependency>
        
        <!-- JSTL Implementation -->
        <dependency>
            <groupId>org.glassfish.web</groupId>
            <artifactId>jakarta.servlet.jsp.jstl</artifactId>
            <version>3.0.1</version>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>11</source>
                    <target>11</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.3.2</version>
                <configuration>
                    <warSourceDirectory>webapp</warSourceDirectory>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

#### Option B: Manual Setup (Eclipse/IntelliJ)

1. Download the following JAR files and add them to `WEB-INF/lib/`:
   - `jakarta.xml.bind-api-4.0.1.jar`
   - `jaxb-runtime-4.0.2.jar`
   - `jakarta.servlet.jsp.jstl-api-3.0.0.jar`
   - `jakarta.servlet.jsp.jstl-3.0.1.jar`

2. In your IDE:
   - **Eclipse**: Right-click project → Properties → Java Build Path → Add JARs
   - **IntelliJ**: File → Project Structure → Libraries → Add JARs

### Step 3: Configure Tomcat Server

1. Download and install Apache Tomcat 10.x or higher
2. Configure the server in your IDE:
   - **Eclipse**: Window → Preferences → Server → Runtime Environments → Add → Apache Tomcat
   - **IntelliJ**: Run → Edit Configurations → Add → Tomcat Server → Local

### Step 4: Deploy and Run

#### Using IDE:
1. Right-click on the project
2. Select "Run on Server" or "Deploy to Tomcat"
3. Choose your configured Tomcat instance

#### Using Maven:
```bash
mvn clean package
# Copy the generated WAR file to Tomcat's webapps directory
cp target/library-management-system-1.0.0.war $CATALINA_HOME/webapps/
# Start Tomcat
$CATALINA_HOME/bin/startup.sh  # Linux/Mac
# or
%CATALINA_HOME%\bin\startup.bat  # Windows
```

#### Manual Deployment:
1. Export the project as a WAR file
2. Copy the WAR file to `$CATALINA_HOME/webapps/`
3. Start Tomcat server
4. Access the application at `http://localhost:8080/library-management-system/`

## 👤 Default Accounts

The system comes with pre-configured user accounts:

### Librarian Account
- **Username**: `librarian`
- **Password**: `admin123`
- **Access**: Full system access (book management, issue/return)

### Student Accounts
- **Username**: `student1`
- **Password**: `student123`
- **Access**: View own issued books

- **Username**: `student2`
- **Password**: `student123`
- **Access**: View own issued books

## 📚 Usage Guide

### For Librarians:

1. **Login**: Use the librarian credentials to access the dashboard
2. **Add Book**: Fill in the book details (ID, Title, Author, ISBN, Category) and click "Add Book"
3. **Search Books**: Use the search bar to find books by title or author
4. **Issue Book**: Enter Student ID and Book ID, then click "Issue Book"
   - Due date is automatically set to 14 days from issue date
5. **Return Book**: Enter Book ID and click "Return Book"
   - System automatically calculates fine if the book is overdue ($1 per day)
6. **Delete Book**: Click the "Delete" button next to any book in the table

### For Students:

1. **Login**: Use student credentials to access the dashboard
2. **View Issued Books**: See all books you've borrowed with:
   - Issue date
   - Due date
   - Return date (if returned)
   - Status (Issued/Returned)
   - Overdue indicator (if applicable)

## 🔒 Security Features

- **Authentication Filter**: Automatically redirects unauthenticated users to login page
- **Role-Based Access Control**: Prevents students from accessing librarian-only features
- **Session Management**: User sessions are maintained for authenticated access
- **Secure File Paths**: XML data files stored in `WEB-INF/data/` (not directly accessible via web)

## 📝 Data Storage

All data is stored in XML files located in `WEB-INF/data/`:

- **`users.xml`**: User accounts (librarians and students)
- **`books.xml`**: Book catalog with details and availability status
- **`issued.xml`**: Issue/return records with dates and student information

The XML files are automatically created and updated by the DAO classes using JAXB.

## 🔧 Troubleshooting

### Common Issues:

1. **JAXBException**: Make sure JAXB dependencies are properly added to the classpath
2. **JSTL tags not working**: Ensure JSTL JAR files are in `WEB-INF/lib/`
3. **404 Error**: Check that the WAR file is deployed correctly and Tomcat is running
4. **Session issues**: Verify that sessions are enabled in `web.xml`
5. **File not found**: Ensure the `WEB-INF/data/` directory exists and has write permissions

### Logs:

Check Tomcat logs at `$CATALINA_HOME/logs/` for detailed error messages.

## 🎨 UI Features

- **Modern Design**: Clean, responsive interface with gradient styling
- **User-Friendly**: Intuitive navigation and clear visual feedback
- **Status Indicators**: Color-coded book status (Available/Issued)
- **Responsive Tables**: Easy-to-read book and issue record displays

## 📄 License

This project is created for educational purposes. Feel free to modify and use as needed.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

## 📞 Support

For issues or questions, please check the troubleshooting section above or refer to the project documentation.

---

**Built with ❤️ using Java, Servlets, JSP, and XML**


