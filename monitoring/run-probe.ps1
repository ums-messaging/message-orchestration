param([int]$Seconds=180)
$ErrorActionPreference='Stop'
$repo=Split-Path $PSScriptRoot -Parent
$java=Join-Path $env:JAVA_HOME 'bin/java.exe'
$roles=[ordered]@{'api'=8090;'upload-consumer'=9081;'result-consumer'=9082;'scheduler'=9083}
$started=@()
try{
 foreach($role in $roles.Keys){
    $port=$roles[$role]
    if(Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue){throw "Busy port $port"}
    $started+=Start-Process -FilePath $java -WindowStyle Hidden -PassThru -WorkingDirectory $repo -ArgumentList "-Dprobe.seconds=$Seconds",'@build/profile-probe.args',$role -RedirectStandardOutput "$repo/build/check-$role.log" -RedirectStandardError "$repo/build/check-$role.err"
 }
 for($i=0;$i -lt 60;$i++){
    if($started.HasExited -contains $true){throw 'A probe exited. Inspect build/check-*.log'}
    if(@($roles.Keys | Where-Object {Select-String -Path "$repo/build/check-$_.log" -Pattern '^READY' -Quiet}).Count -eq 4){break}
    Start-Sleep -Seconds 2
 }
 foreach($role in $roles.Keys){
   $url="http://127.0.0.1:$($roles[$role])"
   $content=(Invoke-WebRequest -UseBasicParsing "$url/actuator/prometheus" -TimeoutSec 10).Content
   if($content -notmatch 'jvm_memory_used_bytes' -or $content -notmatch 'executor_active_threads'){throw "missing meters $role"}
   "$role scrape OK $($content.Length)"
   if($role -eq 'api'){
     Invoke-RestMethod "$url/monitoring-check"
     Start-Sleep -Seconds 3
     Invoke-RestMethod "$url/monitoring-check"
     if((Invoke-WebRequest -UseBasicParsing "$url/actuator/prometheus").Content -notmatch 'http_server_requests_seconds_bucket'){throw 'Histogram missing'}
   }
 }
 Start-Sleep -Seconds 35
 $results=(Invoke-RestMethod http://localhost:9091/api/v1/targets).data.activeTargets
 $results | Select-Object scrapeUrl,health,lastError | ConvertTo-Json | Set-Content "$repo/build/probe-targets.json" -Encoding UTF8
 $results | Format-Table scrapeUrl,health
 $q='count by(process) (jvm_memory_used_bytes{verification="isolated"})'
 $j=(Invoke-RestMethod ('http://localhost:9091/api/v1/query?query='+[uri]::EscapeDataString($q))).data.result
 $j | ForEach-Object {"$($_.metric.process) JVM series = $($_.value[1])"}
 & "$PSScriptRoot/audit-panels.ps1" -OutputFile "$repo/build/with-probe.json"
 if($j.Count -ne 4){throw 'Prometheus scrape failed'}
 foreach($proc in $started){$proc.WaitForExit()}
}finally{
 foreach($proc in $started){if(!$proc.HasExited){$proc | Stop-Process}}
}