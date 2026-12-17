param([ValidateSet('Install','Start','Stop','Status')]$Action='Status',
      [string]$HomeDir='D:\dev\ums-kafka-exporter',
      [string]$Broker='kafka:9092')
$ErrorActionPreference='Stop'
$exe=Join-Path $HomeDir 'kafka_exporter-1.12.0.windows-amd64\kafka_exporter.exe'
if ($Action -eq 'Install') {
    if(Test-Path $exe){throw 'Already installed. Verify existing binary first.'}
    New-Item -ItemType Directory -Force $HomeDir | Out-Null
    $zip=Join-Path $HomeDir 'exporter-1.12.0.zip'
    if(!(Test-Path $zip)){
        Invoke-WebRequest -UseBasicParsing https://github.com/danielqsj/kafka_exporter/releases/download/v1.12.0/kafka_exporter-1.12.0.windows-amd64.zip -OutFile $zip
    }
    if((Get-FileHash $zip).Hash -ne '016185f3abc7ba66eb08ee5a0975d88fd603242df46cc122ac6581edeb5f5a91'){throw 'SHA256 mismatch'}
    Expand-Archive $zip $HomeDir
    & $exe --version
    return
}
$owned=Get-Process kafka_exporter -ErrorAction SilentlyContinue | Where-Object Path -eq $exe
if($Action -eq 'Stop'){$owned | Stop-Process; return}
if($Action -eq 'Start' -and !$owned){
    if($Broker -notmatch '^[\w.-]+:\d+$'){throw 'Invalid broker'}
    if(Get-NetTCPConnection -LocalPort 9308 -State Listen -ErrorAction SilentlyContinue){throw '9308 in use'}
    $proc=Start-Process -WindowStyle Hidden -PassThru -FilePath $exe -WorkingDirectory $HomeDir -ArgumentList "--kafka.server=$Broker","--web.listen-address=127.0.0.1:9308","--topic.workers=2" -RedirectStandardError "$HomeDir\exporter.err.log"
    Start-Sleep -Seconds 4
    if($proc.HasExited){Get-Content "$HomeDir\exporter.err.log" -Tail 6; throw 'Exporter stopped'}
}
(Invoke-WebRequest -UseBasicParsing http://127.0.0.1:9308/metrics -TimeoutSec 15).Content -split "\n" | Where-Object {$_ -match '^# TYPE kafka_|^kafka_brokers '}
