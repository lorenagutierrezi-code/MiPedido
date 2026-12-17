<#
.SYNOPSIS
  Genera MiPedido.exe para Windows con jpackage.

.DESCRIPTION
  Requisitos: JDK 21 (trae jpackage) y Maven en el PATH.
  Sin parámetros crea la carpeta dist\MiPedido con MiPedido.exe y su propio Java (no hace falta
  instalar Java en el equipo donde se use) y la comprime en dist\MiPedido-windows.zip.
  Con -Instalador crea además un instalador .exe (requiere WiX Toolset 3 en el PATH).

.EXAMPLE
  .\empaquetar.ps1
  .\empaquetar.ps1 -Instalador
#>
param(
    [switch]$Instalador,
    [switch]$SinPruebas
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$version = "1.0.0"
$modulos = "java.base,java.desktop,java.net.http,java.prefs,java.logging,java.xml,jdk.unsupported,jdk.crypto.ec,java.naming,jdk.localedata,jdk.charsets,java.scripting,jdk.jsobject,jdk.xml.dom,jdk.zipfs"

Write-Host "1/3 Compilando y ejecutando pruebas..."
$argumentosMaven = @("-B", "clean", "package")
if ($SinPruebas) { $argumentosMaven += "-DskipTests" }
& mvn @argumentosMaven
if ($LASTEXITCODE -ne 0) { throw "Maven falló" }

$entrada = "target\empaque"
New-Item -ItemType Directory -Force -Path $entrada | Out-Null
Copy-Item "target\mipedido-escritorio.jar" $entrada
if (Test-Path dist) { Remove-Item dist -Recurse -Force }

$comunes = @(
    "--name", "MiPedido",
    "--app-version", $version,
    "--vendor", "MiPedido",
    "--description", "Cliente de escritorio de MiPedido",
    "--input", $entrada,
    "--main-jar", "mipedido-escritorio.jar",
    "--main-class", "com.mipedido.escritorio.Lanzador",
    "--icon", "empaquetado\mipedido.ico",
    "--add-modules", $modulos,
    "--jlink-options", "--strip-debug --no-man-pages --no-header-files --include-locales=es,en",
    "--java-options", "-Dfile.encoding=UTF-8",
    "--dest", "dist"
)

Write-Host "2/3 Creando dist\MiPedido\MiPedido.exe..."
& jpackage --type app-image @comunes
if ($LASTEXITCODE -ne 0) { throw "jpackage falló" }
Compress-Archive -Path "dist\MiPedido" -DestinationPath "dist\MiPedido-$version-windows.zip" -Force

if ($Instalador) {
    Write-Host "3/3 Creando instalador..."
    & jpackage --type exe @comunes --win-menu --win-shortcut --win-dir-chooser --win-per-user-install `
        --win-menu-group "MiPedido"
    if ($LASTEXITCODE -ne 0) { throw "jpackage (instalador) falló" }
} else {
    Write-Host "3/3 Instalador omitido (usa -Instalador para crearlo)."
}

Write-Host ""
Write-Host "Listo: dist\MiPedido\MiPedido.exe"
