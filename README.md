
# Bug Tracking and Management System

A web-based Bug Tracking and Management System developed using Java, Spring Boot, Spring Security, MySQL, and Thymeleaf. This application helps teams report, assign, track, and manage software bugs through role-based access control.

## Project Overview

The Bug Tracking System provides a centralized platform for managing software bugs. It allows Admins, Developers, and Testers to perform different operations based on their roles and permissions.

The system improves bug management by allowing users to report issues, assign bugs to developers, update bug statuses, and monitor progress.

## Technologies Used

### Backend
- Java 21
- Spring Boot 3.5.4
- Spring MVC
- Spring Data JPA
- Spring Security

### Frontend
- HTML
- CSS
- Bootstrap
- Thymeleaf

### Database
- MySQL 8

### Tools
- Eclipse IDE
- Visual Studio Code
- Maven
- Git and GitHub

## Features

### 1. Admin
- Manage users and their roles.
- Create, update, and delete projects.
- View all reported bugs.
- Assign bugs to developers.
- Edit bug details and update statuses.
- Delete bugs.
- Monitor overall bug management activities.

### 2. Developer
- View bugs assigned to them.
- View bugs reported by them.
- Report new bugs.
- Update the status of assigned bugs.
- Edit title, description, and priority of bugs they reported, when not assigned to themselves.

### 3. Tester
- Report new bugs.
- View bugs reported by them.
- Assign bugs to developers.
- Edit bug title, description, and priority.
- Close resolved bugs.
- Reopen closed bugs.

## Bug Status Workflow

New bugs are automatically created with the OPEN status.

The application supports the following statuses:

- OPEN
- IN_PROGRESS
- RESOLVED
- CLOSED

### Developer Workflow
OPEN → IN_PROGRESS → RESOLVED

### Tester Workflow
RESOLVED → CLOSED

CLOSED → OPEN (Reopen)

## Application Modules

- User Management
- Project Management
- Bug Reporting
- Bug Assignment
- Bug Status Management
- Role-Based Access Control
- Dashboard

## Project Structure

```text
BugTracker/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── BugTrackingSystem/
│   │   │       └── BugTracker/
│   │   │           ├── config/
│   │   │           ├── controller/
│   │   │           ├── entity/
│   │   │           ├── enumtype/
│   │   │           ├── repository/
│   │   │           ├── security/
│   │   │           ├── service/
│   │   │           └── serviceimpl/
│   │   └── resources/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── pom.xml
├── mvnw
└── README.md
```

## Database Configuration

1. Install and start MySQL.
2. Create a database:

```sql
CREATE DATABASE bugtracker;
```

3. Configure your MySQL database connection in `application.properties`.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bugtracker
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace the placeholder credentials with your local MySQL credentials.

**Important:** Never upload your actual database password or other sensitive credentials to GitHub.

## How to Run the Project

### Prerequisites
- Java 21
- Maven
- MySQL 8
- Git

### Steps

1. Clone the repository:

```bash
git clone https://github.com/pavi15032006/Spring-Boot-Bug-Tracking-System.git
```

2. Open the project in Eclipse or VS Code.

3. Configure your MySQL database credentials.

4. Run the application using Maven:

```bash
mvn spring-boot:run
```

Alternatively, on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

5. Open your browser:

```text
http://localhost:8089
```

## Future Enhancements

- Email notifications for bug assignments.
- Bug comments and activity history.
- Dashboard analytics and reports.
- Search and advanced filtering.
- File attachments for bug reports.

## Author

**Pavithra Pullagura**

B.Tech – Computer Science and Engineering (Data Science)

GitHub: https://github.com/pavi15032006

---

If you find this project useful, feel free to explore the repository!
