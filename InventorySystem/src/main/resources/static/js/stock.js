let formModal;
async function loadList() {
    const keyword = document.getElementById('searchInput').value;
    const url = keyword ? `/stocks?productName=${encodeURIComponent(keyword)}` : '/stocks';
    const data = await request(url);
    document.getElementById('listBody').innerHTML = data.map(s => {
        const isLow = s.stockNum < 50;
        return `
        <tr class="${isLow ? 'table-warning' : ''}">
            <td>${s.id}</td>
            <td>${s.productName}</td>
            <td>${s.stockNum}${isLow ? ' <span class="badge bg-danger">库存不足</span>' : ''}</td>
            <td>${s.createTime || ''}</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick='openEditModal(${JSON.stringify(s)})'>编辑</button>
                <button class="btn btn-sm btn-danger" onclick="del(${s.id})">删除</button>
            </td>
        </tr>`;
    }).join('') || '<tr><td colspan="5" class="text-center">暂无数据</td></tr>';
}

function openAddModal() {
    document.getElementById('modalTitle').textContent = '新增库存商品';
    document.getElementById('formId').value = '';
    document.getElementById('dataForm').reset();
    formModal.show();
}

function openEditModal(s) {
    document.getElementById('modalTitle').textContent = '编辑库存';
    document.getElementById('formId').value = s.id;
    document.getElementById('formProductName').value = s.productName;
    document.getElementById('formStockNum').value = s.stockNum;
    formModal.show();
}

async function save() {
    const id = document.getElementById('formId').value;
    const dto = {
        productName: document.getElementById('formProductName').value,
        stockNum: parseInt(document.getElementById('formStockNum').value)
    };
    if (id) {
        await request(`/stocks/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
    } else {
        await request('/stocks', { method: 'POST', body: JSON.stringify(dto) });
    }
    formModal.hide();
    loadList();
}

async function del(id) {
    if (confirm('确认删除？')) {
        await request(`/stocks/${id}`, { method: 'DELETE' });
        loadList();
    }
}

document.addEventListener('DOMContentLoaded', () => {
    formModal = new bootstrap.Modal(document.getElementById('formModal'));
    loadList();
});
