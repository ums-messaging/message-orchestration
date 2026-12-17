param([string]$Root='D:\dev\prometheus-3.16.0')
$ErrorActionPreference='Stop'
$file=Join-Path $Root 'prometheus.yml'
$original=[IO.File]::ReadAllText($file)
if($original.Contains('job_name: ums-workers')){throw 'Already configured'}
if((Get-FileHash $file).Hash -ne 'EA951AE03CD7B67BEA55D9D510DD16C21A26296399200B6387E3E42912B06D68'){throw 'Config changed. Review before merging.'}
$backup="$file.ums-$(Get-Date -Format yyyyMMdd-HHmmss).bak"
[IO.File]::Copy($file,$backup)
Write-Output $backup
$new=$original
foreach($job in 'gateway-server','message-orchestration','email-message-service'){
    $role=@{'gateway-server'='gateway';'message-orchestration'='api';'email-message-service'='email-service'}[$job]
    $marker='  - job_name: "'+$job+'"'
    if(!$new.Contains($marker)){throw $job}
    $new=$new.Replace($marker,"$marker`n    relabel_configs:`n      - target_label: application`n        replacement: $job`n      - target_label: process`n        replacement: $role`n      - target_label: environment`n        replacement: local")
}
$new=$new.TrimEnd()+"`n`n"+([IO.File]::ReadAllText("$PSScriptRoot/targets.yml").Trim() -replace '(?m)^(?=\S| )','  ')+"`n"
$temp="$backup.yml"
[IO.File]::WriteAllText($temp,$new,(New-Object Text.UTF8Encoding($false)))
& "$Root/promtool.exe" check config $temp
if($LASTEXITCODE -ne 0){throw 'Invalid config'}
if((Get-FileHash $file).Hash -ne (Get-FileHash $backup).Hash){throw 'Concurrent edit'}
[IO.File]::Replace($temp,$file,"$backup.previous")