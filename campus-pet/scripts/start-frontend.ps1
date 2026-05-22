$ErrorActionPreference = 'Stop'

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot '..\..')
$frontendDir = Join-Path $repoRoot 'campus-pet\frontend'

Set-Location $frontendDir
if (!(Test-Path 'node_modules')) {
  npm.cmd install --fetch-timeout=300000
}
npm.cmd run dev
