@echo off
title Pushing to GitHub...
color 0B
echo ========================================================
echo         Pushing LAN Chat Project to GitHub
echo ========================================================
echo.

git init
git add .
git commit -m "Initial commit: Complete LAN Based Messaging System"
git branch -M main
git remote remove origin 2>nul
git remote add origin https://github.com/shengulesanskruti-max/Lan-Based-Chat-App.git
echo.
echo Pushing to GitHub... (You may be asked to log in to GitHub)
git push -u origin main
echo.
IF %ERRORLEVEL% EQU 0 (
    color 0A
    echo SUCCESS! Your project is now live on GitHub!
    echo Visit: https://github.com/shengulesanskruti-max/Lan-Based-Chat-App
) ELSE (
    color 0C
    echo ERROR: Push failed. Check your GitHub credentials.
)
echo.
pause
