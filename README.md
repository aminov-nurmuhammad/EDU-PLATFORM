# 🎓 EDU-PLATFORM - Professional Online Education Platform

A comprehensive, production-ready Spring Boot application for online education with advanced features, professional architecture, and enterprise-grade security.

## ✨ **Features**

### 🔐 **Authentication & Security**
- **JWT-based Authentication** with access and refresh tokens
- **Role-based Access Control** (ADMIN, TEACHER, STUDENT)
- **Phone number verification** with OTP
- **Password strength validation** and secure password generation
- **Professional security utilities** for data masking and validation
- **Method-level security** with `@PreAuthorize` annotations
- **CORS configuration** for frontend integration

### 👥 **User Management**
- **Multi-role user system** (Admin, Teacher, Student)
- **Profile management** with image uploads
- **Teacher profiles** with ratings, job categories, and earnings
- **Student progress tracking** and course completion
- **Advanced user search** and filtering

### 📚 **Course Management**
- **Comprehensive course creation** with modules and lessons
- **Video lesson support** with progress tracking
- **Course categorization** and hashtags
- **Pricing and payment integration**
- **Course publishing workflow** with admin approval
- **Rating and review system**

### 💰 **Payment & Financial**
- **Mock payment processing** (ready for real integration)
- **Teacher earnings tracking** and balance management
- **Payout request system** for teachers
- **Transaction history** and detailed reporting
- **Multiple payment providers** support

### 📊 **Analytics & Reporting**
- **Platform-wide analytics** for admins
- **Teacher performance metrics** and earnings reports
- **Course engagement analytics** and progress tracking
- **Student learning analytics** and completion rates
- **Real-time statistics** and dashboard data

### 🔍 **Search & Discovery**
- **Advanced search functionality** across courses, teachers, and users
- **Filtering and sorting** options
- **Search result summaries** and categorization
- **Quick search** for teachers and courses

### 📱 **Communication & Notifications**
- **Mock SMS service** for OTP and notifications
- **Email service** for course updates and confirmations
- **In-app notifications** system
- **Chat system** between users (basic implementation)

### 🛠 **Developer Experience**
- **Comprehensive Swagger documentation** with OpenAPI 3
- **Professional exception handling** with detailed error responses
- **Validation utilities** for data integrity
- **File upload utilities** with type and size validation
- **Date/time utilities** for consistent formatting
- **Security utilities** for common operations

## 🏗 **Architecture**

### **Professional Package Structure**
```
src/main/java/org/example/
├── config/          # Application configuration
├── controller/      # REST API controllers
├── entity/          # JPA entities
├── enums/           # Enumeration classes
├── exception/       # Custom exceptions and handlers
├── mapper/          # Object mapping utilities
├── repository/      # Data access layer
├── response/        # DTOs and response objects
├── security/        # Security configuration and JWT
├── service/         # Business logic layer
└── util/            # Utility classes
```

### **Key Design Patterns**
- **Repository Pattern** for data access
- **Service Layer Pattern** for business logic
- **DTO Pattern** for data transfer
- **Mapper Pattern** for object transformation
- **Builder Pattern** for object creation
- **Strategy Pattern** for different implementations

## 🛠 **Technology Stack**

### **Core Framework**
- **Spring Boot 3.5.4** - Main application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **Spring Validation** - Input validation

### **Database & ORM**
- **PostgreSQL** - Primary database
- **Hibernate** - ORM framework
- **JPA** - Data access abstraction

### **Security & Authentication**
- **JWT (JSON Web Tokens)** - Stateless authentication
- **BCrypt** - Password hashing
- **Spring Security** - Security framework

### **Documentation & API**
- **OpenAPI 3** - API documentation
- **Swagger UI** - Interactive API explorer
- **SpringDoc** - OpenAPI integration

### **Utilities & Tools**
- **Lombok** - Code generation and boilerplate reduction
- **Maven** - Build tool and dependency management
- **SLF4J** - Logging framework

## 🚀 **Getting Started**

### **Prerequisites**
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Git

### **Installation**

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd EDU-PLATFORM
   ```

2. **Configure database**
   - Create PostgreSQL database: `pdp_final_project`
   - Update `application.properties` with your database credentials

3. **Build the project**
   ```bash
   ./mvnw clean compile
   ```

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Access the application**
   - **API Documentation**: http://localhost:8080/swagger-ui.html
   - **Application**: http://localhost:8080

### **Configuration**

#### **Database Configuration**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pdp_final_project
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=create
```

#### **JWT Configuration**
```properties
app.jwt.secret=your_jwt_secret_key_here_make_it_long_and_secure
app.jwt.access-token-expiration=15
app.jwt.refresh-token-expiration=10080
```

#### **File Upload Configuration**
```properties
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

## 📚 **API Documentation**

### **Response Conventions**

- **201 Created**: resource creation endpoints (e.g., course create, module add, top-up, payout request)
- **200 OK**: read endpoints and action endpoints returning `SuccessResponse` with a `message`
- **Error format**: centralized `GlobalExceptionHandler` returns `ErrorResponse` with `error`, `message`, `errorCode`, and optional `validationErrors`

### **Authentication Endpoints**
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh access token
- `POST /api/auth/verify-phone` - Phone verification
- `POST /api/auth/reset-password` - Password reset

### **User Management**
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update user profile
- `GET /api/users/search` - Search users
- `GET /api/users/{id}` - Get user by ID

### **Course Management**
- `GET /api/courses` - List all courses
- `POST /api/courses` - Create new course
- `GET /api/courses/{id}` - Get course details
- `PUT /api/courses/{id}` - Update course
- `DELETE /api/courses/{id}` - Delete course
- `POST /api/courses/{id}/publish` - Publish course

### **Teacher Management**
- `GET /api/teachers` - List all teachers
- `GET /api/teachers/{id}` - Get teacher profile
- `POST /api/teachers/profile` - Create teacher profile
- `PUT /api/teachers/profile` - Update teacher profile

### **Payment & Financial**
- `POST /api/payments/top-up` - Top up balance
- `GET /api/payments/balance` - Get balance
- `GET /api/payments/transactions` - Get transaction history
- `POST /api/payments/payout-request` - Request payout

### **Analytics & Reporting**
- `GET /api/analytics/platform` - Platform analytics
- `GET /api/analytics/teacher/{id}` - Teacher analytics
- `GET /api/analytics/course/{id}` - Course analytics

## 🔒 **Security Features**

### **Authentication**
- JWT-based stateless authentication
- Access and refresh token mechanism
- Token expiration and refresh handling
- Secure password hashing with BCrypt

### **Authorization**
- Role-based access control (RBAC)
- Method-level security annotations
- URL-based security configuration
- Custom access denied handlers

### **Data Protection**
- Input validation and sanitization
- SQL injection prevention
- XSS protection
- Sensitive data masking

### **Security Utilities**
- Password strength validation
- Secure random token generation
- Data masking for sensitive information
- File upload security validation

## 🧪 **Mock Services**

The application includes mock implementations for external services:

### **SMS Service**
- In-memory OTP storage
- Phone verification simulation
- Mock SMS sending

### **Payment Service**
- Mock payment processing
- Transaction simulation
- Balance management

### **File Storage Service**
- Mock file upload URLs
- File validation
- Storage simulation

### **Email Service**
- Mock email sending
- Email templates
- Delivery simulation

### **Notification Service**
- In-app notifications
- Notification storage
- Real-time simulation

## 📊 **Database Schema**

### **Core Entities**
- **User** - Base user information
- **TeacherProfile** - Teacher-specific data
- **Course** - Course information and metadata
- **Module** - Course modules
- **Lesson** - Individual lessons
- **CoursePurchase** - Course enrollment records
- **PaymentTransaction** - Payment records
- **PayoutRequest** - Teacher payout requests

### **Supporting Entities**
- **JobCategory** - Teacher job categories
- **SubCategory** - Course subcategories
- **LessonProgress** - Student progress tracking
- **Chat** - Messaging system
- **ChatParticipant** - Chat participants

## 🚀 **Deployment**

### **Production Considerations**
- Use production-grade database
- Configure proper JWT secrets
- Set up SSL/TLS certificates
- Configure proper logging
- Set up monitoring and health checks
- Use environment-specific configurations

### **Docker Support**
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/edu-platform-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### **Environment Variables**
```bash
export SPRING_PROFILES_ACTIVE=production
export DATABASE_URL=your_production_db_url
export JWT_SECRET=your_production_jwt_secret
```

## 🤝 **Contributing**

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 **License**

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 **Support**

For support and questions:
- Create an issue in the repository
- Check the API documentation
- Review the code comments and documentation

## 🎯 **Roadmap**

### **Future Enhancements**
- Real-time video streaming
- Advanced analytics dashboard
- Mobile app support
- Multi-language support
- Advanced payment gateways
- AI-powered course recommendations
- Live tutoring sessions
- Certificate generation
- Advanced reporting tools

---

**Built with ❤️ using Spring Boot and modern Java technologies**
