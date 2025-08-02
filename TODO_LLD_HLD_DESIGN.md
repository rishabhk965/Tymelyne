# TymeLyne - Educational Timeline Platform
## TODO: High Level Design (HLD) & Low Level Design (LLD)

## 📋 **Project Vision**
A tool where users can register to see their educational timeline. Users start as Students, can create classrooms (groups), invite classmates, teachers, and manage their educational journey from grades 1-12. Each classroom acts like a group chat with memories, content sharing, and educational resources.

## 🏗️ **High Level Design (HLD)**

### **System Overview**
```
┌─────────────────────────────────────────────────────────────┐
│                    TymeLyne Platform                        │
├─────────────────────────────────────────────────────────────┤
│  Web/Mobile Client ↔ API Gateway ↔ Microservices          │
│                                                             │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │   User      │ │ Classroom   │ │ Content     │          │
│  │ Management  │ │ Management  │ │ Management  │          │
│  │  Service    │ │   Service   │ │   Service   │          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
│                                                             │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐          │
│  │Notification │ │   Media     │ │   Timeline  │          │
│  │  Service    │ │  Service    │ │   Service   │          │
│  └─────────────┘ └─────────────┘ └─────────────┘          │
└─────────────────────────────────────────────────────────────┘
```

### **Core Components**
1. **User Management Service** - Authentication, profiles, roles
2. **Classroom Management Service** - Schools, classrooms, memberships
3. **Content Management Service** - Posts, media, documents
4. **Timeline Service** - Educational journey tracking
5. **Notification Service** - Invitations, updates, alerts
6. **Media Service** - File uploads, video links, images

### **Technology Stack**
- **Backend**: Spring Boot (Java)
- **Database**: MongoDB (Current), PostgreSQL (Recommended for relational data)
- **Authentication**: JWT
- **Message Queue**: Apache Kafka (for notifications)
- **Cache**: Redis
- **File Storage**: AWS S3 or similar
- **API**: RESTful APIs

## 🎯 **Low Level Design (LLD)**

### **1. Core Domain Models**

#### **User Hierarchy (Strategy + Factory Pattern)**
```
User (Abstract Base)
├── Student
├── Teacher  
├── Principal
└── Admin
```

#### **School Hierarchy (Composite Pattern)**
```
EducationalInstitution (Abstract)
├── School
│   ├── Classroom (Grade 1-12)
│   │   ├── ClassroomMember
│   │   └── ClassroomContent
│   └── SchoolAdmin
└── University (Future Extension)
```

### **2. Detailed Entity Design**

#### **User Management Domain**

**User (Abstract Base Class)**
```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
public abstract class User {
    @Id
    private UUID userId;
    private String email;
    private String name;
    private String profilePicture;
    private LocalDate dateOfBirth;
    private LocalDateTime registrationDate;
    private Boolean isActive;
    private UserType userType;
    
    // Abstract methods
    public abstract boolean canCreateClassroom();
    public abstract boolean canInviteMembers();
    public abstract List<String> getPermissions();
    
    // Common methods
    public void updateProfile(ProfileData data) { }
    public void deactivate() { }
}
```

**Student (Extends User)**
```java
@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {
    private String studentId;
    private Integer currentGrade;
    private Integer graduationYear;
    
    @OneToMany(mappedBy = "student")
    private List<SchoolMembership> schools;
    
    @OneToMany(mappedBy = "student")
    private List<ClassroomMembership> classrooms;
    
    public Classroom createClassroom(UUID schoolId, ClassroomData data) { }
    public void joinClassroom(UUID classroomId, String inviteCode) { }
    public Timeline getEducationalTimeline() { }
}
```

**Teacher (Extends User)**
```java
@Entity
@DiscriminatorValue("TEACHER")
public class Teacher extends User {
    private String teacherId;
    private List<Subject> subjects;
    private List<Qualification> qualifications;
    private Integer experienceYears;
    
    @OneToMany(mappedBy = "teacher")
    private List<ClassroomMembership> classrooms;
    
    public void acceptTeachingInvitation(UUID classroomId) { }
    public LectureVideo uploadLecture(UUID classroomId, LectureData data) { }
    public void gradeAssignment(UUID assignmentId, Grade grade) { }
}
```

**Principal (Extends User)**
```java
@Entity
@DiscriminatorValue("PRINCIPAL")
public class Principal extends User {
    private String principalId;
    private DateRange tenure;
    
    @OneToMany(mappedBy = "principal")
    private List<School> schools;
    
    public void manageSchool(UUID schoolId) { }
    public void appointTeacher(UUID teacherId, UUID schoolId) { }
    public void approveClassroom(UUID classroomId) { }
}
```

#### **School Management Domain**

**School**
```java
@Entity
public class School {
    @Id
    private UUID schoolId;
    private String name;
    private Address address;
    private Integer establishedYear;
    private SchoolType schoolType; // PRIMARY, SECONDARY, HIGH_SCHOOL
    
    @ManyToOne
    private Principal principal;
    
    @OneToMany(mappedBy = "school")
    private List<Classroom> classrooms;
    
    @ManyToMany
    private List<Teacher> teachers;
    
    public Classroom addClassroom(ClassroomData data) { }
    public void assignPrincipal(Principal principal) { }
    public List<Classroom> getClassroomsByGrade(Integer grade) { }
}
```

**Classroom**
```java
@Entity
public class Classroom {
    @Id
    private UUID classroomId;
    
    @ManyToOne
    private School school;
    
    private Integer grade;
    private String section;
    private String academicYear;
    
    @ManyToOne
    private Student creator; // Admin of the classroom
    
    @OneToMany(mappedBy = "classroom")
    private List<ClassroomMember> members;
    
    @ManyToMany
    private List<Teacher> teachers;
    
    @OneToMany(mappedBy = "classroom")
    private List<ClassroomContent> content;
    
    private ClassroomSettings settings;
    
    public ClassroomMember addMember(User user, ClassroomRole role) { }
    public void removeMember(UUID userId) { }
    public void transferAdminRights(UUID newAdminId) { }
    public ClassroomContent postContent(ContentData data) { }
    public Invitation inviteUser(String email, ClassroomRole role) { }
}
```

**ClassroomMember**
```java
@Entity
public class ClassroomMember {
    @Id
    private UUID memberId;
    
    @ManyToOne
    private Classroom classroom;
    
    @ManyToOne
    private User user;
    
    private ClassroomRole role; // ADMIN, MEMBER, TEACHER
    private LocalDateTime joinedDate;
    private Boolean isActive;
    
    public void promoteToAdmin() { }
    public void changeRole(ClassroomRole newRole) { }
    public void leave() { }
}
```

#### **Content Management Domain**

**ClassroomContent (Abstract Base)**
```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "content_type")
public abstract class ClassroomContent {
    @Id
    private UUID contentId;
    
    @ManyToOne
    private Classroom classroom;
    
    @ManyToOne
    private User author;
    
    private String title;
    private LocalDateTime createdDate;
    private ContentType contentType;
    private Boolean isVisible;
    
    public abstract void render();
    public void edit(ContentData newData) { }
    public void delete() { }
    public void share(List<UUID> userIds) { }
}
```

**Post (Extends ClassroomContent)**
```java
@Entity
@DiscriminatorValue("POST")
public class Post extends ClassroomContent {
    private String text;
    
    @OneToMany(mappedBy = "post")
    private List<Attachment> attachments;
    
    @OneToMany(mappedBy = "post")
    private List<Like> likes;
    
    @OneToMany(mappedBy = "post")
    private List<Comment> comments;
    
    public Comment addComment(String text, User author) { }
    public void like(UUID userId) { }
    public void unlike(UUID userId) { }
}
```

**LectureVideo (Extends ClassroomContent)**
```java
@Entity
@DiscriminatorValue("LECTURE")
public class LectureVideo extends ClassroomContent {
    private String videoUrl;
    private Subject subject;
    private Duration duration;
    private String description;
    
    @ManyToOne
    private Teacher teacher;
    
    public void updateVideoLink(String newUrl) { }
    public void addDescription(String description) { }
}
```

**Memory (Extends ClassroomContent)**
```java
@Entity
@DiscriminatorValue("MEMORY")
public class Memory extends ClassroomContent {
    private String description;
    private LocalDate eventDate;
    private List<String> tags;
    
    @OneToMany(mappedBy = "memory")
    private List<Image> images;
    
    public void addImage(ImageData imageData) { }
    public void tagMembers(List<UUID> userIds) { }
}
```

### **3. Design Patterns Implementation**

#### **Strategy Pattern - User Role Behavior**
```java
public interface UserRoleStrategy {
    boolean canCreateClassroom();
    boolean canInviteMembers();
    boolean canUploadContent();
    boolean canManageMembers();
    List<String> getPermissions();
}

public class StudentRoleStrategy implements UserRoleStrategy {
    public boolean canCreateClassroom() { return true; }
    public boolean canInviteMembers() { return true; }
    // ... other implementations
}

public class TeacherRoleStrategy implements UserRoleStrategy {
    public boolean canCreateClassroom() { return false; }
    public boolean canInviteMembers() { return false; }
    public boolean canUploadContent() { return true; }
    // ... other implementations
}
```

#### **Factory Pattern - User Creation**
```java
public interface UserFactory {
    User createUser(UserType userType, UserData userData);
}

public class UserFactoryImpl implements UserFactory {
    public User createUser(UserType userType, UserData userData) {
        switch(userType) {
            case STUDENT: return new Student(userData);
            case TEACHER: return new Teacher(userData);
            case PRINCIPAL: return new Principal(userData);
            default: throw new IllegalArgumentException("Invalid user type");
        }
    }
}
```

#### **Observer Pattern - Notifications**
```java
public interface ClassroomObserver {
    void onMemberJoined(ClassroomMember member);
    void onContentPosted(ClassroomContent content);
    void onMemberLeft(ClassroomMember member);
    void onAdminTransferred(UUID oldAdminId, UUID newAdminId);
}

public class NotificationService implements ClassroomObserver {
    public void onMemberJoined(ClassroomMember member) {
        // Send notification to all classroom members
    }
    
    public void onContentPosted(ClassroomContent content) {
        // Notify relevant users about new content
    }
}

public class TimelineService implements ClassroomObserver {
    public void onMemberJoined(ClassroomMember member) {
        // Update user's educational timeline
    }
}
```

#### **Command Pattern - Classroom Actions**
```java
public interface ClassroomCommand {
    void execute();
    void undo();
}

public class InviteMemberCommand implements ClassroomCommand {
    private UUID classroomId;
    private String email;
    private ClassroomRole role;
    
    public void execute() {
        // Send invitation logic
    }
    
    public void undo() {
        // Cancel invitation logic
    }
}

public class TransferAdminCommand implements ClassroomCommand {
    private UUID classroomId;
    private UUID currentAdminId;
    private UUID newAdminId;
    
    public void execute() {
        // Transfer admin rights logic
    }
    
    public void undo() {
        // Revert admin rights logic
    }
}
```

### **4. Service Layer Architecture**

#### **User Service**
```java
@Service
public class UserService {
    public User registerUser(UserRegistrationData userData, UserType userType);
    public AuthToken authenticateUser(LoginCredentials credentials);
    public User updateProfile(UUID userId, ProfileData profileData);
    public Timeline getUserTimeline(UUID userId);
    public List<User> searchUsers(SearchCriteria criteria);
    public void deactivateUser(UUID userId);
}
```

#### **Classroom Service**
```java
@Service
public class ClassroomService {
    public Classroom createClassroom(UUID creatorId, UUID schoolId, ClassroomData data);
    public ClassroomMember joinClassroom(UUID userId, UUID classroomId, String inviteCode);
    public Invitation inviteToClassroom(UUID classroomId, String email, ClassroomRole role);
    public boolean transferAdmin(UUID classroomId, UUID currentAdminId, UUID newAdminId);
    public List<ClassroomMember> getClassroomMembers(UUID classroomId);
    public ClassroomContent postContent(UUID classroomId, UUID authorId, ContentData content);
    public void removeClassroomMember(UUID classroomId, UUID memberId);
    public List<Classroom> getUserClassrooms(UUID userId);
}
```

#### **School Service**
```java
@Service
public class SchoolService {
    public School createSchool(SchoolData schoolData);
    public boolean assignPrincipal(UUID schoolId, UUID principalId);
    public List<Classroom> getSchoolClassrooms(UUID schoolId);
    public List<School> searchSchools(SearchCriteria criteria);
    public void updateSchoolInfo(UUID schoolId, SchoolData data);
}
```

#### **Timeline Service**
```java
@Service
public class TimelineService {
    public Timeline getEducationalTimeline(UUID userId);
    public TimelineEvent addTimelineEvent(UUID userId, EventData event);
    public List<ClassroomMembership> getClassroomHistory(UUID userId);
    public List<Achievement> getUserAchievements(UUID userId);
}
```

#### **Content Service**
```java
@Service
public class ContentService {
    public ClassroomContent createContent(UUID classroomId, UUID authorId, ContentData data);
    public void updateContent(UUID contentId, ContentData newData);
    public void deleteContent(UUID contentId);
    public List<ClassroomContent> getClassroomContent(UUID classroomId, ContentFilter filter);
    public void likeContent(UUID contentId, UUID userId);
    public Comment addComment(UUID contentId, UUID userId, String text);
}
```

### **5. Database Schema Design**

#### **Core Tables**
```sql
-- Users table with inheritance
CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    user_type VARCHAR(50) NOT NULL,
    profile_picture VARCHAR(500),
    date_of_birth DATE,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    profile_data JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Schools table
CREATE TABLE schools (
    school_id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address JSONB,
    established_year INTEGER,
    school_type VARCHAR(50) NOT NULL,
    principal_id UUID REFERENCES users(user_id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Classrooms table
CREATE TABLE classrooms (
    classroom_id UUID PRIMARY KEY,
    school_id UUID REFERENCES schools(school_id),
    grade INTEGER NOT NULL,
    section VARCHAR(10),
    academic_year VARCHAR(20) NOT NULL,
    creator_id UUID REFERENCES users(user_id) NOT NULL,
    settings JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Classroom memberships (many-to-many)
CREATE TABLE classroom_members (
    member_id UUID PRIMARY KEY,
    classroom_id UUID REFERENCES classrooms(classroom_id),
    user_id UUID REFERENCES users(user_id),
    role VARCHAR(50) NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(classroom_id, user_id)
);

-- Content table with polymorphism
CREATE TABLE classroom_content (
    content_id UUID PRIMARY KEY,
    classroom_id UUID REFERENCES classrooms(classroom_id),
    author_id UUID REFERENCES users(user_id),
    content_type VARCHAR(50) NOT NULL,
    title VARCHAR(255),
    content_data JSONB NOT NULL,
    is_visible BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Invitations table
CREATE TABLE invitations (
    invitation_id UUID PRIMARY KEY,
    classroom_id UUID REFERENCES classrooms(classroom_id),
    inviter_id UUID REFERENCES users(user_id),
    email VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    invite_code VARCHAR(100) UNIQUE,
    status VARCHAR(50) DEFAULT 'PENDING',
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Timeline events
CREATE TABLE timeline_events (
    event_id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(user_id),
    event_type VARCHAR(50) NOT NULL,
    event_data JSONB NOT NULL,
    event_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### **6. API Design**

#### **RESTful Endpoints**

**User Management**
```
POST   /api/v1/users/register
POST   /api/v1/users/login
GET    /api/v1/users/{userId}
PUT    /api/v1/users/{userId}
GET    /api/v1/users/{userId}/timeline
GET    /api/v1/users/search?q={query}
```

**School Management**
```
POST   /api/v1/schools
GET    /api/v1/schools/{schoolId}
PUT    /api/v1/schools/{schoolId}
GET    /api/v1/schools/search?q={query}
GET    /api/v1/schools/{schoolId}/classrooms
```

**Classroom Management**
```
POST   /api/v1/classrooms
GET    /api/v1/classrooms/{classroomId}
PUT    /api/v1/classrooms/{classroomId}
DELETE /api/v1/classrooms/{classroomId}

GET    /api/v1/classrooms/{classroomId}/members
POST   /api/v1/classrooms/{classroomId}/members
DELETE /api/v1/classrooms/{classroomId}/members/{memberId}
PUT    /api/v1/classrooms/{classroomId}/admin/{newAdminId}

GET    /api/v1/classrooms/{classroomId}/content
POST   /api/v1/classrooms/{classroomId}/content
PUT    /api/v1/classrooms/{classroomId}/content/{contentId}
DELETE /api/v1/classrooms/{classroomId}/content/{contentId}
```

**Invitation Management**
```
POST   /api/v1/invitations
GET    /api/v1/invitations/{invitationId}
PUT    /api/v1/invitations/{invitationId}/accept
PUT    /api/v1/invitations/{invitationId}/decline
GET    /api/v1/users/{userId}/invitations
```

**Content Management**
```
POST   /api/v1/content/{contentId}/like
DELETE /api/v1/content/{contentId}/like
POST   /api/v1/content/{contentId}/comments
GET    /api/v1/content/{contentId}/comments
```

### **7. SOLID Principles Implementation**

#### **Single Responsibility Principle (SRP)**
- **UserService**: Only handles user-related operations
- **ClassroomService**: Only handles classroom-related operations
- **ContentService**: Only handles content-related operations
- Each entity class has a single, well-defined purpose

#### **Open/Closed Principle (OCP)**
- **User hierarchy**: New user types (e.g., Counselor, Librarian) can be added without modifying existing code
- **Content types**: New content types (e.g., Assignment, Quiz) can be added by extending ClassroomContent
- **Role strategies**: New role behaviors can be added without changing existing role implementations

#### **Liskov Substitution Principle (LSP)**
- All User subclasses (Student, Teacher, Principal) can be used interchangeably where User is expected
- All ClassroomContent subclasses maintain the base class contract
- Role strategy implementations are interchangeable

#### **Interface Segregation Principle (ISP)**
- **Role-specific interfaces**: CanCreateClassroom, CanInviteMembers, CanUploadContent
- **Content-specific interfaces**: Likeable, Commentable, Shareable
- **Observer interfaces**: Separate interfaces for different types of notifications

#### **Dependency Inversion Principle (DIP)**
- Services depend on repository interfaces, not concrete implementations
- High-level modules (services) don't depend on low-level modules (repositories)
- Both depend on abstractions (interfaces)

### **8. Scalability Considerations**

#### **Horizontal Scaling**
- **Microservices architecture**: Each service can be scaled independently
- **Database sharding**: Shard by school_id or region for better performance
- **Load balancing**: Distribute requests across multiple service instances
- **CDN**: Use CDN for static content (images, videos, documents)

#### **Caching Strategy**
- **Redis for session management**: Store JWT tokens and user sessions
- **Classroom member lists**: Cache frequently accessed member lists
- **Timeline data**: Cache user timelines for faster retrieval
- **Content metadata**: Cache content lists and metadata

#### **Event-Driven Architecture**
- **Apache Kafka**: For inter-service communication and event streaming
- **Async processing**: Handle notifications and timeline updates asynchronously
- **Event sourcing**: Maintain audit trails for important actions
- **CQRS**: Separate read and write models for better performance

#### **Performance Optimizations**
- **Database indexing**: Index on frequently queried fields (user_id, classroom_id, school_id)
- **Pagination**: Implement pagination for large data sets
- **Lazy loading**: Load related entities only when needed
- **Connection pooling**: Use connection pools for database connections

### **9. Security Considerations**

#### **Authentication & Authorization**
- **JWT tokens**: For stateless authentication
- **Role-based access control**: Different permissions for different user types
- **Invitation-based registration**: Users can only join classrooms via invitations
- **Admin controls**: Classroom admins can manage members and content

#### **Data Protection**
- **Input validation**: Validate all user inputs
- **SQL injection prevention**: Use parameterized queries
- **XSS protection**: Sanitize user-generated content
- **File upload security**: Validate file types and sizes

#### **Privacy**
- **Data encryption**: Encrypt sensitive data at rest and in transit
- **User consent**: Get user consent for data processing
- **Data retention**: Implement data retention policies
- **Right to deletion**: Allow users to delete their accounts and data

### **10. Implementation Phases**

#### **Phase 1: Core Foundation (MVP)**
- [ ] User registration and authentication
- [ ] Basic user profiles (Student, Teacher, Principal)
- [ ] School creation and management
- [ ] Basic classroom creation and joining
- [ ] Simple invitation system

#### **Phase 2: Content & Communication**
- [ ] Classroom content posting (text posts)
- [ ] Basic chat functionality
- [ ] Image sharing
- [ ] Like and comment system
- [ ] Notification system

#### **Phase 3: Advanced Features**
- [ ] Video lecture uploads
- [ ] Memory sharing with tagging
- [ ] Educational timeline
- [ ] Advanced search functionality
- [ ] Mobile app development

#### **Phase 4: Analytics & Insights**
- [ ] User engagement analytics
- [ ] Classroom activity insights
- [ ] Educational progress tracking
- [ ] Recommendation system
- [ ] Advanced reporting

### **11. Testing Strategy**

#### **Unit Testing**
- Test all service methods
- Test entity business logic
- Test utility functions
- Aim for 80%+ code coverage

#### **Integration Testing**
- Test API endpoints
- Test database operations
- Test service interactions
- Test external integrations

#### **End-to-End Testing**
- Test complete user workflows
- Test classroom creation and joining
- Test content sharing workflows
- Test invitation and notification flows

### **12. Monitoring & Observability**

#### **Logging**
- Structured logging with correlation IDs
- Log all important business events
- Log performance metrics
- Log security events

#### **Metrics**
- Application performance metrics
- Business metrics (user registrations, classroom creations)
- System metrics (CPU, memory, disk usage)
- Database performance metrics

#### **Alerting**
- Set up alerts for critical errors
- Monitor system health
- Track SLA compliance
- Alert on security incidents

---

## 🚀 **Next Steps**

1. **Review and validate** this design with stakeholders
2. **Set up development environment** with required tools and frameworks
3. **Create database schema** and initial migration scripts
4. **Implement core entities** starting with User hierarchy
5. **Build authentication system** with JWT
6. **Develop basic CRUD operations** for schools and classrooms
7. **Implement invitation system** for classroom joining
8. **Add content management** features
9. **Build notification system** for real-time updates
10. **Develop frontend** application (web/mobile)

This comprehensive design provides a solid foundation for building the TymeLyne educational timeline platform while maintaining scalability, maintainability, and extensibility.
