@echo off
title RescuePlate Launcher
cd /d "%~dp0"

echo Checking Java...
java -version
if errorlevel 1 goto javaerror

echo.
echo Compiling RescuePlate...
javac *.java
if errorlevel 1 goto compileerror

echo.
echo Starting RescuePlate...
java RescuePlate
pause
exit /b

:javaerror
echo.
echo Java was not found. Install a JDK and make sure Java is added to PATH.
pause
exit /b

:compileerror
echo.
echo Compilation failed. Read the compiler messages above.
pause
exit /b
