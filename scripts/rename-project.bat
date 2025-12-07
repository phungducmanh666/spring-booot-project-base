@echo off
setlocal enabledelayedexpansion

REM Rename Project Script (Batch Version)
REM This script renames the project by updating all references in code and configuration files

echo.
echo ========================================
echo   Project Rename Script
echo ========================================
echo.

REM Check if parameters are provided
if "%~1"=="" (
    echo Error: Missing parameters
    echo.
    echo Usage:
    echo   rename-project.bat ^<NewProjectName^> ^<NewGroupId^> ^<NewArtifactId^> [NewPackageName]
    echo.
    echo Example:
    echo   rename-project.bat my-service com.mycompany my-service
    echo.
    exit /b 1
)

REM Get parameters
set "NEW_PROJECT_NAME=%~1"
set "NEW_GROUP_ID=%~2"
set "NEW_ARTIFACT_ID=%~3"
set "NEW_PACKAGE_NAME=%~4"

REM Current values
set "CURRENT_PROJECT_NAME=services-v2"
set "CURRENT_GROUP_ID=com.datn"
set "CURRENT_ARTIFACT_ID=services-v2"
set "CURRENT_PACKAGE=com.datn.servicesv2"

REM Auto-generate package name if not provided
if "%NEW_PACKAGE_NAME%"=="" (
    set "NEW_PACKAGE_NAME=%NEW_GROUP_ID%.%NEW_ARTIFACT_ID%"
    set "NEW_PACKAGE_NAME=!NEW_PACKAGE_NAME:-=!"
)

REM Display configuration
echo Current Configuration:
echo   Project Name: %CURRENT_PROJECT_NAME%
echo   Group ID: %CURRENT_GROUP_ID%
echo   Artifact ID: %CURRENT_ARTIFACT_ID%
echo   Package: %CURRENT_PACKAGE%
echo.
echo New Configuration:
echo   Project Name: %NEW_PROJECT_NAME%
echo   Group ID: %NEW_GROUP_ID%
echo   Artifact ID: %NEW_ARTIFACT_ID%
echo   Package: %NEW_PACKAGE_NAME%
echo.

REM Confirm
set /p "CONFIRM=Do you want to proceed? (yes/no): "
if /i not "%CONFIRM%"=="yes" (
    echo Operation cancelled.
    exit /b 0
)

echo.
echo Starting rename process...
echo.

REM Create temp directory for processing
set "TEMP_DIR=%TEMP%\project-rename-%RANDOM%"
mkdir "%TEMP_DIR%" 2>nul

REM Function to replace text in file
REM Usage: call :ReplaceInFile "filepath" "oldtext" "newtext"
goto :SkipFunctions

:ReplaceInFile
    set "FILE=%~1"
    set "OLD_TEXT=%~2"
    set "NEW_TEXT=%~3"
    
    if not exist "%FILE%" (
        exit /b 1
    )
    
    set "TEMP_FILE=%TEMP_DIR%\temp_%RANDOM%.tmp"
    
    REM Use PowerShell for text replacement (more reliable)
    powershell -Command "(Get-Content '%FILE%' -Raw) -replace [regex]::Escape('%OLD_TEXT%'), '%NEW_TEXT%' | Set-Content '%TEMP_FILE%' -NoNewline"
    
    if exist "%TEMP_FILE%" (
        move /y "%TEMP_FILE%" "%FILE%" >nul 2>&1
        if !errorlevel! equ 0 (
            echo   [OK] Updated: %FILE%
            exit /b 0
        )
    )
    exit /b 1

:SkipFunctions

REM 1. Update pom.xml
echo [1/7] Updating pom.xml...
call :ReplaceInFile "pom.xml" "<groupId>%CURRENT_GROUP_ID%</groupId>" "<groupId>%NEW_GROUP_ID%</groupId>"
call :ReplaceInFile "pom.xml" "<artifactId>%CURRENT_ARTIFACT_ID%</artifactId>" "<artifactId>%NEW_ARTIFACT_ID%</artifactId>"
call :ReplaceInFile "pom.xml" "<name>%CURRENT_PROJECT_NAME%</name>" "<name>%NEW_PROJECT_NAME%</name>"

REM 2. Update application.yml
echo.
echo [2/7] Updating application.yml...
call :ReplaceInFile "src\main\resources\application.yml" "name: ${APP_NAME:%CURRENT_PROJECT_NAME%}" "name: ${APP_NAME:%NEW_PROJECT_NAME%}"

REM 3. Update .env.example
echo.
echo [3/7] Updating .env.example...
call :ReplaceInFile ".env.example" "APP_NAME=%CURRENT_PROJECT_NAME%" "APP_NAME=%NEW_PROJECT_NAME%"

REM 4. Update package declarations in Java files
echo.
echo [4/7] Updating package declarations in Java files...
set "JAVA_COUNT=0"

for /r "src" %%f in (*.java) do (
    call :ReplaceInFile "%%f" "package %CURRENT_PACKAGE%" "package %NEW_PACKAGE_NAME%"
    call :ReplaceInFile "%%f" "import %CURRENT_PACKAGE%" "import %NEW_PACKAGE_NAME%"
    set /a JAVA_COUNT+=1
)
echo   Updated %JAVA_COUNT% Java files

REM 5. Update README.md
echo.
echo [5/7] Updating README.md...
if exist "README.md" (
    call :ReplaceInFile "README.md" "%CURRENT_PROJECT_NAME%" "%NEW_PROJECT_NAME%"
    call :ReplaceInFile "README.md" "%CURRENT_PACKAGE%" "%NEW_PACKAGE_NAME%"
)

REM 6. Update documentation files
echo.
echo [6/7] Updating documentation files...
set "DOC_COUNT=0"

if exist "docs" (
    for /r "docs" %%f in (*.md) do (
        call :ReplaceInFile "%%f" "%CURRENT_PACKAGE%" "%NEW_PACKAGE_NAME%"
        call :ReplaceInFile "%%f" "%CURRENT_PROJECT_NAME%" "%NEW_PROJECT_NAME%"
        set /a DOC_COUNT+=1
    )
    echo   Updated %DOC_COUNT% documentation files
) else (
    echo   - No docs folder found
)

REM 7. Rename package directories
echo.
echo [7/7] Renaming package directories...
echo   This step requires PowerShell for complex directory operations...

REM Convert package names to paths
set "OLD_PACKAGE_PATH=%CURRENT_PACKAGE:.=\%"
set "NEW_PACKAGE_PATH=%NEW_PACKAGE_NAME:.=\%"

REM Use PowerShell for directory operations
powershell -Command "& { ^
    $oldPath = 'src\main\java\%OLD_PACKAGE_PATH%'; ^
    $newPath = 'src\main\java\%NEW_PACKAGE_PATH%'; ^
    $oldTestPath = 'src\test\java\%OLD_PACKAGE_PATH%'; ^
    $newTestPath = 'src\test\java\%NEW_PACKAGE_PATH%'; ^
    ^
    if (Test-Path $oldPath) { ^
        Write-Host '  Moving main source files...'; ^
        $newDir = Split-Path $newPath -Parent; ^
        New-Item -ItemType Directory -Path $newPath -Force | Out-Null; ^
        Get-ChildItem -Path $oldPath -Recurse -File | ForEach-Object { ^
            $relativePath = $_.FullName.Substring($oldPath.Length); ^
            $newFilePath = Join-Path $newPath $relativePath; ^
            $newFileDir = Split-Path $newFilePath -Parent; ^
            if (-not (Test-Path $newFileDir)) { New-Item -ItemType Directory -Path $newFileDir -Force | Out-Null }; ^
            Move-Item -Path $_.FullName -Destination $newFilePath -Force; ^
            Write-Host ('    [OK] Moved: ' + $_.Name); ^
        }; ^
    }; ^
    ^
    if (Test-Path $oldTestPath) { ^
        Write-Host '  Moving test source files...'; ^
        New-Item -ItemType Directory -Path $newTestPath -Force | Out-Null; ^
        Get-ChildItem -Path $oldTestPath -Recurse -File | ForEach-Object { ^
            $relativePath = $_.FullName.Substring($oldTestPath.Length); ^
            $newFilePath = Join-Path $newTestPath $relativePath; ^
            $newFileDir = Split-Path $newFilePath -Parent; ^
            if (-not (Test-Path $newFileDir)) { New-Item -ItemType Directory -Path $newFileDir -Force | Out-Null }; ^
            Move-Item -Path $_.FullName -Destination $newFilePath -Force; ^
            Write-Host ('    [OK] Moved: ' + $_.Name); ^
        }; ^
    }; ^
    ^
    Write-Host '  Cleaning up old package directories...'; ^
    $oldRoot = 'src\main\java\' + '%CURRENT_PACKAGE%'.Split('.')[0]; ^
    $oldTestRoot = 'src\test\java\' + '%CURRENT_PACKAGE%'.Split('.')[0]; ^
    if (Test-Path $oldRoot) { Remove-Item -Path $oldRoot -Recurse -Force; Write-Host ('    [OK] Removed: ' + $oldRoot) }; ^
    if (Test-Path $oldTestRoot) { Remove-Item -Path $oldTestRoot -Recurse -Force; Write-Host ('    [OK] Removed: ' + $oldTestRoot) }; ^
}"

REM Clean up temp directory
if exist "%TEMP_DIR%" rmdir /s /q "%TEMP_DIR%" 2>nul

REM Summary
echo.
echo ========================================
echo   Rename Complete!
echo ========================================
echo.
echo Summary:
echo   [OK] Updated pom.xml
echo   [OK] Updated application.yml
echo   [OK] Updated .env.example
echo   [OK] Updated Java package declarations
echo   [OK] Updated README.md
echo   [OK] Updated documentation files
echo   [OK] Renamed package directories
echo.
echo Next Steps:
echo   1. Update your .env file with new APP_NAME
echo   2. Rebuild the project: mvn clean install
echo   3. Update your IDE project configuration
echo   4. Commit the changes to git
echo.
echo Done! 
echo.

endlocal
exit /b 0
