@echo off 
title Dilla University Digital Library 
cd /d "%~dp0" 
echo Starting Dilla University Digital Library... 
echo. 
if exist "java.exe" ( 
    java -jar "DUDigital-Library-0.1.0-SNAPSHOT-executable.jar" 
    if %ERRORLEVEL% NEQ 0 ( 
        echo. 
        echo Application failed to start. 
        echo Make sure Java is installed. 
        pause 
    ) 
) else ( 
    echo Java not found in PATH! 
    echo Please install Java 25 or higher. 
    echo Download from: https://www.java.com/download/ 
    pause 
) 
