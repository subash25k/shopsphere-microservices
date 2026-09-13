# ==============================================================================
# ShopSphere Microservices - One-Click Local Launcher
# Launches all 8 microservices in separate PowerShell windows
# ==============================================================================

Write-Host "======================================================" -ForegroundColor Cyan
Write-Host "       Starting ShopSphere Microservices Platform     " -ForegroundColor Cyan
Write-Host "======================================================" -ForegroundColor Cyan

$services = @(
    @{ Name = "1. Service Registry (Eureka)"; Module = "service-registry"; Port = 8761; Delay = 15 },
    @{ Name = "2. API Gateway";              Module = "api-gateway";      Port = 8080; Delay = 5 },
    @{ Name = "3. User Service";              Module = "user-service";     Port = 8081; Delay = 3 },
    @{ Name = "4. Product Service";           Module = "product-service";  Port = 8082; Delay = 3 },
    @{ Name = "5. Inventory Service";         Module = "inventory-service";Port = 8083; Delay = 3 },
    @{ Name = "6. Order Service";             Module = "order-service";    Port = 8084; Delay = 3 },
    @{ Name = "7. Payment Service";           Module = "payment-service";  Port = 8085; Delay = 3 },
    @{ Name = "8. Notification Service";      Module = "notification-service"; Port = 8086; Delay = 2 }
)

$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Path

foreach ($svc in $services) {
    Write-Host "Launching $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    
    $script = "cd `"$baseDir`"; `$Host.UI.RawUI.WindowTitle = '$($svc.Name)'; .\mvnw.cmd spring-boot:run -pl $($svc.Module)"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $script
    
    Start-Sleep -Seconds $svc.Delay
}

Write-Host "`nAll 8 services have been launched!" -ForegroundColor Green
Write-Host "------------------------------------------------------" -ForegroundColor Gray
Write-Host "Eureka Dashboard : http://localhost:8761" -ForegroundColor Cyan
Write-Host "API Gateway      : http://localhost:8080" -ForegroundColor Cyan
Write-Host "Product Catalog  : http://localhost:8080/products" -ForegroundColor Cyan
Write-Host "------------------------------------------------------" -ForegroundColor Gray
Write-Host "To test endpoints, import 'ShopSphere.postman_collection.json' into Postman." -ForegroundColor Green
