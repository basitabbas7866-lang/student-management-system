# Student Management System
A RESTful Student Management System built using Java, Spring Boot, Spring Data JPA, Hibernate, and MySQL.
This project provides REST APIs to manage student records with CRUD operations, pagination, sorting, searching, filtering, input validation, and centralized exception handling.
## Technologies Used
- **Language:** Java 24
- **Framework:** Spring Boot 4.2
- **Build Tool:** Gradle
- **Database:** MySQL 8
- **ORM:** Hibernate / Spring Data JPA
- **API Documentation:** Swagger UI / OpenAPI
- **Testing:** JUnit 5, Mockito, Spring Boot Test
- **API Testing:** Postman
- **Version Control:** Git and GitHub
## Features
- Create new student records.
- Retrieve all students and individual student details.
- Update existing student records.
- Delete student records.
- Search students by name and email.
- Search students using keywords.
- Filter students by age range.
- Pagination and sorting.
- Input validation using Jakarta Bean Validation.
- Duplicate email detection.
- Centralized exception handling.
- Proper HTTP status codes and error responses.
- API documentation using Swagger UI.
- Unit and integration testing.
- ## API Endpoints
Base URL: `http://localhost:8080/api/students`
| Method | Endpoint | Description |
|---|---|---|
| GET | `/` | Retrieve all students |
| GET | `/{id}` | Retrieve student by ID |
| POST | `/` | Create a student |
| PUT | `/{id}` | Update a student |
| DELETE | `/{id}` | Delete a student |
| GET | `/page` | Retrieve students with pagination and sorting |
| GET | `/search?name={name}` | Search by name |
| GET | `/search/email?email={email}` | Search by email |
| GET | `/search/keyword?keyword={keyword}` | Search using keywords |
| GET | `/filter?minAge={min}&maxAge={max}` | Filter by age range |
## API Documentation
Swagger UI:
`http://localhost:8080/swagger-ui/index.html`
OpenAPI JSON:
`http://localhost:8080/v3/api-docs`
## Database Configuration
1. Install and start MySQL.
2. Create a database:
```sql
CREATE DATABASE student_management;
```
3. Set the following environment variables before running the application:
**Windows PowerShell:**
```powershell
$env:DB_USERNAME="your_mysql_username"
$env:DB_PASSWORD="your_mysql_password"
```
4. The application reads database credentials from environment variables.
5. Refer to `src/main/resources/application.properties.example` for the configuration template.
**Note:** Actual database credentials are not included in this repository.
## How to Run the Project
### 1. Clone the repository
```bash
git clone https://github.com/basitabbas7866-lang/student-management-system.git
```
### 2. Navigate to the project directory
```bash
cd student-management-system
```
### 3. Configure database environment variables
Set `DB_USERNAME` and `DB_PASSWORD` as explained in the Database Configuration section.
### 4. Run the application
**Windows:**
```powershell
.\gradlew.bat bootRun
```
### 5. Access the application
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API base URL: http://localhost:8080/api/students
### 6. Run tests
```powershell
.\gradlew.bat test
```
## Project Structure
```text
src/
â”œâ”€â”€ main/
â”‚   â”œâ”€â”€ java/
â”‚   â”‚   â””â”€â”€ com/example/student_management_system/
â”‚   â”‚       â”œâ”€â”€ config/
â”‚   â”‚       â”œâ”€â”€ controller/
â”‚   â”‚       â”œâ”€â”€ dto/
â”‚   â”‚       â”œâ”€â”€ entity/
â”‚   â”‚       â”œâ”€â”€ exception/
â”‚   â”‚       â”œâ”€â”€ repository/
â”‚   â”‚       â””â”€â”€ service/
â”‚   â””â”€â”€ resources/
â””â”€â”€ test/
    â”œâ”€â”€ java/
    â””â”€â”€ resources/
```
## Learning Objectives
This project was developed to strengthen practical understanding of:
- Building RESTful APIs using Spring Boot.
- Layered architecture and separation of concerns.
- Database operations using Spring Data JPA.
- DTO-based request and response handling.
- Exception handling and validation.
- Pagination, sorting, and filtering.
- API testing and automated testing.
- Git and GitHub version control.
## Author
**Basit Abbas**
GitHub: [basitabbas7866-lang](https://github.com/basitabbas7866-lang)
