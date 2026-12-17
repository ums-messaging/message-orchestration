param([string]$OutputFile='panel-check.json')
$ErrorActionPreference='Stop'
$results=foreach ($file in Get-ChildItem "$PSScriptRoot/dashboards/*.json") {
    $dashboard=Get-Content -Raw -Encoding UTF8 $file.FullName | ConvertFrom-Json
    foreach($panel in $dashboard.panels){
        $expr=$panel.targets[0].expr.Replace('$__rate_interval','2m') -replace '\$\w+', '.*'
        $request='http://localhost:9091/api/v1/query?query='+[uri]::EscapeDataString($expr)
        try {
            $response=Invoke-RestMethod $request -TimeoutSec 10
            $finite=@($response.data.result | Where-Object {$_.value[1] -notin 'NaN','+Inf','-Inf'})
            [pscustomobject]@{uid=$dashboard.uid;panel=$panel.id;title=$panel.title;status=$response.status;series=$response.data.result.Count;finite=$finite.Count}
        } catch {
            [pscustomobject]@{uid=$dashboard.uid;panel=$panel.id;title=$panel.title;status='error';series=0;finite=0}
        }
    }
}
$results | ConvertTo-Json -Depth 4 | Set-Content -Encoding UTF8 $OutputFile
$results | Group-Object uid | ForEach-Object {
    $empty=@($_.Group | Where-Object finite -eq 0)
    "$($_.Name): total=$($_.Count) empty=$($empty.Count) panels=$($empty.panel -join ',')"
}
if($results.status -contains 'error'){throw 'Query error'}