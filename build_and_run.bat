@echo off
title CareerCompass Server Runner
echo ==================================================================
echo   CAREERCOMPASS: Personalized Career & Education Advisor
echo   Compiling and Launching Server...
echo ==================================================================

if not exist "bin" mkdir bin

echo [1/2] Compiling Java Sources...
dir /s /b src\main\java\*.java > sources.txt
javac -cp ".;lib/*;lib/mysql-connector-j-8.3.0.jar" -d bin @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed! Please check Java errors above.
    pause
    exit /b %ERRORLEVEL%
)

echo [2/2] Launching Web Server at http://localhost:8080 ...
echo.
java -cp "bin;lib/*;lib/mysql-connector-j-8.3.0.jar" com.careercompass.Main

pause
