$ErrorActionPreference = 'Stop'

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot '..\..')
$backendDir = Join-Path $repoRoot 'campus-pet\backend'
$toolsDir = Join-Path $repoRoot '.tools'

$java = Get-ChildItem (Join-Path $toolsDir 'jdk-17') -Recurse -Filter java.exe | Select-Object -First 1 -ExpandProperty FullName
$jdkHome = Split-Path (Split-Path $java -Parent) -Parent
$mvn = Get-ChildItem (Join-Path $toolsDir 'maven') -Recurse -Filter mvn.cmd | Select-Object -First 1 -ExpandProperty FullName

$env:JAVA_HOME = $jdkHome
$env:Path = "$jdkHome\bin;$(Split-Path $mvn -Parent);$env:Path"

Set-Location $backendDir
& $mvn spring-boot:run
