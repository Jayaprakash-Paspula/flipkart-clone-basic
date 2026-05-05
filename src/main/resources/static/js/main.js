// Main JavaScript for Flipkart Clone

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    checkAuthStatus();
    updateNavigation();
});

// Check authentication status
function checkAuthStatus() {
    const token = localStorage.getItem('token');
    const user = localStorage.getItem('user');

    if (token && user) {
        console.log('User authenticated:', JSON.parse(user).email);
    } else {
        console.log('User not authenticated');
    }
}

// Update navigation based on auth status
function updateNavigation() {
    const token = localStorage.getItem('token');
    const loginLink = document.querySelector('a[href="/login"]');
    const logoutLink = document.querySelector('a[href="/logout"]');
    const cartLink = document.querySelector('a[href="/cart"]');

    if (token) {
        if (loginLink) loginLink.style.display = 'none';
        if (logoutLink) logoutLink.style.display = 'block';
        if (cartLink) cartLink.style.display = 'block';
    } else {
        if (loginLink) loginLink.style.display = 'block';
        if (logoutLink) logoutLink.style.display = 'none';
    }
}

// Logout function
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('user');
    window.location.href = '/';
}

// Format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}

// Format date
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });
}

// API Helper functions
const API = {
    baseUrl: '/api',

    // Get auth token
    getToken() {
        return localStorage.getItem('token');
    },

    // Make API request
    async request(endpoint, options = {}) {
        const token = this.getToken();
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers,
        };

        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const response = await fetch(`${this.baseUrl}${endpoint}`, {
            ...options,
            headers,
        });

        if (!response.ok) {
            if (response.status === 401) {
                logout();
            }
            throw new Error(`API request failed: ${response.statusText}`);
        }

        return await response.json();
    },

    // Products
    products: {
        getAll(page = 0, size = 12) {
            return API.request(`/products?page=${page}&size=${size}`);
        },

        getById(id) {
            return API.request(`/products/${id}`);
        },

        getByCategory(categoryId, page = 0, size = 12) {
            return API.request(`/products/category/${categoryId}?page=${page}&size=${size}`);
        },

        search(query, page = 0, size = 12) {
            return API.request(`/products/search?query=${query}&page=${page}&size=${size}`);
        },

        create(data) {
            return API.request('/products', {
                method: 'POST',
                body: JSON.stringify(data),
            });
        },

        update(id, data) {
            return API.request(`/products/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data),
            });
        },

        delete(id) {
            return API.request(`/products/${id}`, {
                method: 'DELETE',
            });
        },
    },

    // Categories
    categories: {
        getAll() {
            return API.request('/categories');
        },

        getById(id) {
            return API.request(`/categories/${id}`);
        },

        create(data) {
            return API.request('/categories', {
                method: 'POST',
                body: JSON.stringify(data),
            });
        },

        update(id, data) {
            return API.request(`/categories/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data),
            });
        },

        delete(id) {
            return API.request(`/categories/${id}`, {
                method: 'DELETE',
            });
        },
    },

    // Cart
    cart: {
        getCart() {
            return API.request('/cart');
        },

        addItem(productId, quantity = 1) {
            return API.request(`/cart/add/${productId}?quantity=${quantity}`, {
                method: 'POST',
            });
        },

        updateItem(cartItemId, quantity) {
            return API.request(`/cart/update/${cartItemId}?quantity=${quantity}`, {
                method: 'PUT',
            });
        },

        removeItem(cartItemId) {
            return API.request(`/cart/remove/${cartItemId}`, {
                method: 'DELETE',
            });
        },

        clear() {
            return API.request('/cart/clear', {
                method: 'DELETE',
            });
        },
    },

    // Orders
    orders: {
        getAll(page = 0, size = 10) {
            return API.request(`/orders?page=${page}&size=${size}`);
        },

        getById(id) {
            return API.request(`/orders/${id}`);
        },

        getByOrderNumber(orderNumber) {
            return API.request(`/orders/number/${orderNumber}`);
        },

        place(data) {
            return API.request('/orders', {
                method: 'POST',
                body: JSON.stringify(data),
            });
        },

        cancel(id) {
            return API.request(`/orders/${id}/cancel`, {
                method: 'PUT',
            });
        },

        updateStatus(id, status) {
            return API.request(`/orders/${id}/status?status=${status}`, {
                method: 'PUT',
            });
        },
    },

    // Auth
    auth: {
        register(data) {
            return API.request('/auth/register', {
                method: 'POST',
                body: JSON.stringify(data),
            });
        },

        login(data) {
            return API.request('/auth/login', {
                method: 'POST',
                body: JSON.stringify(data),
            });
        },
    },
};

// Handle logout link clicks
document.addEventListener('DOMContentLoaded', function() {
    const logoutLinks = document.querySelectorAll('a[href="/logout"]');
    logoutLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            logout();
        });
    });

    // Protect cart and checkout pages
    const currentPath = window.location.pathname;
    if (['/cart', '/checkout', '/orders'].includes(currentPath)) {
        if (!localStorage.getItem('token')) {
            window.location.href = '/login';
        }
    }
});

// Show notification
function showNotification(message, type = 'info', duration = 3000) {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    document.body.insertBefore(alertDiv, document.body.firstChild);

    setTimeout(() => {
        alertDiv.remove();
    }, duration);
}

// Export API for global use
window.API = API;

