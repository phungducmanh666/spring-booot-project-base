# Contributing to User Service Template

Thank you for your interest in contributing! This document provides guidelines for contributing to this project.

## 🤝 How to Contribute

### Reporting Bugs

1. Check if the bug has already been reported in [Issues](https://github.com/your-repo/issues)
2. If not, create a new issue with:
   - Clear title and description
   - Steps to reproduce
   - Expected vs actual behavior
   - Environment details (OS, Java version, etc.)
   - Code samples or error messages

### Suggesting Features

1. Check existing feature requests
2. Create a new issue with:
   - Clear use case
   - Proposed solution
   - Alternative solutions considered
   - Impact on existing functionality

### Pull Requests

1. **Fork** the repository
2. **Create a branch** from `main`
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Make your changes**
   - Follow coding standards
   - Add tests
   - Update documentation
4. **Commit** with clear messages
   ```bash
   git commit -m "feat: add user profile endpoint"
   ```
5. **Push** to your fork
   ```bash
   git push origin feature/your-feature-name
   ```
6. **Open a Pull Request**

## 📝 Coding Standards

### Java Code Style

- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Use meaningful variable and method names
- Keep methods small and focused (< 50 lines)
- Add Javadoc for public APIs
- Use Lombok to reduce boilerplate

### Example:
```java
/**
 * Creates a new user in the system.
 *
 * @param request User creation request
 * @return Created user response
 * @throws BusinessException if username already exists
 */
@Transactional
public UserResponse createUser(UserRequest request) {
    // Implementation
}
```

### Naming Conventions

- **Classes**: PascalCase (`UserService`, `AuthController`)
- **Methods**: camelCase (`createUser`, `validateToken`)
- **Constants**: UPPER_SNAKE_CASE (`MAX_LOGIN_ATTEMPTS`)
- **Packages**: lowercase (`com.datn.servicesv2.service`)

### Error Handling

- Use custom exceptions from `exception` package
- Include error codes for all business errors
- Provide meaningful error messages

```java
// Good
throw new ResourceNotFoundException(
    ErrorCode.RES_001,
    "User not found",
    "User with ID " + id + " does not exist"
);

// Bad
throw new RuntimeException("User not found");
```

## 🧪 Testing

### Unit Tests

- Write tests for all business logic
- Use JUnit 5 and Mockito
- Aim for > 80% code coverage
- Test both success and failure cases

```java
@Test
void shouldCreateUserSuccessfully() {
    // Given
    UserRequest request = createValidRequest();
    
    // When
    UserResponse response = userService.createUser(request);
    
    // Then
    assertNotNull(response.getId());
    assertEquals(request.getUsername(), response.getUsername());
}
```

### Integration Tests

- Test complete workflows
- Use `@SpringBootTest`
- Test with real database (H2 for tests)

## 📚 Documentation

### Code Documentation

- Add Javadoc for public classes and methods
- Include examples in documentation
- Document complex algorithms

### User Documentation

- Update relevant guides in `docs/`
- Add examples for new features
- Update API documentation
- Keep README.md current

## 🔄 Git Workflow

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation only
- `style`: Code style (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding tests
- `chore`: Maintenance tasks

**Examples:**
```
feat(auth): add refresh token support

Implement refresh token endpoint to allow users to obtain
new access tokens without re-authenticating.

Closes #123
```

```
fix(user): prevent duplicate email registration

Add unique constraint check before creating user.

Fixes #456
```

### Branch Naming

- `feature/` - New features
- `fix/` - Bug fixes
- `docs/` - Documentation updates
- `refactor/` - Code refactoring
- `test/` - Test additions

Examples:
- `feature/add-refresh-token`
- `fix/login-validation-error`
- `docs/update-api-guide`

## ✅ Pull Request Checklist

Before submitting a PR, ensure:

- [ ] Code follows style guidelines
- [ ] All tests pass (`mvn test`)
- [ ] New tests added for new features
- [ ] Documentation updated
- [ ] Commit messages follow convention
- [ ] No merge conflicts
- [ ] PR description explains changes
- [ ] Related issues referenced

## 🚀 Development Setup

1. **Prerequisites**
   - Java 17+
   - Maven 3.6+
   - SQL Server or H2
   - IDE (IntelliJ IDEA recommended)

2. **Clone and Setup**
   ```bash
   git clone <repository-url>
   cd user-service
   cp .env.example .env
   # Edit .env with your configuration
   ```

3. **Build**
   ```bash
   mvn clean install
   ```

4. **Run Tests**
   ```bash
   mvn test
   ```

5. **Run Application**
   ```bash
   mvn spring-boot:run
   ```

## 📞 Getting Help

- 💬 Ask questions in [Discussions](https://github.com/your-repo/discussions)
- 📧 Email: support@example.com
- 📖 Check [Documentation](docs/README.md)

## 📜 Code of Conduct

- Be respectful and inclusive
- Welcome newcomers
- Focus on constructive feedback
- Respect different viewpoints

## 🎯 Priority Areas

We especially welcome contributions in:

- [ ] Additional authentication strategies (OAuth2, SAML)
- [ ] Rate limiting implementation
- [ ] Caching layer
- [ ] Performance optimizations
- [ ] Additional test coverage
- [ ] Documentation improvements

## 🙏 Recognition

Contributors will be recognized in:
- README.md contributors section
- Release notes
- Project documentation

Thank you for contributing! 🎉
