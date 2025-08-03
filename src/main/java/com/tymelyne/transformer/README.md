# Tymelyne Transformers

This package contains transformer classes for converting between DTOs and Entity beans in the Tymelyne application.

## 📁 Structure

```
transformer/
├── BaseTransformer.java                      # Base transformer interface
├── UserTransformer.java                      # User ↔ UserDto
├── UserRoleSessionTransformer.java           # UserRoleSession ↔ UserRoleSessionDto
├── auth/
│   └── UserAuthTransformer.java              # UserAuth ↔ UserAuthDto
├── batches/
│   └── ClassroomTransformer.java             # Classroom ↔ ClassroomDto
├── content/
│   ├── PostTransformer.java                  # Post ↔ PostDto
│   ├── LectureTransformer.java               # Lecture ↔ LectureDto
│   └── MemoryTransformer.java                # Memory ↔ MemoryDto
├── institutes/
│   ├── SchoolTransformer.java                # School ↔ SchoolDto
│   └── UniversityTransformer.java            # University ↔ UniversityDto
├── members/
│   ├── ClassroomMemberTransformer.java       # ClassroomMember ↔ ClassroomMemberDto
│   └── SchoolMemberTransformer.java          # SchoolMember ↔ SchoolMemberDto

└── README.md                                 # This file
```

## 🔧 Base Transformer Interface

All transformers implement `BaseTransformer<D, E>` which provides:

- `E dtoToEntity(D dto)` - Transform DTO to Entity
- `D entityToDto(E entity)` - Transform Entity to DTO
- `List<E> dtosToEntities(List<D> dtos)` - Transform list of DTOs to entities
- `List<D> entitiesToDtos(List<E> entities)` - Transform list of entities to DTOs

## 🚀 Usage Examples

### Basic Transformation

```java
@Service
public class UserService {
    
    @Autowired
    private UserTransformer userTransformer;
    
    public UserDto createUser(UserDto userDto) {
        // Transform DTO to Entity
        User user = userTransformer.dtoToEntityForCreation(userDto);
        
        // Save entity (repository call)
        User savedUser = userRepository.save(user);
        
        // Transform back to DTO
        return userTransformer.entityToDto(savedUser);
    }
}
```

### List Transformation

```java
@Service
public class SchoolService {
    
    @Autowired
    private SchoolTransformer schoolTransformer;
    
    public List<SchoolDto> getAllSchools() {
        List<School> schools = schoolRepository.findAll();
        return schoolTransformer.entitiesToDtos(schools);
    }
}
```

### Specialized Methods

```java
@Service
public class ClassroomService {
    
    @Autowired
    private ClassroomTransformer classroomTransformer;
    
    public ClassroomDto createClassroom(ClassroomDto dto) {
        // Use creation-specific transformation
        Classroom classroom = classroomTransformer.dtoToEntityForCreation(dto);
        Classroom saved = classroomRepository.save(classroom);
        return classroomTransformer.entityToDto(saved);
    }
    
    public ClassroomDto updateClassroom(String id, ClassroomDto dto) {
        Classroom existing = classroomRepository.findById(id).orElseThrow();
        
        // Use update-specific transformation
        Classroom updated = classroomTransformer.updateEntityFromDto(existing, dto);
        Classroom saved = classroomRepository.save(updated);
        
        return classroomTransformer.entityToDto(saved);
    }
}
```

## 📋 Transformer Features

### 🔄 Standard Transformations
All transformers provide basic DTO ↔ Entity conversion with proper field mapping.

### 🆕 Creation Methods
- `dtoToEntityForCreation()` - Prepares entity for creation (sets ID to null, timestamps, defaults)
- Example: `userTransformer.dtoToEntityForCreation(userDto)`

### 🔄 Update Methods
- `dtoToEntityForUpdate()` - Preserves creation timestamps and immutable fields
- `updateEntityFromDto()` - Updates only modifiable fields
- Example: `schoolTransformer.updateEntityFromDto(existingSchool, schoolDto)`

### 📊 Summary Methods
- `entityToSummaryDto()` - Creates DTOs with essential fields only (for lists, search results)
- Example: `classroomTransformer.entityToSummaryDto(classroom)`

### 🔒 Security Methods
- `entityToSafeDto()` - Removes sensitive information (passwords, etc.)
- Example: `userAuthTransformer.entityToSafeDto(userAuth)`

### 🎯 Specialized Methods
- **UserRoleSession**: Session management, time tracking
- **RolePermissionMapping**: Permission management, role operations
- **Members**: Status updates, role changes

## 🔗 Enum Handling

All transformers now use common enums directly from the `tymelyne-beans` module:

```java
// Direct enum usage - no transformation needed
UserRole role = dto.getUserRole();
entity.setUserRole(role);

// ContentType, SchoolType, and other enums work the same way
ContentType contentType = dto.getContentType();
entity.setContentType(contentType);
```

## 🏗️ Dependency Injection

All transformers are Spring components and can be injected:

```java
@Service
public class MyService {

    @Autowired
    private UserTransformer userTransformer;

    @Autowired
    private SchoolTransformer schoolTransformer;

    @Autowired
    private ClassroomMemberTransformer classroomMemberTransformer;

    // Use transformers...
}
```

## 🔍 Complex Transformations

### Nested Objects
Transformers handle nested objects automatically:

```java
// School contains Address and enums
SchoolDto dto = schoolTransformer.entityToDto(school);
// Address is automatically transformed
// SchoolType enum is used directly (no conversion needed)
```

### Relationships
Transformers handle inheritance and composition:

```java
// ClassroomMember extends Member
ClassroomMemberDto dto = classroomMemberTransformer.entityToDto(classroomMember);
// All Member fields + ClassroomMember-specific fields are transformed

// School contains Address
SchoolDto dto = schoolTransformer.entityToDto(school);
// Address is automatically transformed within the School transformer
```

## ⚡ Performance Considerations

1. **Null Safety**: All transformers handle null inputs gracefully
2. **Lazy Loading**: Transformers don't trigger lazy loading - ensure entities are properly loaded
3. **List Processing**: Use batch transformation methods for better performance
4. **Caching**: Consider caching for frequently used transformations

## 🛡️ Error Handling

Transformers are designed to be safe:

- **Null Input**: Returns null for null input
- **Missing Fields**: Handles missing or null fields gracefully
- **Enum Conversion**: Safe enum conversion with null checks
- **Collection Handling**: Properly handles null and empty collections

## 🔧 Customization

### Adding New Fields
When adding fields to entities or DTOs:

1. Update the corresponding transformer
2. Add field mapping in both directions
3. Consider creation/update method impacts
4. Update summary methods if needed

### Custom Logic
Transformers can include business logic:

```java
public User dtoToEntityForCreation(UserDto dto) {
    User user = dtoToEntity(dto);
    if (user != null) {
        user.setId(null);
        user.setCreatedAt(System.currentTimeMillis());
        user.setActive(true); // Default to active
    }
    return user;
}
```

## 📝 Best Practices

1. **Use Specific Methods**: Use creation/update specific methods when appropriate
2. **Handle Nulls**: Always check for null before transformation
3. **Preserve Immutable Fields**: Don't overwrite creation timestamps, IDs in updates
4. **Security**: Use safe methods for sensitive data
5. **Performance**: Use summary methods for list operations
6. **Testing**: Test all transformation paths thoroughly

## 🧪 Testing

Example test structure:

```java
@ExtendWith(MockitoExtension.class)
class UserTransformerTest {
    
    @InjectMocks
    private UserTransformer userTransformer;
    
    @Mock
    private EnumTransformer enumTransformer;
    
    @Test
    void shouldTransformDtoToEntity() {
        // Test DTO to Entity transformation
    }
    
    @Test
    void shouldTransformEntityToDto() {
        // Test Entity to DTO transformation
    }
    
    @Test
    void shouldHandleNullInput() {
        // Test null safety
    }
}
```

The transformers provide a clean, type-safe way to convert between your API layer (DTOs) and persistence layer (Entities) while maintaining separation of concerns and enabling proper data validation and security.
