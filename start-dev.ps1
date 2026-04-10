$ErrorActionPreference = 'Stop'

$workspaceRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$frontendPath = Join-Path $workspaceRoot 'warn'
$backendPath = Join-Path $workspaceRoot 'warn-backend'

if (-not (Test-Path $frontendPath)) {
    Write-Error "前端目录不存在: $frontendPath"
}

if (-not (Test-Path $backendPath)) {
    Write-Error "后端目录不存在: $backendPath"
}

$hasMaven = $null -ne (Get-Command mvn -ErrorAction SilentlyContinue)

if ($hasMaven) {
    Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$backendPath'; mvn spring-boot:run"
} else {
    Write-Host '未检测到 Maven，已仅启动前端。请先安装 Maven 后再启动后端。' -ForegroundColor Yellow
}

Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$frontendPath'; npm run dev"

Write-Host '启动命令已发出。' -ForegroundColor Green
