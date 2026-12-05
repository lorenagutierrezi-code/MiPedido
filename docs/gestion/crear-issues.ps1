# Crea en GitHub los issues de docs/gestion/issues.csv.
# Requisitos: GitHub CLI (https://cli.github.com) con "gh auth login" hecho
# y permiso de escritura en el repositorio.
# Uso, desde la raíz del repositorio:
#   powershell -ExecutionPolicy Bypass -File docs/gestion/crear-issues.ps1
#   powershell -ExecutionPolicy Bypass -File docs/gestion/crear-issues.ps1 -Repo usuario/MiPedido -Prueba
param(
    [string]$Repo = "lorenagutierrezi-code/MiPedido",
    [switch]$Prueba  # muestra lo que haría sin crear nada
)

$issues = Import-Csv -Path (Join-Path $PSScriptRoot "issues.csv") -Encoding UTF8

$etiquetas = $issues | ForEach-Object { $_.etiquetas -split ";" } | Sort-Object -Unique
$etiquetas += $issues | ForEach-Object { "rol:" + $_.rol } | Sort-Object -Unique
foreach ($e in ($etiquetas | Sort-Object -Unique)) {
    if ($Prueba) { Write-Host "[prueba] etiqueta $e"; continue }
    gh label create $e --repo $Repo --force | Out-Null
}

foreach ($i in $issues) {
    $cuerpo = "$($i.descripcion)`n`n**Semana:** $($i.semana)`n**Rol:** $($i.rol)`n**Puntos:** $($i.puntos)"
    $ghArgs = @("issue", "create", "--repo", $Repo, "--title", $i.titulo, "--body", $cuerpo)
    foreach ($e in ($i.etiquetas -split ";")) { $ghArgs += @("--label", $e) }
    $ghArgs += @("--label", "rol:" + $i.rol)
    if ($Prueba) { Write-Host "[prueba] $($i.id). $($i.titulo)"; continue }
    & gh @args
}
