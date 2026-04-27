$env:JAVA_HOME = "C:\Users\javis\.jdks\openjdk-26"
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
Write-Host "Using Java: $(& java -version 2>&1 | Select-Object -First 1)"
& .\mvnw compile 2>&1 | Select-Object -Last 15
