# Rename Project Script
# This script renames the project by updating all references in code and configuration files

param(
    [Parameter(Mandatory=$true)]
    [string]$NewProjectName,
    
    [Parameter(Mandatory=$true)]
    [string]$NewGroupId,
    
    [Parameter(Mandatory=$true)]
    [string]$NewArtifactId,
    
    [string]$NewPackageName = ""
)

# Colors for output
$Green = "Green"
$Yellow = "Yellow"
$Red = "Red"
$Cyan = "Cyan"

Write-Host "`n========================================" -ForegroundColor $Cyan
Write-Host "  Project Rename Script" -ForegroundColor $Cyan
Write-Host "========================================`n" -ForegroundColor $Cyan

# Current values
$CurrentProjectName = "services-v2"
$CurrentGroupId = "com.datn"
$CurrentArtifactId = "services-v2"
$CurrentPackage = "com.datn.servicesv2"

# New values
if ([string]::IsNullOrWhiteSpace($NewPackageName)) {
    $NewPackageName = "$NewGroupId.$NewArtifactId".Replace("-", "").ToLower()
}

Write-Host "Current Configuration:" -ForegroundColor $Yellow
Write-Host "  Project Name: $CurrentProjectName"
Write-Host "  Group ID: $CurrentGroupId"
Write-Host "  Artifact ID: $CurrentArtifactId"
Write-Host "  Package: $CurrentPackage"

Write-Host "`nNew Configuration:" -ForegroundColor $Green
Write-Host "  Project Name: $NewProjectName"
Write-Host "  Group ID: $NewGroupId"
Write-Host "  Artifact ID: $NewArtifactId"
Write-Host "  Package: $NewPackageName"

Write-Host "`n"
$confirm = Read-Host "Do you want to proceed? (yes/no)"
if ($confirm -ne "yes") {
    Write-Host "Operation cancelled." -ForegroundColor $Red
    exit
}

Write-Host "`nStarting rename process...`n" -ForegroundColor $Cyan

# Function to replace content in file
function Replace-InFile {
    param(
        [string]$FilePath,
        [string]$OldValue,
        [string]$NewValue
    )
    
    if (Test-Path $FilePath) {
        try {
            $content = Get-Content $FilePath -Raw -Encoding UTF8
            $newContent = $content -replace [regex]::Escape($OldValue), $NewValue
            
            if ($content -ne $newContent) {
                Set-Content $FilePath -Value $newContent -Encoding UTF8 -NoNewline
                Write-Host "  ✓ Updated: $FilePath" -ForegroundColor $Green
                return $true
            }
        } catch {
            Write-Host "  ✗ Error updating: $FilePath - $_" -ForegroundColor $Red
        }
    }
    return $false
}

# Function to rename directory
function Rename-Directory {
    param(
        [string]$OldPath,
        [string]$NewPath
    )
    
    if (Test-Path $OldPath) {
        try {
            Move-Item -Path $OldPath -Destination $NewPath -Force
            Write-Host "  ✓ Renamed directory: $OldPath -> $NewPath" -ForegroundColor $Green
            return $true
        } catch {
            Write-Host "  ✗ Error renaming directory: $OldPath - $_" -ForegroundColor $Red
        }
    }
    return $false
}

# 1. Update pom.xml
Write-Host "[1/7] Updating pom.xml..." -ForegroundColor $Cyan
$pomFile = "pom.xml"
$updated = $false
$updated = Replace-InFile $pomFile "<groupId>$CurrentGroupId</groupId>" "<groupId>$NewGroupId</groupId>" -or $updated
$updated = Replace-InFile $pomFile "<artifactId>$CurrentArtifactId</artifactId>" "<artifactId>$NewArtifactId</artifactId>" -or $updated
$updated = Replace-InFile $pomFile "<name>$CurrentProjectName</name>" "<name>$NewProjectName</name>" -or $updated
if (-not $updated) {
    Write-Host "  - No changes needed" -ForegroundColor $Yellow
}

# 2. Update application.yml
Write-Host "`n[2/7] Updating application.yml..." -ForegroundColor $Cyan
$appYml = "src\main\resources\application.yml"
$updated = Replace-InFile $appYml "name: `${APP_NAME:$CurrentProjectName}" "name: `${APP_NAME:$NewProjectName}"
if (-not $updated) {
    Write-Host "  - No changes needed" -ForegroundColor $Yellow
}

# 3. Update .env.example
Write-Host "`n[3/7] Updating .env.example..." -ForegroundColor $Cyan
$envExample = ".env.example"
$updated = Replace-InFile $envExample "APP_NAME=$CurrentProjectName" "APP_NAME=$NewProjectName"
if (-not $updated) {
    Write-Host "  - No changes needed" -ForegroundColor $Yellow
}

# 4. Update package names in Java files
Write-Host "`n[4/7] Updating package declarations in Java files..." -ForegroundColor $Cyan
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse
$count = 0
foreach ($file in $javaFiles) {
    if (Replace-InFile $file.FullName "package $CurrentPackage" "package $NewPackageName") {
        $count++
    }
    if (Replace-InFile $file.FullName "import $CurrentPackage" "import $NewPackageName") {
        $count++
    }
}
Write-Host "  Updated $count references in Java files" -ForegroundColor $Green

# 5. Update README.md
Write-Host "`n[5/7] Updating README.md..." -ForegroundColor $Cyan
$readme = "README.md"
$updated = $false
$updated = Replace-InFile $readme $CurrentProjectName $NewProjectName -or $updated
$updated = Replace-InFile $readme $CurrentPackage $NewPackageName -or $updated
if (-not $updated) {
    Write-Host "  - No changes needed" -ForegroundColor $Yellow
}

# 6. Update documentation files
Write-Host "`n[6/7] Updating documentation files..." -ForegroundColor $Cyan
$docFiles = Get-ChildItem -Path "docs" -Filter "*.md" -Recurse -ErrorAction SilentlyContinue
$count = 0
foreach ($file in $docFiles) {
    if (Replace-InFile $file.FullName $CurrentPackage $NewPackageName) {
        $count++
    }
    if (Replace-InFile $file.FullName $CurrentProjectName $NewProjectName) {
        $count++
    }
}
Write-Host "  Updated $count references in documentation files" -ForegroundColor $Green

# 7. Rename package directories
Write-Host "`n[7/7] Renaming package directories..." -ForegroundColor $Cyan

$oldPackagePath = "src\main\java\" + $CurrentPackage.Replace(".", "\")
$newPackagePath = "src\main\java\" + $NewPackageName.Replace(".", "\")

$oldTestPackagePath = "src\test\java\" + $CurrentPackage.Replace(".", "\")
$newTestPackagePath = "src\test\java\" + $NewPackageName.Replace(".", "\")

# Create new package structure
$newPackageParts = $NewPackageName.Split(".")
$currentPath = "src\main\java"
foreach ($part in $newPackageParts) {
    $currentPath = Join-Path $currentPath $part
    if (-not (Test-Path $currentPath)) {
        New-Item -ItemType Directory -Path $currentPath -Force | Out-Null
    }
}

$currentTestPath = "src\test\java"
foreach ($part in $newPackageParts) {
    $currentTestPath = Join-Path $currentTestPath $part
    if (-not (Test-Path $currentTestPath)) {
        New-Item -ItemType Directory -Path $currentTestPath -Force | Out-Null
    }
}

# Move files
if (Test-Path $oldPackagePath) {
    Write-Host "  Moving main source files..." -ForegroundColor $Yellow
    Get-ChildItem -Path $oldPackagePath -Recurse | ForEach-Object {
        $relativePath = $_.FullName.Substring($oldPackagePath.Length)
        $newFilePath = Join-Path $newPackagePath $relativePath
        
        $newFileDir = Split-Path $newFilePath -Parent
        if (-not (Test-Path $newFileDir)) {
            New-Item -ItemType Directory -Path $newFileDir -Force | Out-Null
        }
        
        Move-Item -Path $_.FullName -Destination $newFilePath -Force
        Write-Host "    ✓ Moved: $($_.Name)" -ForegroundColor $Green
    }
}

if (Test-Path $oldTestPackagePath) {
    Write-Host "  Moving test source files..." -ForegroundColor $Yellow
    Get-ChildItem -Path $oldTestPackagePath -Recurse | ForEach-Object {
        $relativePath = $_.FullName.Substring($oldTestPackagePath.Length)
        $newFilePath = Join-Path $newTestPackagePath $relativePath
        
        $newFileDir = Split-Path $newFilePath -Parent
        if (-not (Test-Path $newFileDir)) {
            New-Item -ItemType Directory -Path $newFileDir -Force | Out-Null
        }
        
        Move-Item -Path $_.FullName -Destination $newFilePath -Force
        Write-Host "    ✓ Moved: $($_.Name)" -ForegroundColor $Green
    }
}

# Clean up old package directories
Write-Host "`n  Cleaning up old package directories..." -ForegroundColor $Yellow
$oldRootPackage = "src\main\java\" + $CurrentPackage.Split(".")[0]
$oldTestRootPackage = "src\test\java\" + $CurrentPackage.Split(".")[0]

if (Test-Path $oldRootPackage) {
    Remove-Item -Path $oldRootPackage -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "    ✓ Removed: $oldRootPackage" -ForegroundColor $Green
}

if (Test-Path $oldTestRootPackage) {
    Remove-Item -Path $oldTestRootPackage -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "    ✓ Removed: $oldTestRootPackage" -ForegroundColor $Green
}

# Summary
Write-Host "`n========================================" -ForegroundColor $Cyan
Write-Host "  Rename Complete!" -ForegroundColor $Green
Write-Host "========================================`n" -ForegroundColor $Cyan

Write-Host "Summary:" -ForegroundColor $Yellow
Write-Host "  ✓ Updated pom.xml"
Write-Host "  ✓ Updated application.yml"
Write-Host "  ✓ Updated .env.example"
Write-Host "  ✓ Updated Java package declarations"
Write-Host "  ✓ Updated README.md"
Write-Host "  ✓ Updated documentation files"
Write-Host "  ✓ Renamed package directories"

Write-Host "`nNext Steps:" -ForegroundColor $Cyan
Write-Host "  1. Update your .env file with new APP_NAME"
Write-Host "  2. Rebuild the project: mvn clean install"
Write-Host "  3. Update your IDE project configuration"
Write-Host "  4. Commit the changes to git"

Write-Host "`nDone! 🎉`n" -ForegroundColor $Green
