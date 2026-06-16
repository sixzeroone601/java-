let formModal;
async function loadList() {
    const keyword = document.getElementById('searchInput').value;
    const url = keyword ? `/sales?productName=${encodeURIComponent(keyword)}` : '/sales';
    const data = await request(url);
    document.getElementById('listBody').innerHTML = data.map(s => `
        <tr>
            <td>${s.id}</td>
            <td>${s.productName}</td>
            <td>${s.salesNum}</td>
            <td>¥${s.salesPrice}</td>
            <td>¥${s.totalAmount || 0}</td>
            <td>${s.salesDate}</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick='openEditModal(${JSON.stringify(s)})'>编辑</button>
                <button class="btn btn-sm btn-danger" onclick="del(${s.id})">删除</button>
            </td>
        </tr>
    `).join('') || '<tr><td colspan="7" class="text-center">暂无数据</td></tr>';
}

function openAddModal() {
    document.getElementById('modalTitle').textContent = '新增销售';
    document.getElementById('formId').value = '';
    document.getElementById('dataForm').reset();
    document.getElementById('formDate').value = getToday();
    formModal.show();
}

function openEditModal(s) {
    document.getElementById('modalTitle').textContent = '编辑销售';
    document.getElementById('formId').value = s.id;
    document.getElementById('formProductName').value = s.productName;
    document.getElementById('formNum').value = s.salesNum;
    document.getElementById('formPrice').value = s.salesPrice;
    document.getElementById('formDate').value = s.salesDate;
    formModal.show();
}

async function save() {
    const id = document.getElementById('formId').value;
    const dto = {
        productName: document.getElementById('formProductName').value,
        salesNum: parseInt(document.getElementById('formNum').value),
        salesPrice: parseFloat(document.getElementById('formPrice').value),
        salesDate: document.getElementById('formDate').value
    };
    if (id) {
        await request(`/sales/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
    } else {
        await request('/sales', { method: 'POST', body: JSON.stringify(dto) });
    }
    formModal.hide();
    loadList();
}

async function del(id) {
    if (confirm('确认删除？')) {
        await request(`/sales/${id}`, { method: 'DELETE' });
        loadList();
    }
}

document.addEventListener('DOMContentLoaded', () => {
    formModal = new bootstrap.Modal(document.getElementById('formModal'));
    document.getElementById('formDate').value = getToday();
    loadList();
});
