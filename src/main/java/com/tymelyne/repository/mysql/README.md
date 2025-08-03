# MySQL Repository Implementation

This package contains MySQL repository implementations using Spring's JdbcTemplate for the Tymelyne application.

## 📁 Structure

```
mysql/
├── BaseRepository.java                    # Base repository interface
├── UserRepository.java                    # User repository interface
├── ClassroomRepository.java              # Classroom repository interface
├── SchoolRepository.java                 # School repository interface
├── ClassroomMemberRepository.java        # ClassroomMember repository interface
├── SchoolMemberRepository.java           # SchoolMember repository interface
├── impl/                                 # Implementation classes
│   ├── UserRepositoryImpl.java
│   ├── ClassroomRepositoryImpl.java
│   ├── SchoolRepositoryImpl.java
│   ├── ClassroomMemberRepositoryImpl.java
│   └── SchoolMemberRepositoryImpl.java
└── README.md                             # This file
```

## 🚀 Setup Instructions

### 1. Install MySQL

Download and install MySQL from [https://dev.mysql.com/downloads/](https://dev.mysql.com/downloads/)

### 2. Create Database

```sql
CREATE DATABASE tymelyne;
USE tymelyne;
```

### 3. Run Schema Script

Execute the SQL script located at `src/main/resources/sql/mysql-schema.sql`:

```bash
mysql -u root -p tymelyne < src/main/resources/sql/mysql-schema.sql
```

### 4. Configure Application

Update `src/main/resources/application-mysql.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tymelyne
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 5. Add MySQL Dependency

Add MySQL connector to your `build.gradle`:

```gradle
dependencies {
    implementation 'mysql:mysql-connector-java:8.0.33'
    implementation 'org.springframework.boot:spring-boot-starter-jdbc'
}
```

### 6. Run Application with MySQL Profile

```bash
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

## 🔧 Repository Features

### BaseRepository<T, ID>
- `save(T entity)` - Create new entity
- `update(T entity)` - Update existing entity
- `findById(ID id)` - Find by primary key
- `findAll()` - Get all entities
- `deleteById(ID id)` - Delete by primary key
- `existsById(ID id)` - Check existence
- `count()` - Count total entities

### UserRepository
- Basic CRUD operations
- `findByEmail(String email)`
- `findByEmailAndIsActive(String email, boolean isActive)`
- `existsByEmail(String email)`
- `findByIsActive(boolean isActive)`
- `findByUserRole(UserRole userRole)`
- `findByPhoneNumber(String phoneNumber)`
- `updateLastLoginAt(String userId, Long lastLoginAt)`
- `deactivateUser(String userId)`
- `activateUser(String userId)`

### ClassroomRepository
- Basic CRUD operations
- `findBySchoolId(String schoolId)`
- `findBySchoolIdAndGradeAndSection(String schoolId, String grade, String section)`
- `findByGrade(String grade)`
- `findByCreatorId(String creatorId)`
- `updateStudentsCount(String classroomId, Long studentsCount)`
- `addMemberToClassroom(String classroomId, String memberId)`
- `removeMemberFromClassroom(String classroomId, String memberId)`
- `getClassroomMemberIds(String classroomId)`
- `existsBySchoolIdAndGradeAndSection(String schoolId, String grade, String section)`

### SchoolRepository
- Basic CRUD operations
- `findByName(String name)`
- `findBySchoolType(SchoolType schoolType)`
- `findByPrincipalId(String principalId)`
- `findByCreatorId(String creatorId)`
- `findByCity(String city)`
- `findByState(String state)`
- `findByAffiliated(boolean affiliated)`
- `updatePrincipal(String schoolId, String principalId)`
- `addClassroomToSchool(String schoolId, String classroomId)`
- `removeClassroomFromSchool(String schoolId, String classroomId)`
- `addMemberToSchool(String schoolId, String memberId)`
- `removeMemberFromSchool(String schoolId, String memberId)`
- `getSchoolClassroomIds(String schoolId)`
- `getSchoolMemberIds(String schoolId)`

### ClassroomMemberRepository
- Basic CRUD operations
- `findByClassroomId(String classroomId)`
- `findByUserId(String userId)`
- `findByUserIdAndClassroomId(String userId, String classroomId)`
- `findByClassroomIdAndRole(String classroomId, UserRole role)`
- `findByClassroomIdAndInactive(String classroomId, boolean inactive)`
- `existsByUserIdAndClassroomId(String userId, String classroomId)`
- `updateMemberRole(String memberId, UserRole role)`
- `deactivateMember(String memberId)`
- `activateMember(String memberId)`
- `deleteByUserIdAndClassroomId(String userId, String classroomId)`
- `countActiveMembers(String classroomId)`
- `countByClassroomIdAndRole(String classroomId, UserRole role)`

### SchoolMemberRepository
- Basic CRUD operations
- `findBySchoolId(String schoolId)`
- `findByUserId(String userId)`
- `findByUserIdAndSchoolId(String userId, String schoolId)`
- `findBySchoolIdAndRole(String schoolId, UserRole role)`
- `findBySchoolIdAndInactive(String schoolId, boolean inactive)`
- `existsByUserIdAndSchoolId(String userId, String schoolId)`
- `updateMemberRole(String memberId, UserRole role)`
- `deactivateMember(String memberId)`
- `activateMember(String memberId)`
- `deleteByUserIdAndSchoolId(String userId, String schoolId)`
- `countActiveMembers(String schoolId)`
- `countBySchoolIdAndRole(String schoolId, UserRole role)`

## 💡 Usage Examples

### Injecting Repositories

```java
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public User createUser(User user) {
        return userRepository.save(user);
    }
    
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
```

### Creating a School with Classrooms

```java
@Service
public class SchoolService {
    
    @Autowired
    private SchoolRepository schoolRepository;
    
    @Autowired
    private ClassroomRepository classroomRepository;
    
    public School createSchoolWithClassrooms(School school, List<Classroom> classrooms) {
        // Save school
        School savedSchool = schoolRepository.save(school);
        
        // Save classrooms
        for (Classroom classroom : classrooms) {
            classroom.setSchoolId(savedSchool.getId());
            Classroom savedClassroom = classroomRepository.save(classroom);
            schoolRepository.addClassroomToSchool(savedSchool.getId(), savedClassroom.getId());
        }
        
        return savedSchool;
    }
}
```

## 🔍 Error Handling

All repository implementations include comprehensive error handling with logging. Exceptions are caught and either:
- Returned as `Optional.empty()` for find operations
- Returned as `false` for boolean operations
- Thrown as `RuntimeException` for critical operations

## 📊 Database Schema

The MySQL schema includes:
- **users** - User information with roles and status
- **schools** - School information with address and metadata
- **classrooms** - Classroom information linked to schools
- **school_members** - Many-to-many relationship between users and schools
- **classroom_members** - Many-to-many relationship between users and classrooms

All tables include appropriate indexes for optimal query performance.

## 🔧 Configuration

The repositories are configured to work with:
- Spring Boot 2.x+
- MySQL 8.0+
- JdbcTemplate for database operations
- Profile-based configuration (`mysql` profile)

## 🚨 Important Notes

1. **Profile Activation**: Use `--spring.profiles.active=mysql` to activate MySQL repositories
2. **Transaction Management**: Consider adding `@Transactional` annotations for complex operations
3. **Connection Pooling**: HikariCP is configured for optimal connection management
4. **Data Types**: List fields are stored as comma-separated strings in MySQL
5. **Foreign Keys**: Proper foreign key constraints are defined for data integrity
