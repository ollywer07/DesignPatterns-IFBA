$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

New-Item -ItemType Directory -Force -Path "java-api\out" | Out-Null

$fontes = @(
    "Decorator\interfaces\PizzaComponent.java",
    "Decorator\interfaces\PizzaDecorator.java",
    "Decorator\src\PizzaSimples.java",
    "Decorator\src\PresuntoDecorator.java"
) + @(Get-ChildItem -Path "java-api\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName })

Write-Host "Compilando a API Java..."
javac -encoding UTF-8 -d "java-api\out" @fontes
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Abrindo a API Java na porta 8080 e a API Go na porta 8081."
Start-Process -FilePath "java" -ArgumentList "-cp","java-api\out","server.ApiServer" -WorkingDirectory $root
Start-Process -FilePath "go" -ArgumentList "run","." -WorkingDirectory (Join-Path $root "go")
Start-Sleep -Seconds 2
Start-Process "http://localhost:8081/"
