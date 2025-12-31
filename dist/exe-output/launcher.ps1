$jarPath = Join-Path $PSScriptRoot "DUDigital-Library-0.1.0-SNAPSHOT-executable.jar" 
if (-not (Test-Path $jarPath)) { Write-Host "JAR file not found: $jarPath"; exit 1 } 
Start-Process -FilePath "java" -ArgumentList "-jar", "`"$jarPath`"" 
