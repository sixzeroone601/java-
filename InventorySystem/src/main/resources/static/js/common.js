// 公共工具函数
const API_BASE = '/api';

function showMessage(msg, type = 'info') {
    alert(msg);
}

function getToday() {
    return new Date().toISOString().slice(0, 10);
}

async function request(url, options = {}) {
    options.headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
    const res = await fetch(API_BASE + url, options);
    const result = await res.json();
    if (result.code !== 200) {
        showMessage(result.message || '操作失败', 'error');
        throw new Error(result.message);
    }
    return result.data;
}
