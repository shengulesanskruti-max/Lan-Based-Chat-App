@echo off
title LAN Messaging System Launcher
color 0B
echo ========================================================
echo          LAN Based Messaging System Launcher
echo ========================================================
echo.
echo Make sure you have placed your MySQL JDBC Driver (e.g. mysql-connector-j-8.x.x.jar) in this folder!
echo.
echo [1] Compiling all Java files...
javac -cp ".;*" *.java
IF %ERRORLEVEL% NEQ 0 (
    echo.
    color 0C
    echo ERROR: Compilation failed! Please check your code.
    pause
    exit /b
)
echo SUCCESS: All files compiled perfectly.
echo.

echo [2] Starting the Chat Server in the background...
:: Opens a new terminal window just for the server and keeps it open
start "LAN Chat Server" cmd /k "title LAN Chat Server && color 0A && java -cp ".;*" ChatServer"

echo [3] Starting the Login Screen for the Client...
:: Opens a new terminal window for the client GUI and keeps it open
start "LAN Chat Client" cmd /k "title LAN Chat Client && java -cp ".;*" LoginFrame"

echo.
echo ========================================================
echo All processes started successfully! 
echo - The Server is running in a separate window.
echo - The Client Login screen should pop up momentarily.
echo.
echo Hint: To simulate multiple users chatting, you can simply 
echo double-click this .bat file again to open a second client!
echo ========================================================
pause
