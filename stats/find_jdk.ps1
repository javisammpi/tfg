# Buscar JDK 21
$paths = @(
    "C:\Program Files\Eclipse Adoptium",
    "C:\Program Files\Microsoft",
    "C:\Program Files\Amazon Corretto",
    "C:\Users\javis\AppData\Local\Programs",
    "C:\Users\javis\.jdks"
)

foreach ($p in $paths) {
    if (Test-Path $p) {
        Get-ChildItem $p -ErrorAction SilentlyContinue | Where-Object { $_.Name -match "21|jdk" } | ForEach-Object { Write-Host $_.FullName }
    }
}

# Buscar javac en el PATH del sistema
Write-Host "JAVA_HOME machine: $([System.Environment]::GetEnvironmentVariable('JAVA_HOME', 'Machine'))"
Write-Host "JAVA_HOME user: $([System.Environment]::GetEnvironmentVariable('JAVA_HOME', 'User'))"

# Buscar intellij JDK bundled
$ideaJdk = Get-ChildItem "C:\Program Files\JetBrains" -Recurse -Filter "javac.exe" -ErrorAction SilentlyContinue | Select-Object -First 3
$ideaJdk | ForEach-Object { Write-Host "IntelliJ JDK: $($_.FullName)" }
