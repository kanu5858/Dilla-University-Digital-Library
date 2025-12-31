@echo off 
title Dilla University Digital Library 
cd /d "%~dp0" 
echo Starting Dilla University Digital Library... 
echo. 
 
if exist "DillaUniversityDigitalLibrary-1.0.0.exe" ( 
    echo Launching native executable... 
    "DillaUniversityDigitalLibrary-1.0.0.exe" 
    goto :end 
) 
if exist "DillaUniversityDigitalLibrary.exe" ( 
    echo Launching C# executable... 
    "DillaUniversityDigitalLibrary.exe" 
    goto :end 
) 
if exist "DillaUniversityDigitalLibrary.bat" ( 
    echo Launching batch wrapper... 
    call "DillaUniversityDigitalLibrary.bat" 
    goto :end 
) 
echo Native executables not found, using Java directly... 
java -jar "DUDigital-Library-0.1.0-SNAPSHOT-executable.jar" 
if %ERRORLEVEL% NEQ 0 ( 
    echo. 
    echo Application failed to start. 
    echo Make sure Java 25+ is installed. 
    pause 
) 
 
:end 
