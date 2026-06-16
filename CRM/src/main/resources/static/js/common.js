/**
 * CRM System - Common JavaScript Module
 */

// API Base URL
const API_BASE_URL = '/api';

// Toast Notification
function showToast(message, type = 'success') {
    const toastContainer = document.getElementById('toast-container') || createToastContainer();
    const toast = document.createElement('div');
    toast.className = `toast show fade-in`;
    toast.innerHTML = `
        <div class="toast-body d-flex align-items-center gap-2">
            <i class="bi ${type === 'success' ? 'bi-check-circle-fill text-success' : type === 'error' ? 'bi-x-circle-fill text-danger' : 'bi-exclamation-circle-fill text-warning'}"></i>
            <span>${message}</span>
            <button type="button" class="btn-close ms-auto" onclick="this.parentElement.parentElement.remove()"></button>
        </div>
    `;
    toastContainer.appendChild(toast);
    setTimeout(() => toast.remove(), 5000);
}

function createToastContainer() {
    const container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
    return container;
}

// API Request Helper
async function apiRequest(endpoint, method = 'GET', data = null) {
    const options = {
        method,
        headers: {
            'Content-Type': 'application/json'
        }
    };
    if (data) {
        options.body = JSON.stringify(data);
    }
    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, options);
        const result = await response.json();
        if (result.code !== 200) {
            throw new Error(result.message || '请求失败');
        }
        return result.data;
    } catch (error) {
        showToast(error.message, 'error');
        throw error;
    }
}

// Format Date
function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    });
}

// Format Date Time
function formatDateTime(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Get Status Text
function getStatusText(status) {
    const statusMap = {
        1: '潜在',
        2: '跟进中',
        3: '已成交',
        4: '流失'
    };
    return statusMap[status] || '未知';
}

// Get Status Badge Class
function getStatusBadgeClass(status) {
    return `badge-status-${status}`;
}

// Get Role Text
function getRoleText(role) {
    const roleMap = {
        'admin': '管理员',
        'sales': '销售',
        'manager': '经理'
    };
    return roleMap[role] || role;
}

// Get Role Badge Class
function getRoleBadgeClass(role) {
    return `badge-role-${role}`;
}

// Get User Status Text
function getUserStatusText(status) {
    return status === 1 ? '启用' : '禁用';
}

// Confirm Delete
function confirmDelete(message = '确定要删除吗？') {
    return confirm(message);
}

// Loading Spinner HTML
function getLoadingSpinner() {
    return `
        <div class="loading-spinner">
            <div class="spinner"></div>
        </div>
    `;
}

// Empty State HTML
function getEmptyState(icon, title, message) {
    return `
        <div class="empty-state">
            <i class="bi ${icon}"></i>
            <h5>${title}</h5>
            <p>${message}</p>
        </div>
    `;
}

// Create Modal
function createModal(id, title, content, footer = '') {
    return `
        <div class="modal fade" id="${id}" tabindex="-1">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">${title}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        ${content}
                    </div>
                    ${footer ? `<div class="modal-footer">${footer}</div>` : ''}
                </div>
            </div>
        </div>
    `;
}

// Sidebar Toggle
function toggleSidebar() {
    const sidebar = document.querySelector('.sidebar');
    sidebar.classList.toggle('show');
}

// Export functions
window.crm = {
    showToast,
    apiRequest,
    formatDate,
    formatDateTime,
    getStatusText,
    getStatusBadgeClass,
    getRoleText,
    getRoleBadgeClass,
    getUserStatusText,
    confirmDelete,
    getLoadingSpinner,
    getEmptyState,
    createModal,
    toggleSidebar,
    API_BASE_URL
};