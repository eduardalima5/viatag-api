# Execute no PowerShell com a API em http://localhost:8080
$ErrorActionPreference = "Stop"
$base = "http://localhost:8080/api/v1"
$plate = "VTB$(Get-Random -Minimum 0 -Maximum 10)A$('{0:D2}' -f (Get-Random -Minimum 0 -Maximum 100))"
$ref = [guid]::NewGuid().ToString("N")

Write-Host "1) Criando veiculo: $plate"
$vehicle = Invoke-RestMethod -Method Post -Uri "$base/vehicles" -ContentType 'application/json' -Body (@{plate=$plate; brand='Fiat'; model='Argo'} | ConvertTo-Json)

Write-Host "2) Criando e ativando TAG"
$tag = Invoke-RestMethod -Method Post -Uri "$base/vehicles/$($vehicle.id)/tags"
Invoke-RestMethod -Method Patch -Uri "$base/tags/$($tag.id)/activate" | Out-Null

Write-Host "3) Adicionando R$ 50 de saldo"
$recharge = Invoke-RestMethod -Method Post -Uri "$base/tags/$($tag.id)/recharges" -ContentType 'application/json' -Body (@{amount=50.00; reference="REC-$ref"} | ConvertTo-Json)

Write-Host "4) Passagem de R$ 12,50"
$tollBody = @{tagId=$tag.id; eventId="TOLL-$ref"; plaza='Pedagio Demonstracao'; amount=12.50} | ConvertTo-Json
$toll = Invoke-RestMethod -Method Post -Uri "$base/toll-passages" -ContentType 'application/json' -Body $tollBody

Write-Host "5) Reenviando a mesma passagem (idempotencia)"
$retry = Invoke-RestMethod -Method Post -Uri "$base/toll-passages" -ContentType 'application/json' -Body $tollBody

$wallet = Invoke-RestMethod -Method Get -Uri "$base/tags/$($tag.id)/wallet"
Write-Host "TAG: $($tag.code)"
Write-Host "Saldo final: R$ $($wallet.balance) (esperado: 37.50)"
Write-Host "Reenvio reconhecido: $($retry.replayed) (esperado: True)"
if ($wallet.balance -ne 37.50 -or $retry.replayed -ne $true) {
    throw "Falha na verificacao do fluxo demonstrativo"
}
Write-Host "Demonstracao concluida com sucesso!" -ForegroundColor Green
