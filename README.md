# 📚 Library Management System

A **production-ready, enterprise-grade Library Management System** built with modern technologies, demonstrating senior full-stack development skills.

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Angular 18 Frontend                       │
│  (Angular Material, Reactive Forms, Lazy Loading, SPA)      │
├─────────────────────────────────────────────────────────────┤
│                    REST API (HTTP/HTTPS)                     │
├─────────────────────────────────────────────────────────────┤
│                  Spring Boot 3.x Backend                     │
│  (REST Controllers, Services, Repositories, Security)       │
├─────────────────────────────────────────────────────────────┤
│              Spring Data JPA / Hibernate ORM                 │
├─────────────────────────────────────────────────────────────┤
│                    PostgreSQL Database                       │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 Technology Stack

### Backend
| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Core language |
| Spring Boot | 3.2.5 | Application framework |
| Spring Data JPA | 3.x | Database ORM |
| Spring Security | 6.x | Authentication & authorization |
| Hibernate | 6.x | JPA implementation |
| PostgreSQL | 16 | Production database |
| JWT (jjwt) | 0.12.5 | Token-based authentication |
| MapStruct | 1.5.5 | Entity-DTO mapping |
| Lombok | Latest | Boilerplate reduction |
| Swagger/OpenAPI | 2.5.0 | API documentation |
| Apache POI | 5.2.5 | Excel export |
| iText | 8.0.4 | PDF export |
| Maven | 3.9+ | Build tool |

### Frontend
| Technology | Version | Purpose |
|-----------|---------|---------|
| Angular | 18 | Frontend framework |
| Angular Material | 18 | UI component library |
| TypeScript | 5.4 | Language |
| RxJS | 7.8 | Reactive programming |
| Chart.js | 4.4 | Charts & analytics |
| ngx-toastr | Latest | Toast notifications |

### DevOps
| Technology | Purpose |
|-----------|---------|
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| Jenkins | CI/CD pipeline |
| Apache Tomcat | WAR deployment |

## 📋 Features

### User Roles
- **Admin**: Full system access, user management, reports
- **Librarian**: Book operations, issue/return, member management
- **Student**: Browse, search, reserve, borrow history

### Core Modules
- ✅ **Authentication** - JWT login, registration, refresh tokens, password management
- ✅ **Dashboard** - Analytics with stats, charts, and top borrowed books
- ✅ **Book Management** - Full CRUD with search, filter, pagination, cover images
- ✅ **Author Management** - CRUD with search
- ✅ **Category Management** - CRUD with search
- ✅ **Publisher Management** - CRUD with search
- ✅ **Student Management** - Register, edit, activate/deactivate
- ✅ **Book Issue/Return** - Issue, return, renew, fine calculation
- ✅ **Reservations** - Reserve, cancel, waiting list
- ✅ **Notifications** - Email notifications, due date reminders
- ✅ **Reports** - Excel export for issued, returned, overdue books & fines
- ✅ **Profile Management** - Update profile, change password

### Cross-cutting Features
- Soft delete & audit logging
- Optimistic locking (JPA @Version)
- Caching (Caffeine)
- Global exception handling
- Input validation
- Pagination & sorting
- Role-based authorization
- File upload for book covers

## 📁 Project Structure

```
library-management-system/
├── backend/                          # Spring Boot Backend
│   ├── src/main/java/com/library/management/
│   │   ├── config/                   # Configuration classes
│   │   ├── controller/               # REST Controllers
│   │   ├── dto/                      # Data Transfer Objects
│   │   │   ├── request/              # Request DTOs
│   │   │   └── response/             # Response DTOs
│   │   ├── entity/                   # JPA Entities
│   │   ├── exception/                # Custom exceptions & handler
│   │   ├── mapper/                   # MapStruct mappers
│   │   ├── repository/               # Spring Data repositories
│   │   ├── security/                 # JWT & Spring Security
│   │   ├── service/                  # Business logic
│   │   └── util/                     # Utility classes
│   ├── src/main/resources/
│   │   └── application.yml           # Application config
│   └── pom.xml                       # Maven dependencies
│
├── frontend/                         # Angular Frontend
│   ├── src/app/
│   │   ├── auth/                     # Authentication module
│   │   ├── books/                    # Book management
│   │   ├── authors/                  # Author management
│   │   ├── categories/               # Category management
│   │   ├── publishers/               # Publisher management
│   │   ├── students/                 # Student management
│   │   ├── issue-books/              # Issue/Return management
│   │   ├── reservations/             # Reservation management
│   │   ├── reports/                  # Report generation
│   │   ├── settings/                 # User profile
│   │   ├── users/                    # User management (admin)
│   │   └── shared/                   # Shared components
│   ├── angular.json
│   └── package.json
│
├── database/
│   └── init.sql                      # Schema + sample data
│
├── docker/
│   ├── Dockerfile.backend
│   ├── Dockerfile.frontend
│   ├── docker-compose.yml
│   ├── docker-compose.dev.yml
│   └── nginx.conf
│
├── jenkins/
│   └── Jenkinsfile                   # CI/CD pipeline
│
└── README.md
```

## 🛠️ Prerequisites

- **Java** 17 or later
- **Node.js** 18+ and npm
- **Angular CLI** 18 (`npm install -g @angular/cli`)
- **Maven** 3.9+
- **PostgreSQL** 14+
- **Docker** & Docker Compose (optional)
- **Apache Tomcat** 10+ (optional)

## 🔧 Setup Instructions

### 1. Clone the Repository
```bash
git clone https://github.com/your-org/library-management-system.git
cd library-management-system
```

### 2. Database Setup

#### Option A: Using Docker (Recommended)
```bash
docker-compose -f docker/docker-compose.dev.yml up -d
```

#### Option B: Manual PostgreSQL
```sql
CREATE DATABASE library_db;
-- Then run: psql -d library_db -f database/init.sql
```

### 3. Backend Setup

```bash
cd backend

# Build the project
mvn clean install -DskipTests

# Run with default profile
mvn spring-boot:run

# Or package as WAR
mvn clean package
```

### 4. Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
ng serve --open
```

### 5. Access the Application

| Service | URL | Credentials |
|---------|-----|-------------|
| **Frontend** | http://localhost:4200 | admin / password123 |
| **Backend API** | http://localhost:8080/library-api | |
| **Swagger UI** | http://localhost:8080/library-api/swagger-ui.html | |
| **API Docs** | http://localhost:8080/library-api/api-docs | |

### 6. Default Users

| Username | Password | Role |
|----------|----------|------|
| admin | password123 | ADMIN |
| librarian1 | password123 | LIBRARIAN |
| librarian2 | password123 | LIBRARIAN |
| student1 | password123 | STUDENT |
| student2 | password123 | STUDENT |
| student3 | password123 | STUDENT |

## 🐳 Docker Deployment

### Full Stack with Docker Compose

```bash
# Build and start all services
docker-compose -f docker/docker-compose.yml up -d --build

# View logs
docker-compose -f docker/docker-compose.yml logs -f

# Stop all services
docker-compose -f docker/docker-compose.yml down
```

### Individual Docker Builds

```bash
# Backend
docker build -f docker/Dockerfile.backend -t library-backend .

# Frontend
docker build -f docker/Dockerfile.frontend -t library-frontend .

# Run backend
docker run -p 8080:8080 --name library-backend library-backend

# Run frontend (with Nginx)
docker run -p 80:80 --name library-frontend library-frontend
```

## 🚢 Apache Tomcat Deployment

### 1. Build WAR
```bash
cd backend
mvn clean package
```

### 2. Deploy to Tomcat
```bash
# Copy WAR to Tomcat webapps
cp backend/target/library-management.war $TOMCAT_HOME/webapps/

# Start Tomcat
$TOMCAT_HOME/bin/startup.sh

# Access: http://localhost:8080/library-management
```

### 3. Tomcat Configuration
Add to `$TOMCAT_HOME/conf/tomcat-users.xml`:
```xml
<role rolename="manager-gui"/>
<role rolename="manager-script"/>
<user username="admin" password="admin" roles="manager-gui,manager-script"/>
```

## 🔄 Jenkins CI/CD Pipeline

### Pipeline Stages
1. **Checkout** - Pull source from Git
2. **Build Backend** - Compile Spring Boot with Maven
3. **Run Tests** - Execute JUnit & Mockito tests
4. **Build Frontend** - Compile Angular app
5. **Package** - Create WAR file
6. **Build Docker Images** - Containerize both apps
7. **Push to Registry** - (Optional) Push to Docker Hub
8. **Deploy** - Deploy to Tomcat or Docker
9. **Health Check** - Verify app health endpoint

### Setup Jenkins Pipeline
```bash
# In Jenkins UI:
# New Item → Pipeline → Pipeline from SCM
# Git URL: https://github.com/your-org/library-management-system.git
# Script Path: jenkins/Jenkinsfile
```

## 📊 API Documentation

Once running, access Swagger UI:
```
http://localhost:8080/library-api/swagger-ui.html
```

### Key API Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/login` | User login | No |
| POST | `/api/auth/register` | User registration | No |
| GET | `/api/dashboard` | Dashboard data | Yes |
| GET | `/api/books` | List books (paginated) | Yes |
| POST | `/api/books` | Create book | Admin/Librarian |
| GET | `/api/books/{id}` | Get book by ID | Yes |
| POST | `/api/issue` | Issue a book | Admin/Librarian |
| POST | `/api/issue/return/{id}` | Return a book | Admin/Librarian |
| GET | `/api/users` | List users | Admin |
| POST | `/api/reservations` | Reserve a book | Yes |

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
# Test reports: backend/target/surefire-reports/
```

### Frontend Tests
```bash
cd frontend
npm run test -- --watch=false --browsers=ChromeHeadless
```

## 🎯 Design Patterns & Principles

- **Layered Architecture**: Controller → Service → Repository
- **DTO Pattern**: Separate API contracts from entities
- **Builder Pattern**: Lombok @Builder for object creation
- **Strategy Pattern**: Spring Security role hierarchy
- **Singleton Pattern**: Spring beans (default scope)
- **Factory Pattern**: MapStruct mappers
- **Template Method Pattern**: JpaRepository
- **SOLID Principles**: Single responsibility, Open/Closed, Liskov, Interface segregation, Dependency injection
- **Clean Code**: Meaningful names, small methods, exception handling
- **RESTful Design**: Resource-oriented URLs, proper HTTP methods, status codes

## 🔒 Security

- JWT-based authentication with access & refresh tokens
- Password hashing with BCrypt
- Role-based authorization (ADMIN, LIBRARIAN, STUDENT)
- CORS configuration for frontend origin
- Account lockout after failed attempts
- Stateless session management
- SQL injection prevention via JPA

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the Apache 2.0 License.

## 👨‍💻 Author

**Senior Full Stack Developer**
- Java | Spring Boot | Angular | PostgreSQL
- Microservices | Cloud | DevOps
- 5+ years enterprise experience

---

Built with ❤️ using Spring Boot & Angular
