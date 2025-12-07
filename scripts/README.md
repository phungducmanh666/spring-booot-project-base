# Scripts

This folder contains utility scripts for the project.

## Available Scripts

### 🔄 rename-project.ps1

Automatically renames the entire project including package names, Maven configuration, and all code references.

**Usage:**
```powershell
.\scripts\rename-project.ps1 `
  -NewProjectName "my-service" `
  -NewGroupId "com.mycompany" `
  -NewArtifactId "my-service"
```

**Documentation:** [RENAME_GUIDE.md](RENAME_GUIDE.md)

---

### 🔄 rename-project.bat

Windows batch version of the rename script (same functionality as PowerShell version).

**Usage:**
```cmd
.\scripts\rename-project.bat my-service com.mycompany my-service
```

**Documentation:** [RENAME_GUIDE.md](RENAME_GUIDE.md)

---

### 🧪 test-authentication.bat

Windows batch script to test authentication endpoints.

**Usage:**
```cmd
.\scripts\test-authentication.bat
```

**Features:**
- Tests login endpoint
- Tests authenticated endpoints
- Tests role-based access
- Tests permission-based access

---

### 🧪 test-authentication-enhanced.bat

Enhanced version with better output formatting.

**Usage:**
```cmd
.\scripts\test-authentication-enhanced.bat
```

---

### 🧪 test-authentication.ps1

PowerShell version of authentication tests.

**Usage:**
```powershell
.\scripts\test-authentication.ps1
```

---

## Script Descriptions

| Script | Purpose | Platform |
|--------|---------|----------|
| `rename-project.ps1` | Rename entire project | Windows (PowerShell) |
| `rename-project.bat` | Rename entire project | Windows (CMD) |
| `test-authentication.bat` | Test auth endpoints | Windows (CMD) |
| `test-authentication-enhanced.bat` | Enhanced auth tests | Windows (CMD) |
| `test-authentication.ps1` | Auth tests (PowerShell) | Windows (PowerShell) |

## Requirements

- **PowerShell Scripts**: PowerShell 5.0+
- **Batch Scripts**: Windows CMD
- **curl**: Required for authentication test scripts

## Adding New Scripts

When adding new scripts:

1. Place them in this `scripts/` folder
2. Add documentation here
3. Make scripts executable (if needed)
4. Follow naming convention: `action-description.ext`
5. Include usage examples

## Related Documentation

- [Testing Guide](../docs/development/test-scripts.md)
- [Development Guide](../docs/development/getting-started.md)
