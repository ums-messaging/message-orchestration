param([Parameter(Mandatory=$true)][string]$Source)
$ErrorActionPreference='Stop'
$repo=Split-Path $PSScriptRoot -Parent
$base=(Resolve-Path $Source).Path
$staging=Join-Path $repo ("build\check-"+[Guid]::NewGuid())
if(!(Test-Path "$base/src/main/java/com/ums/orchestration/MessageOrchestrationApplication.java")){throw 'Wrong source tree'}
$aws='src/main/java/com/ums/orchestration/adaptor/out/storage/AwsS3Config.java'
$original=[IO.File]::ReadAllText("$base/$aws") -replace '\s',''
$instrumented=[IO.File]::ReadAllText("$repo/$aws") -replace '\s',''
$expected=$instrumented.Replace('com.ums.orchestration.config.monitoring.S3MetricPublishermetrics','').Replace('.overrideConfiguration(config->config.addMetricPublisher(metrics))','')
if($original -ne $expected -and $original -ne $instrumented){throw 'Review S3 configuration before integration'}
New-Item -ItemType Directory "$staging/src/main" -Force | Out-Null
foreach($item in 'gradle','gradlew.bat','build.gradle','settings.gradle'){
    Copy-Item "$base/$item" $staging -Recurse
}
Copy-Item "$base/src/main/java" "$staging/src/main" -Recurse
Copy-Item "$base/src/test" "$staging/src" -Recurse
Copy-Item "$repo/src/*" "$staging/src" -Recurse -Force
Push-Location $staging
try{
    & .\gradlew.bat test --tests 'com.ums.orchestration.config.monitoring.*' --console=plain
    if($LASTEXITCODE -ne 0){throw 'Monitoring tests failed'}
}finally{Pop-Location}