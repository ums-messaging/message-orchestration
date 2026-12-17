param([string]$PromRoot='D:\dev\prometheus-3.16.0',[switch]$Live)
$ErrorActionPreference='Stop'
$rules=@('groups:', '  - name: dashboard', '    rules:')
$i=0
$files=Get-ChildItem "$PSScriptRoot/dashboards/*.json"
if($files.Count -ne 7){throw 'Expected seven dashboards'}
foreach($file in $files){
    $dashboard=Get-Content -Raw -Encoding UTF8 $file.FullName | ConvertFrom-Json
    foreach($target in $dashboard.panels.targets){
        $expr=$target.expr.Replace('$__rate_interval','2m') -replace '\$\w+', '.*'
        $i++
        $rules+="      - record: ums_check_$i"
        $rules+="        expr: >-"
        $rules+="          $expr"
    }
}
$filePath=Join-Path $env:TEMP ("ums-"+[guid]::NewGuid()+".yml")
try{
    [IO.File]::WriteAllLines($filePath,$rules)
    & "$PromRoot/promtool.exe" check rules $filePath
    if($LASTEXITCODE -ne 0){throw 'Invalid PromQL'}
    & "$PromRoot/promtool.exe" check config "$PromRoot/prometheus.yml"
    if($LASTEXITCODE -ne 0){throw 'Invalid settings'}
}finally{if(Test-Path $filePath){Remove-Item -LiteralPath $filePath}}
if($Live){
    (Invoke-RestMethod http://localhost:9091/api/v1/targets).data.activeTargets | Select-Object scrapeUrl,health,lastError
    Invoke-RestMethod http://localhost:3000/api/health
    & "$PSScriptRoot/exporter.ps1" Status
}