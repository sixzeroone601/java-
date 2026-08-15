const BASE_URL = '/v1';

const api = {
    async login(username, password) {
        const response = await fetch(`${BASE_URL}/user/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });
        return response.json();
    },
    
    async register(username, password, email, phone) {
        const response = await fetch(`${BASE_URL}/user/reg`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password, email, phone })
        });
        return response.json();
    },
    
    async getCurrentUser() {
        const response = await fetch(`${BASE_URL}/user/currentUser`, {
            method: 'GET',
            credentials: 'include'
        });
        const result = await response.json();
        if (result.state === 2000 && result.data) {
            return result.data;
        }
        return null;
    },
    
    async logout() {
        const response = await fetch(`${BASE_URL}/user/logout`, {
            method: 'GET',
            credentials: 'include'
        });
        return response.json();
    },
    
    async getVehicleList(keyword = '') {
        const params = new URLSearchParams();
        if (keyword) {
            params.append('brand', keyword);
            params.append('license', keyword);
        }
        
        const response = await fetch(`${BASE_URL}/vehicle/list?${params.toString()}`, {
            method: 'GET',
            credentials: 'include'
        });
        return response.json();
    },
    
    async addVehicle(vehicleData) {
        const response = await fetch(`${BASE_URL}/vehicle/add`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(vehicleData),
            credentials: 'include'
        });
        return response.json();
    }
};

function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    document.body.appendChild(toast);
    
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => {
            toast.remove();
        }, 300);
    }, 3000);
}