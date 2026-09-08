let formModal;
async function loadList() {
    const keyword = document.getElementById('searchInput').value;
    const url = keyword ? `/purchases?productName=${encodeURIComponent(keyword)}` : '/purchases';
    const data = await request(url);
    document.getElementById('listBody').innerHTML = data.map(p => `
        <tr>
            <td>${p.id}</td>
            <td>${p.productName}</td>
            <td>${p.purchaseNum}</td>
            <td>¥${p.purchasePrice}</td>
            <td>¥${p.totalAmount || 0}</td>
            <td>${p.purchaseDate}</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick='openEditModal(${JSON.stringify(p)})'>编辑</button>
                <button class="btn btn-sm btn-danger" onclick="del(${p.id})">删除</button>
            </td>
        </tr>
    `).join('') || '<tr><td colspan="7" class="text-center">暂无数据</td></tr>';
}

function openAddModal() {
    document.getElementById('modalTitle').textContent = '新增进货';
    document.getElementById('formId').value = '';
    document.getElementById('dataForm').reset();
    document.getElementById('formDate').value = getToday();
    formModal.show();
}

function openEditModal(p) {
    document.getElementById('modalTitle').textContent = '编辑进货';
    document.getElementById('formId').value = p.id;
    document.getElementById('formProductName').value = p.productName;
    document.getElementById('formNum').value = p.purchaseNum;
    document.getElementById('formPrice').value = p.purchasePrice;
    document.getElementById('formDate').value = p.purchaseDate;
    formModal.show();
}

async function save() {
    const id = document.getElementById('formId').value;
    const dto = {
        productName: document.getElementById('formProductName').value,
        purchaseNum: parseInt(document.getElementById('formNum').value),
        purchasePrice: parseFloat(document.getElementById('formPrice').value),
        purchaseDate: document.getElementById('formDate').value
    };
    if (id) {
        await request(`/purchases/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
    } else {
        await request('/purchases', { method: 'POST', body: JSON.stringify(dto) });
    }
    formModal.hide();
    loadList();
}

async function del(id) {
    if (confirm('确认删除？')) {
        await request(`/purchases/${id}`, { method: 'DELETE' });
        loadList();
    }
}

document.addEventListener('DOMContentLoaded', () => {
    formModal = new bootstrap.Modal(document.getElementById('formModal'));
    document.getElementById('formDate').value = getToday();
    loadList();
});
