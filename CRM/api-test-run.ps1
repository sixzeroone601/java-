$ErrorActionPreference = "Stop"
$host_ = "http://localhost:8086"
$results = New-Object System.Collections.ArrayList

function Invoke-Api {
    param(
        [string]$No,
        [string]$Group,
        [string]$Name,
        [string]$Method,
        [string]$Path,
        [object]$Body
    )
    $url = "$host_$Path"
    $rec = [ordered]@{
        no = $No; group = $Group; name = $Name; method = $Method; path = $Path
        reqBody = if ($Body) { ($Body | ConvertTo-Json -Compress -Depth 6) } else { "" }
        status = 0; code = $null; message = ""; resp = ""
    }
    try {
        $params = @{ Uri = $url; Method = $Method; ContentType = "application/json"; UseBasicParsing = $true }
        if ($Body) { $params.Body = ([System.Text.Encoding]::UTF8.GetBytes(($Body | ConvertTo-Json -Depth 6))) }
        $r = Invoke-WebRequest @params
        $rec.status = [int]$r.StatusCode
        $rec.resp = $r.Content
    } catch {
        $resp = $_.Exception.Response
        if ($resp) {
            $rec.status = [int]$resp.StatusCode
            try {
                $sr = New-Object System.IO.StreamReader($resp.GetResponseStream())
                $rec.resp = $sr.ReadToEnd()
            } catch { $rec.resp = $_.Exception.Message }
        } else {
            $rec.status = -1
            $rec.resp = $_.Exception.Message
        }
    }
    try {
        $o = $rec.resp | ConvertFrom-Json
        $rec.code = $o.code
        $rec.message = $o.message
    } catch {}
    [void]$results.Add([pscustomobject]$rec)
    return $rec.resp
}

function Get-Id($json) {
    try { return ($json | ConvertFrom-Json).data.id } catch { return $null }
}

# ===== 用户管理 =====
$u1 = Invoke-Api "1.1" "用户管理" "创建用户(管理员)" POST "/api/users" @{ username="admin_$(Get-Random)"; password="123456"; realName="管理员"; role="admin"; status=1 }
$adminId = Get-Id $u1
$u2 = Invoke-Api "1.2" "用户管理" "创建用户(销售)" POST "/api/users" @{ username="sales_$(Get-Random)"; password="123456"; realName="张三"; role="sales"; status=1 }
$salesId = Get-Id $u2
$u3 = Invoke-Api "1.3" "用户管理" "创建用户(经理)" POST "/api/users" @{ username="mgr_$(Get-Random)"; password="123456"; realName="李四"; role="manager"; status=1 }
$mgrId = Get-Id $u3
Invoke-Api "1.4" "用户管理" "获取用户列表" GET "/api/users" $null | Out-Null
Invoke-Api "1.5" "用户管理" "根据ID获取用户" GET "/api/users/$adminId" $null | Out-Null
Invoke-Api "1.6" "用户管理" "根据角色获取用户(sales)" GET "/api/users?role=sales" $null | Out-Null
Invoke-Api "1.7" "用户管理" "根据状态获取用户(status=1)" GET "/api/users?status=1" $null | Out-Null
# 关键修复验证：更新用户不传 password 应成功
Invoke-Api "1.8" "用户管理" "更新用户(不传密码-修复验证)" PUT "/api/users/$salesId" @{ username="sales_upd_$(Get-Random)"; realName="张三-更新"; role="sales"; status=1 } | Out-Null
# 更新用户带 password 也应成功
Invoke-Api "1.8b" "用户管理" "更新用户(带密码)" PUT "/api/users/$salesId" @{ username="sales_upd2_$(Get-Random)"; password="newpass"; realName="张三-改密"; role="sales"; status=1 } | Out-Null
Invoke-Api "1.9" "用户管理" "删除用户(软删除验证)" DELETE "/api/users/$mgrId" $null | Out-Null
Invoke-Api "1.10" "用户管理" "删除后按ID查询(应404业务码)" GET "/api/users/$mgrId" $null | Out-Null

# ===== 客户管理 =====
$c1 = Invoke-Api "2.1" "客户管理" "创建客户(华为)" POST "/api/customers" @{ name="华为技术有限公司"; industry="科技"; source="官网"; status=1; ownerId=$adminId; address="广东省深圳市南山区" }
$cust1 = Get-Id $c1
$c2 = Invoke-Api "2.2" "客户管理" "创建客户(阿里巴巴)" POST "/api/customers" @{ name="阿里巴巴集团"; industry="互联网"; source="转介绍"; status=2; ownerId=$salesId; address="浙江省杭州市西湖区" }
$cust2 = Get-Id $c2
$c3 = Invoke-Api "2.3" "客户管理" "创建客户(腾讯)" POST "/api/customers" @{ name="腾讯科技"; industry="互联网"; source="展会"; status=3; ownerId=$adminId; address="广东省深圳市" }
$cust3 = Get-Id $c3
Invoke-Api "2.4" "客户管理" "获取客户列表" GET "/api/customers" $null | Out-Null
Invoke-Api "2.5" "客户管理" "根据ID获取客户" GET "/api/customers/$cust1" $null | Out-Null
Invoke-Api "2.6" "客户管理" "根据负责人ID查询" GET "/api/customers?ownerId=$adminId" $null | Out-Null
Invoke-Api "2.7" "客户管理" "根据状态查询(status=2)" GET "/api/customers?status=2" $null | Out-Null
Invoke-Api "2.8" "客户管理" "根据名称搜索(华为)" GET "/api/customers?name=%E5%8D%8E%E4%B8%BA" $null | Out-Null
Invoke-Api "2.9" "客户管理" "更新客户" PUT "/api/customers/$cust1" @{ name="华为技术有限公司"; industry="通信科技"; source="官网"; status=2; ownerId=$adminId; address="广东省深圳市龙岗区" } | Out-Null
Invoke-Api "2.10" "客户管理" "删除客户(软删除)" DELETE "/api/customers/$cust3" $null | Out-Null

# ===== 联系人管理 =====
$ct1 = Invoke-Api "3.1" "联系人管理" "创建联系人(主要)" POST "/api/contacts" @{ customerId=$cust1; name="李明"; phone="13800138000"; email="liming@huawei.com"; position="技术总监"; isPrimary=1 }
$con1 = Get-Id $ct1
$ct2 = Invoke-Api "3.2" "联系人管理" "创建联系人(普通)" POST "/api/contacts" @{ customerId=$cust1; name="王芳"; phone="13900139000"; email="wangfang@huawei.com"; position="采购经理"; isPrimary=0 }
$con2 = Get-Id $ct2
$ct3 = Invoke-Api "3.3" "联系人管理" "创建联系人(阿里)" POST "/api/contacts" @{ customerId=$cust2; name="赵强"; phone="13700137000"; email="zhaoqiang@alibaba.com"; position="技术负责人"; isPrimary=1 }
$con3 = Get-Id $ct3
Invoke-Api "3.4" "联系人管理" "获取联系人列表" GET "/api/contacts" $null | Out-Null
Invoke-Api "3.5" "联系人管理" "根据客户ID查询联系人" GET "/api/contacts?customerId=$cust1" $null | Out-Null
Invoke-Api "3.6" "联系人管理" "根据ID获取联系人" GET "/api/contacts/$con1" $null | Out-Null
Invoke-Api "3.7" "联系人管理" "更新联系人" PUT "/api/contacts/$con1" @{ customerId=$cust1; name="李明-更新"; phone="13800138001"; email="liming_new@huawei.com"; position="高级技术总监"; isPrimary=1 } | Out-Null
Invoke-Api "3.8" "联系人管理" "删除联系人" DELETE "/api/contacts/$con3" $null | Out-Null

# ===== 跟进记录管理 =====
$f1 = Invoke-Api "4.1" "跟进记录管理" "创建跟进记录1" POST "/api/follow-ups" @{ customerId=$cust1; contactId=$con1; salesId=$adminId; content="初次沟通，客户对产品感兴趣，需求已记录"; nextFollowDate="2026-06-24" }
$fu1 = Get-Id $f1
$f2 = Invoke-Api "4.2" "跟进记录管理" "创建跟进记录2" POST "/api/follow-ups" @{ customerId=$cust1; contactId=$con1; salesId=$adminId; content="第二次跟进，客户确认需求，准备报价"; nextFollowDate="2026-06-28" }
$fu2 = Get-Id $f2
$f3 = Invoke-Api "4.3" "跟进记录管理" "创建跟进记录3(阿里)" POST "/api/follow-ups" @{ customerId=$cust2; contactId=$con3; salesId=$salesId; content="转介绍客户，初步了解需求"; nextFollowDate="2026-06-25" }
$fu3 = Get-Id $f3
Invoke-Api "4.4" "跟进记录管理" "获取跟进记录列表" GET "/api/follow-ups" $null | Out-Null
Invoke-Api "4.5" "跟进记录管理" "根据客户ID查询" GET "/api/follow-ups?customerId=$cust1" $null | Out-Null
Invoke-Api "4.6" "跟进记录管理" "根据销售ID查询" GET "/api/follow-ups?salesId=$adminId" $null | Out-Null
Invoke-Api "4.7" "跟进记录管理" "根据ID获取跟进记录" GET "/api/follow-ups/$fu1" $null | Out-Null
Invoke-Api "4.8" "跟进记录管理" "更新跟进记录" PUT "/api/follow-ups/$fu1" @{ customerId=$cust1; contactId=$con1; salesId=$adminId; content="初次沟通，客户对产品非常感兴趣，需求已详细记录"; nextFollowDate="2026-06-24" } | Out-Null
Invoke-Api "4.9" "跟进记录管理" "删除跟进记录(软删除)" DELETE "/api/follow-ups/$fu3" $null | Out-Null

# ===== 客户标签管理 =====
$t1 = Invoke-Api "5.1" "客户标签管理" "创建标签(VIP)" POST "/api/customer-tags" @{ customerId=$cust1; tagName="VIP" }
$tag1 = Get-Id $t1
$t2 = Invoke-Api "5.2" "客户标签管理" "创建标签(急需)" POST "/api/customer-tags" @{ customerId=$cust1; tagName="急需" }
$tag2 = Get-Id $t2
$t3 = Invoke-Api "5.3" "客户标签管理" "创建标签(阿里VIP)" POST "/api/customer-tags" @{ customerId=$cust2; tagName="VIP" }
$tag3 = Get-Id $t3
Invoke-Api "5.4" "客户标签管理" "获取标签列表" GET "/api/customer-tags" $null | Out-Null
Invoke-Api "5.5" "客户标签管理" "根据客户ID查询标签" GET "/api/customer-tags?customerId=$cust1" $null | Out-Null
Invoke-Api "5.6" "客户标签管理" "根据ID获取标签" GET "/api/customer-tags/$tag1" $null | Out-Null
Invoke-Api "5.7" "客户标签管理" "删除标签(软删除)" DELETE "/api/customer-tags/$tag3" $null | Out-Null

# ===== 异常与边界测试 =====
Invoke-Api "6.1" "异常测试" "查询不存在的用户" GET "/api/users/999999" $null | Out-Null
Invoke-Api "6.2" "异常测试" "查询不存在的客户" GET "/api/customers/999999" $null | Out-Null
Invoke-Api "6.3" "异常测试" "参数校验失败(空用户名密码)" POST "/api/users" @{ username=""; password="" } | Out-Null
Invoke-Api "6.6" "异常测试" "删除不存在的客户" DELETE "/api/customers/999999" $null | Out-Null

$results | ConvertTo-Json -Depth 6 | Out-File -FilePath "c:\Users\27983\IdeaProjects\CRM\api-test-results.json" -Encoding utf8
$pass = 0; $fail = 0
Write-Output "编号`t业务码`tmessage`t用例"
$results | ForEach-Object {
    $ok = ($_.code -eq 200) -or ($_.no -like "6.*")
    if ($ok) { $pass++ } else { $fail++ }
    Write-Output ("{0}`t{1}`t{2}`t{3}" -f $_.no, $_.code, $_.message, $_.name)
}
Write-Output "----"
Write-Output ("TOTAL={0}  业务成功码200={1}" -f $results.Count, ($results | Where-Object { $_.code -eq 200 }).Count)
