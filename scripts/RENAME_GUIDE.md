# Rename Project Script - Usage Guide

## Overview

This script automates the process of renaming your Spring Boot project, including:
- Maven group ID, artifact ID, and project name
- Java package names
- All references in code and documentation
- Directory structure

## Prerequisites

- PowerShell 5.0 or higher
- Project must be a Maven-based Spring Boot project
- Backup your project before running (recommended)

## Usage

### PowerShell Version

```powershell
.\scripts\rename-project.ps1 `
  -NewProjectName "my-awesome-service" `
  -NewGroupId "com.mycompany" `
  -NewArtifactId "awesome-service"
```

### Batch Version

```cmd
.\scripts\rename-project.bat my-awesome-service com.mycompany awesome-service
```

Or with custom package name:

```cmd
.\scripts\rename-project.bat my-awesome-service com.mycompany awesome-service com.mycompany.awesome
```

### With Custom Package Name (PowerShell)

```powershell
.\scripts\rename-project.ps1 `
  -NewProjectName "my-awesome-service" `
  -NewGroupId "com.mycompany" `
  -NewArtifactId "awesome-service"
```

### With Custom Package Name

```powershell
.\scripts\rename-project.ps1 `
  -NewProjectName "my-awesome-service" `
  -NewGroupId "com.mycompany" `
  -NewArtifactId "awesome-service" `
  -NewPackageName "com.mycompany.awesome"
```

## Parameters

| Parameter | Required | Description | Example |
|-----------|----------|-------------|---------|
| `NewProjectName` | Yes | New project display name | `my-awesome-service` |
| `NewGroupId` | Yes | New Maven group ID | `com.mycompany` |
| `NewArtifactId` | Yes | New Maven artifact ID | `awesome-service` |
| `NewPackageName` | No | New Java package name | `com.mycompany.awesome` |

**Note**: If `NewPackageName` is not provided, it will be auto-generated from `GroupId.ArtifactId` (e.g., `com.mycompany.awesomeservice`).

## What Gets Updated

### 1. Maven Configuration
- `pom.xml` - groupId, artifactId, name

### 2. Spring Boot Configuration
- `application.yml` - application name
- `.env.example` - APP_NAME variable

### 3. Java Source Code
- Package declarations in all `.java` files
- Import statements
- Directory structure (package folders)

### 4. Documentation
- `README.md`
- All files in `docs/` folder

### 5. Directory Structure
- Renames package directories
- Moves all Java files to new package structure
- Cleans up old directories

## Example

### Before
```
Group ID: com.datn
Artifact ID: services-v2
Package: com.datn.servicesv2
Project Name: services-v2
```

### Command
```powershell
.\scripts\rename-project.ps1 `
  -NewProjectName "user-management-service" `
  -NewGroupId "com.acme" `
  -NewArtifactId "user-service"
```

### After
```
Group ID: com.acme
Artifact ID: user-service
Package: com.acme.userservice
Project Name: user-management-service
```

## Step-by-Step Process

1. **Confirmation**
   - Script shows current and new configuration
   - Asks for confirmation before proceeding

2. **Update pom.xml**
   - Changes groupId, artifactId, and name

3. **Update application.yml**
   - Changes application name

4. **Update .env.example**
   - Changes APP_NAME

5. **Update Java Files**
   - Updates package declarations
   - Updates import statements

6. **Update Documentation**
   - Updates README.md
   - Updates all docs/*.md files

7. **Rename Directories**
   - Creates new package structure
   - Moves all Java files
   - Removes old package directories

## Post-Rename Steps

After running the script, you need to:

### 1. Update .env File
```env
APP_NAME=your-new-project-name
```

### 2. Rebuild Project
```bash
mvn clean install
```

### 3. Update IDE Configuration
- **IntelliJ IDEA**: File → Invalidate Caches / Restart
- **VS Code**: Reload window (Ctrl+Shift+P → "Reload Window")

### 4. Commit Changes
```bash
git add .
git commit -m "refactor: rename project to <new-name>"
```

## Troubleshooting

### Issue: "Execution of scripts is disabled"

**Solution**: Enable script execution
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

### Issue: Files not found

**Solution**: Run script from project root directory
```powershell
cd path\to\user-service
.\scripts\rename-project.ps1 ...
```

### Issue: Package directories not renamed

**Solution**: 
1. Check if files are open in IDE
2. Close IDE
3. Run script again
4. Reopen IDE

### Issue: Build fails after rename

**Solution**:
```bash
# Clean Maven cache
mvn clean

# Delete target directory
rm -rf target

# Rebuild
mvn clean install
```

## Safety Features

- ✅ Confirmation prompt before making changes
- ✅ Shows current and new configuration
- ✅ Color-coded output for easy tracking
- ✅ Error handling for each operation
- ✅ Detailed summary of changes

## Limitations

- Does not update Git remote URLs
- Does not update database names
- Does not update Docker image names
- Does not update Kubernetes manifests

You'll need to update these manually if applicable.

## Best Practices

1. **Backup First**
   ```bash
   git commit -am "backup before rename"
   ```

2. **Close IDE**
   - Close your IDE before running script
   - Reopen after script completes

3. **Test After Rename**
   ```bash
   mvn clean test
   mvn spring-boot:run
   ```

4. **Update Related Files**
   - Docker Compose files
   - Kubernetes manifests
   - CI/CD pipelines
   - Documentation

## Example Output

```
========================================
  Project Rename Script
========================================

Current Configuration:
  Project Name: services-v2
  Group ID: com.datn
  Artifact ID: services-v2
  Package: com.datn.servicesv2

New Configuration:
  Project Name: user-service
  Group ID: com.acme
  Artifact ID: user-service
  Package: com.acme.userservice

Do you want to proceed? (yes/no): yes

Starting rename process...

[1/7] Updating pom.xml...
  ✓ Updated: pom.xml

[2/7] Updating application.yml...
  ✓ Updated: src\main\resources\application.yml

[3/7] Updating .env.example...
  ✓ Updated: .env.example

[4/7] Updating package declarations in Java files...
  Updated 76 references in Java files

[5/7] Updating README.md...
  ✓ Updated: README.md

[6/7] Updating documentation files...
  Updated 24 references in documentation files

[7/7] Renaming package directories...
  Moving main source files...
    ✓ Moved: ServicesV2Application.java
    ✓ Moved: UserService.java
    ...
  Cleaning up old package directories...
    ✓ Removed: src\main\java\com

========================================
  Rename Complete!
========================================

Summary:
  ✓ Updated pom.xml
  ✓ Updated application.yml
  ✓ Updated .env.example
  ✓ Updated Java package declarations
  ✓ Updated README.md
  ✓ Updated documentation files
  ✓ Renamed package directories

Next Steps:
  1. Update your .env file with new APP_NAME
  2. Rebuild the project: mvn clean install
  3. Update your IDE project configuration
  4. Commit the changes to git

Done! 🎉
```

## Support

If you encounter issues:
1. Check the troubleshooting section
2. Review the script output for errors
3. Restore from backup if needed
4. Open an issue on GitHub

## Related Documentation

- [Project Structure](../docs/development/project-structure.md)
- [Getting Started](../docs/development/getting-started.md)
- [Contributing Guide](../CONTRIBUTING.md)
