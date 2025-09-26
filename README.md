# Research Paper Management System - Backend

A Spring Boot REST API backend for managing research papers, users, and reviews.

## Features

- **User Management**: Registration, authentication, and role-based access control
- **Paper Management**: Submit, view, edit, and delete research papers
- **Review System**: Assign reviewers and manage paper reviews
- **File Upload**: Support for PDF file uploads
- **JWT Authentication**: Secure API endpoints with JWT tokens
- **MySQL Database**: Persistent data storage
- **CORS Support**: Frontend integration ready

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- MySQL 8.0
- JWT (JSON Web Tokens)
- Maven
- Lombok

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## Setup Instructions

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE journals;
```

### 2. Configuration

Update `src/main/resources/application.properties` with your MySQL credentials:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run

```bash
# Navigate to backend directory
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Papers
- `GET /api/papers` - Get all papers
- `POST /api/papers` - Create new paper
- `GET /api/papers/{id}` - Get paper by ID
- `PUT /api/papers/{id}` - Update paper
- `DELETE /api/papers/{id}` - Delete paper
- `GET /api/papers/my-papers` - Get current user's papers
- `GET /api/papers/status/{status}` - Get papers by status
- `GET /api/papers/search?q={query}` - Search papers

### Reviews
- `POST /api/reviews/paper/{paperId}` - Create review
- `PUT /api/reviews/{id}` - Update review
- `GET /api/reviews/my-reviews` - Get current user's reviews
- `GET /api/reviews/paper/{paperId}` - Get reviews for a paper
- `DELETE /api/reviews/{id}` - Delete review
- `POST /api/reviews/assign/{paperId}/{reviewerId}` - Assign reviewer

### Admin
- `GET /api/admin/users` - Get all users
- `GET /api/admin/users/{id}` - Get user by ID
- `PUT /api/admin/users/{id}` - Update user
- `DELETE /api/admin/users/{id}` - Delete user

### Statistics
- `GET /api/stats/admin` - Admin statistics
- `GET /api/stats/author` - Author statistics
- `GET /api/stats/reviewer` - Reviewer statistics

## User Roles

- **AUTHOR**: Can submit and manage their own papers
- **REVIEWER**: Can review assigned papers
- **ADMIN**: Full system access

## File Upload

Papers can be uploaded as PDF files. Files are stored in the `uploads/` directory.

## Security

- JWT-based authentication
- Role-based authorization
- Password encryption with BCrypt
- CORS configured for frontend integration

## Database Schema

The application uses JPA entities that automatically create the following tables:
- `users` - User information and authentication
- `papers` - Research papers
- `reviews` - Paper reviews

## Development

### Running Tests

```bash
mvn test
```

### Building for Production

```bash
mvn clean package
java -jar target/research-paper-management-0.0.1-SNAPSHOT.jar
```

## Frontend Integration

The backend is configured to work with the React frontend running on `http://localhost:5173`. CORS is enabled for this origin.

## Troubleshooting

1. **Database Connection Issues**: Ensure MySQL is running and credentials are correct
2. **Port Conflicts**: Change `server.port` in application.properties if 8080 is occupied
3. **File Upload Issues**: Ensure the `uploads/` directory exists and has write permissions

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request
# research-paper-backend
