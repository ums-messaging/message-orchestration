param([string]$Root='D:\dev\grafana-enterprise-9.3.6.windows-amd64\grafana-9.3.6')
$ErrorActionPreference='Stop'
$directory=Join-Path $Root 'conf/umsmon-dashboards'
$provider=Join-Path $Root 'conf/provisioning/dashboards/umsmon.yml'
if((Test-Path $provider) -or (Test-Path $directory)){throw 'Existing installation. Back up and compare before updating.'}
$files=Get-ChildItem "$PSScriptRoot/dashboards/*.json"
if($files.Count -ne 7){throw 'Expected seven dashboards'}
New-Item -ItemType Directory $directory | Out-Null
foreach($file in $files){
    $dashboard=Get-Content -Raw -Encoding UTF8 $file.FullName | ConvertFrom-Json
    if($dashboard.uid -notlike 'umsmon-*'){throw 'Unexpected dashboard'}
    [IO.File]::Copy($file.FullName,(Join-Path $directory $file.Name))
}
$text=[IO.File]::ReadAllText("$PSScriptRoot/ums.yml") -replace "path: '.+'", ("path: '"+$directory.Replace('\','/')+"'")
[IO.File]::WriteAllText($provider,$text,(New-Object Text.UTF8Encoding($false)))