@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

set "JAVAC_CMD=javac"
if exist "C:\Program Files\Java\jdk-24\bin\javac.exe" (
    set "JAVAC_CMD=C:\Program Files\Java\jdk-24\bin\javac.exe"
)

if exist out rd /s /q out
mkdir out

if exist sources.txt del sources.txt
for /r "src\main\java" %%f in (*.java) do (
    set "SRC=%%f"
    set "SRC=!SRC:\=/!"
    echo "!SRC!">>sources.txt
)

"%JAVAC_CMD%" -encoding UTF-8 -d out @sources.txt
set "ERR=%ERRORLEVEL%"
del sources.txt

if %ERR% NEQ 0 (
    echo Build failed!
    exit /b %ERR%
)

echo Build succeeded. Classes compiled to out\
exit /b 0
