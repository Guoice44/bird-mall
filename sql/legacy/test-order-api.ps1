# 登录获取token
$loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/user/login" -Method POST -Body "username=merchant1&password=123456" -ContentType "application/x-www-form-urlencoded"
$loginData = $loginResponse.Content | ConvertFrom-Json
$token = $loginData.data.token

# 获取订单列表
$orderResponse = Invoke-WebRequest -Uri "http://localhost:8080/merchant/order/list?merchantId=1&pageNum=1&pageSize=10" -Method GET -Headers @{"Authorization"="Bearer $token"}
$orderData = $orderResponse.Content | ConvertFrom-Json

# 输出订单数据
Write-Output "订单数据:"
$orderData.data.list | ConvertTo-Json -Depth 3