// 仪表板脚本
async function loadDashboard() {
    try {
        const data = await request('/dashboard');
        document.getElementById('purchaseCount').textContent = data.purchaseCount;
        document.getElementById('salesCount').textContent = data.salesCount;
        document.getElementById('stockCount').textContent = data.stockCount;
        document.getElementById('salesAmount').textContent = '¥' + (data.totalSalesAmount || 0);

        document.getElementById('lowStocksBody').innerHTML = (data.lowStocks || []).map(s =>
            `<tr><td>${s.productName}</td><td>${s.stockNum}</td></tr>`).join('') ||
            '<tr><td colspan="2" class="text-center">暂无</td></tr>';
        document.getElementById('lowestSalesBody').innerHTML = (data.lowestSalesProducts || []).map(p =>
            `<tr><td>${p.productName}</td><td>${p.totalNum}</td></tr>`).join('') ||
            '<tr><td colspan="2" class="text-center">暂无</td></tr>';
        document.getElementById('topPurchaseBody').innerHTML = (data.topPurchaseProducts || []).map(p =>
            `<tr><td>${p.productName}</td><td>${p.totalNum}</td></tr>`).join('') ||
            '<tr><td colspan="2" class="text-center">暂无</td></tr>';
        document.getElementById('leastPurchaseBody').innerHTML = (data.leastPurchaseProducts || []).map(p =>
            `<tr><td>${p.productName}</td><td>${p.totalNum}</td></tr>`).join('') ||
            '<tr><td colspan="2" class="text-center">暂无</td></tr>';
    } catch (e) {
        console.error('加载仪表板失败', e);
    }
}

loadDashboard();
