@echo off
setlocal
cd /d "%~dp0"

set "JAVA_CMD=java"
if exist "C:\Program Files\Java\jdk-24\bin\java.exe" (
    set "JAVA_CMD=C:\Program Files\Java\jdk-24\bin\java.exe"
)

if not exist out\com\todolist\Main.class (
    call build.bat
    if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
)

"%JAVA_CMD%" -cp out com.todolist.Main
