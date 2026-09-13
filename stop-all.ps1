# ==============================================================================
# ShopSphere Microservices - Stop All Services
# Finds and stops processes running on ShopSphere ports
# ==============================================================================

Write-Host "Stopping ShopSphere Microservices..." -ForegroundColor Yellow

$ports = @(8761, 8080, 8081, 8082, 8083, 8084, 8085, 8086)

foreach ($port in $ports) {
    $connections = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($connections) {
        $pids = $connections | Select-Object -ExpandProperty OwningProcess -Unique
        foreach ($pidToKill in $pids) {
            try {
                Stop-Process -Id $pidToKill -Force -ErrorAction SilentlyContinue
                Write-Host "Killed process $pidToKill on port $port" -ForegroundColor Green
            } catch {
                Write-Host "Could not kill process $pidToKill on port $port" -ForegroundColor Red
            }
        }
    } else {
        Write-Host "Port $port is free." -ForegroundColor Gray
    }
}

Write-Host "All ShopSphere microservices stopped." -ForegroundColor Green
