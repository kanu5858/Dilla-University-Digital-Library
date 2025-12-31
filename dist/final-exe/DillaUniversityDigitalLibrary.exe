@echo off 
title Dilla University Digital Library 
cd /d "%~dp0" 
echo ======================================== 
echo Dilla University Digital Library 
echo ======================================== 
echo. 
echo Starting application... 
echo. 
 
if exist "DillaUniversityDigitalLibrary-1.0.0.exe" ( 
    echo Launching native EXE... 
    "DillaUniversityDigitalLibrary-1.0.0.exe" 
    goto :success 
) 
if exist "DillaUniversityDigitalLibrary.vbs" ( 
    echo Launching VBS wrapper... 
    wscript "DillaUniversityDigitalLibrary.vbs" 
    goto :success 
) 
echo Launching JAR directly... 
java -jar "DUDigital-Library-0.1.0-SNAPSHOT-executable.jar" 
if %ERRORLEVEL% NEQ 0 ( 
    echo. 
    echo Application failed to start. 
    echo Make sure Java 25+ is installed. 
    pause 
) 
 
:success 
echo Application started successfully! 
 
