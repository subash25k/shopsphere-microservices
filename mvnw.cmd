@REM ----------------------------------------------------------------------------
@REM ShopSphere Maven Wrapper
@REM ----------------------------------------------------------------------------
@echo off

if not exist "%JAVA_HOME%\bin\java.exe" (
    if exist "C:\Program Files\Java\jdk-17\bin\java.exe" (
        set JAVA_HOME=C:\Program Files\Java\jdk-17
    )
)

set "DIR=%~dp0"

if exist "%DIR%.tools\apache-maven-3.9.9\bin\mvn.cmd" (
    call "%DIR%.tools\apache-maven-3.9.9\bin\mvn.cmd" %*
    exit /b %ERRORLEVEL%
)

where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

echo [ERROR] Maven not found. Please ensure Java 17 and Maven are installed.
exit /b 1
