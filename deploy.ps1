$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not $env:CATALINA_HOME) {
    throw "Set CATALINA_HOME to the Tomcat 10.1 directory."
}

$tomcat = $env:CATALINA_HOME
$lib = Join-Path $tomcat "lib"
if (-not (Test-Path (Join-Path $lib "websocket-api.jar")) -or
    -not (Test-Path (Join-Path $lib "websocket-client-api.jar"))) {
    throw "Tomcat 10.1 WebSocket API jars were not found."
}

$classes = Join-Path $PSScriptRoot "web\WEB-INF\classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$sources = @(Get-ChildItem "src" -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName })

& javac --release 21 -encoding UTF-8 -cp "$lib\*" -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw "Compilation failed." }

# Run only while Tomcat is stopped.
$target = Join-Path $tomcat "webapps\ChatApp"
New-Item -ItemType Directory -Force $target | Out-Null
Copy-Item -Path "web\*" -Destination $target -Recurse -Force
Write-Host "Deployed: $target"
