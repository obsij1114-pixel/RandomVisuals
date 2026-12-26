$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$game = '1.21.11'
$mods = Join-Path $env:APPDATA '.minecraft\mods'
$answer = Read-Host "Папка mods (Enter - $mods)"
if ($answer) { $mods = $answer.Trim('"') }
New-Item -ItemType Directory -Force -Path $mods | Out-Null

$loaders = [uri]::EscapeDataString('["fabric"]')
$versions = [uri]::EscapeDataString("[`"$game`"]")
foreach ($slug in 'fabric-api', 'sodium', 'lithium', 'iris') {
    if (Get-ChildItem $mods -Filter "$slug*.jar") {
        Write-Host "$slug уже есть, пропускаю"
        continue
    }
    try {
        $list = @(Invoke-RestMethod "https://api.modrinth.com/v2/project/$slug/version?loaders=$loaders&game_versions=$versions" | ForEach-Object { $_ })
        $version = @($list | Where-Object { $_.version_type -eq 'release' }) + $list | Select-Object -First 1
        $file = @($version.files | Where-Object { $_.primary }) + $version.files | Select-Object -First 1
        Invoke-WebRequest $file.url -OutFile (Join-Path $mods $file.filename) -UseBasicParsing
        Write-Host "Скачано: $($file.filename)"
    } catch {
        Write-Host "Не удалось скачать $slug : $_" -ForegroundColor Red
    }
}

$jar = Get-ChildItem (Join-Path $PSScriptRoot 'build\libs') -Filter 'randomvisuals-*.jar' -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notlike '*sources*' } | Sort-Object LastWriteTime | Select-Object -Last 1
if ($jar) {
    Remove-Item (Join-Path $mods 'randomvisuals-*.jar') -ErrorAction SilentlyContinue
    Copy-Item $jar.FullName $mods
    Write-Host "RandomVisuals установлен"
} else {
    Write-Host "Сначала соберите мод, потом запустите ещё раз (или положите jar в папку mods вручную)"
}
