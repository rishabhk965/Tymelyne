# Tymelyne Authentication Module

A comprehensive authentication and user management module for the Tymelyne microservice ecosystem.

## 🎯 **Features**

- **User Registration**: Email-based registration with validation
- **Secure Authentication**: BCrypt password hashing and JWT tokens
- **Account Security**: Failed login tracking and account lockout
- **Password Validation**: Strong password requirements
- **Token Management**: JWT generation, validation, and role-based tokens
- **User Management**: Profile management and user operations

## 📦 **Module Structure**

```
tymelyne-auth/
├── src/main/java/com/tymelyne/auth/
│   ├── config/           # Configuration classes
│   │   ├── AuthModuleConfig.java
│   │   ├── JwtConfig.java
│   │   ├── SecurityConfig.java
│   │   └── GlobalExceptionHandler.java
│   ├── controller/       # REST controllers
│   │   ├── AuthController.java
│   │   └── UserController.java
│   ├── dtos/            # Data Transfer Objects
│   │   ├── AuthResponseDto.java
│   │   ├── UserLoginRequestDto.java
│   │   ├── UserRegistrationRequestDto.java
│   │   └── UserResponseDto.java
│   ├── repository/      # MongoDB repositories
│   │   ├── UserRepository.java
│   │   └── UserAuthRepository.java
│   └── service/         # Business logic services
│       ├── AuthService.java
│       ├── JwtService.java
│       ├── PasswordService.java
│       └── UserService.java
└── build.gradle         # Module dependencies
```

## 🔐 **Security Features**

### **Password Security**
- BCrypt hashing with strength 12
- Password strength validation (uppercase, lowercase, digit, special char)
- Minimum 8 characters, maximum 128 characters

### **Account Protection**
- Failed login attempt tracking
- Account lockout after 5 failed attempts
- 30-minute lockout duration
- Automatic unlock after timeout

### **JWT Token Security**
- HS512 signature algorithm
- 24-hour token expiration
- Role-based token generation
- Secure token validation

## 🚀 **API Endpoints**

### **User Registration**
```http
POST /api/users/register
Content-Type: application/json

{
  "email": "user@example.com",
  "name": "John Doe",
  "phoneNumber": "+1234567890",
  "password": "SecurePass123!",
  "confirmPassword": "SecurePass123!"
}
```

### **User Login**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

### **Token Validation**
```http
POST /api/auth/validate?token=<jwt_token>
```

### **Logout**
```http
POST /api/auth/logout
```

## 🛠 **Configuration**

### **JWT Configuration**
```properties
jwt.secret=your-secret-key
jwt.expiration=86400
jwt.issuer=tymelyne
```

### **MongoDB Configuration**
```properties
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=tymelyne
```

## 📊 **Database Collections**

### **Users Collection**
```json
{
  "_id": "ObjectId",
  "email": "string (unique)",
  "name": "string",
  "phoneNumber": "string",
  "isActive": "boolean",
  "createdAt": "datetime",
  "updatedAt": "datetime",
  "lastLoginAt": "datetime"
}
```

### **User Auth Collection**
```json
{
  "_id": "ObjectId",
  "userId": "string (unique)",
  "passwordHash": "string",
  "salt": "string",
  "failedLoginAttempts": "number",
  "lastFailedLoginAt": "datetime",
  "isLocked": "boolean",
  "lockedUntil": "datetime",
  "passwordChangedAt": "datetime",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

## 🔧 **Usage in Other Modules**

### **Dependency**
```gradle
dependencies {
    api project(':tymelyne-auth')
}
```

### **Service Injection**
```java
@Autowired
private AuthService authService;

@Autowired
private JwtService jwtService;

@Autowired
private UserService userService;
```

### **Example Usage**
```java
// Validate token
boolean isValid = authService.validateToken(token);

// Get user from token
Optional<User> user = authService.getUserFromToken(token);

// Generate role-specific token
String roleToken = jwtService.generateTokenWithRole(userId, email, role);
```

## 🧪 **Testing**

```bash
# Build the module
./gradlew :tymelyne-auth:build

# Run tests
./gradlew :tymelyne-auth:test
```

## 🔄 **Integration**

This module is designed to be:
- **Standalone**: Can be used independently
- **Modular**: Easy to integrate with other modules
- **Extensible**: Ready for future enhancements (OTP, OAuth, etc.)
- **Secure**: Following security best practices

## 🚀 **Future Enhancements**

- OTP-based authentication
- OAuth2 integration
- Multi-factor authentication
- Password reset functionality
- Email verification
- Social login integration
