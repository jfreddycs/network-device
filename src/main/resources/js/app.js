// Network Configurator Application JavaScript

// Form validation helpers
function validateIPv4(ip) {
    const pattern = /^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/;
    return pattern.test(ip);
}

function validateIPv6(ip) {
    const pattern = /^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$/;
    return pattern.test(ip);
}

function validateMAC(mac) {
    const pattern = /^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$/;
    return pattern.test(mac);
}

// Format MAC address to consistent format
function formatMACAddress(mac) {
    return mac.replace(/-/g, ':').toUpperCase();
}

// Show notification
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.innerHTML = `
        <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'}"></i>
        <span>${message}</span>
        <button onclick="this.parentElement.remove()">&times;</button>
    `;

    document.body.appendChild(notification);

    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (notification.parentElement) {
            notification.remove();
        }
    }, 5000);
}

// Load devices via API
async function loadDevices() {
    try {
        const response = await fetch('/devices/api/devices');
        return await response.json();
    } catch (error) {
        console.error('Error loading devices:', error);
        return [];
    }
}

// Load logs via API
async function loadLogs() {
    try {
        const response = await fetch('/devices/api/logs');
        return await response.json();
    } catch (error) {
        console.error('Error loading logs:', error);
        return [];
    }
}

// Initialize form validation
function initializeFormValidation() {
    const forms = document.querySelectorAll('form[needs-validation]');

    forms.forEach(form => {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }

            form.classList.add('was-validated');
        });
    });
}

// Real-time validation for IP fields
function initializeRealTimeValidation() {
    const ipInputs = document.querySelectorAll('input[type="text"][placeholder*="IP"], input[placeholder*="ip"]');

    ipInputs.forEach(input => {
        input.addEventListener('blur', function() {
            const value = this.value.trim();
            if (value) {
                if (validateIPv4(value)) {
                    this.classList.remove('is-invalid');
                    this.classList.add('is-valid');
                } else if (validateIPv6(value)) {
                    this.classList.remove('is-invalid');
                    this.classList.add('is-valid');
                } else {
                    this.classList.remove('is-valid');
                    this.classList.add('is-invalid');
                }
            }
        });
    });
}

// Initialize tooltips
function initializeTooltips() {
    const tooltips = document.querySelectorAll('[data-tooltip]');

    tooltips.forEach(element => {
        element.addEventListener('mouseenter', function() {
            const tooltip = document.createElement('div');
            tooltip.className = 'tooltip';
            tooltip.textContent = this.dataset.tooltip;
            document.body.appendChild(tooltip);

            const rect = this.getBoundingClientRect();
            tooltip.style.left = rect.left + 'px';
            tooltip.style.top = (rect.top - tooltip.offsetHeight - 10) + 'px';

            this.tooltipElement = tooltip;
        });

        element.addEventListener('mouseleave', function() {
            if (this.tooltipElement) {
                this.tooltipElement.remove();
            }
        });
    });
}

// Auto-refresh functionality
class AutoRefresher {
    constructor(interval = 10000) {
        this.interval = interval;
        this.timer = null;
        this.enabled = false;
    }

    start(callback) {
        if (this.enabled) return;

        this.enabled = true;
        this.timer = setInterval(callback, this.interval);
    }

    stop() {
        if (!this.enabled) return;

        this.enabled = false;
        clearInterval(this.timer);
    }

    toggle(callback) {
        if (this.enabled) {
            this.stop();
        } else {
            this.start(callback);
        }
        return this.enabled;
    }
}

// Export configuration
function exportConfiguration(deviceId) {
    fetch(`/devices/api/export/${deviceId}`)
        .then(response => response.blob())
        .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `device-config-${deviceId}.xml`;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);
        })
        .catch(error => {
            console.error('Export error:', error);
            showNotification('Failed to export configuration', 'error');
        });
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeFormValidation();
    initializeRealTimeValidation();
    initializeTooltips();

    // Add CSS for validation states
    const style = document.createElement('style');
    style.textContent = `
        .is-valid { border-color: #10b981 !important; }
        .is-invalid { border-color: #ef4444 !important; }
        .was-validated .form-control:invalid { border-color: #ef4444; }
        .notification {
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 1rem 1.5rem;
            border-radius: 0.5rem;
            display: flex;
            align-items: center;
            gap: 0.75rem;
            z-index: 1000;
            animation: slideIn 0.3s ease;
            max-width: 400px;
        }
        .notification-success {
            background-color: #d1fae5;
            color: #065f46;
            border: 1px solid #a7f3d0;
        }
        .notification-error {
            background-color: #fee2e2;
            color: #991b1b;
            border: 1px solid #fecaca;
        }
        .notification-info {
            background-color: #dbeafe;
            color: #1e40af;
            border: 1px solid #bfdbfe;
        }
        .notification button {
            background: none;
            border: none;
            font-size: 1.5rem;
            cursor: pointer;
            padding: 0;
            margin-left: auto;
        }
        @keyframes slideIn {
            from { transform: translateX(100%); opacity: 0; }
            to { transform: translateX(0); opacity: 1; }
        }
    `;
    document.head.appendChild(style);

    // Check for notifications in sessionStorage
    const notification = sessionStorage.getItem('notification');
    if (notification) {
        const { message, type } = JSON.parse(notification);
        showNotification(message, type);
        sessionStorage.removeItem('notification');
    }
});

// Utility function to copy to clipboard
function copyToClipboard(text) {
    navigator.clipboard.writeText(text)
        .then(() => showNotification('Copied to clipboard!', 'success'))
        .catch(() => showNotification('Failed to copy', 'error'));
}

// Session management
const SessionManager = {
    getDeviceCount() {
        return parseInt(localStorage.getItem('deviceCount') || '0');
    },

    setDeviceCount(count) {
        localStorage.setItem('deviceCount', count.toString());
    },

    getLastActivity() {
        return localStorage.getItem('lastActivity');
    },

    updateLastActivity() {
        localStorage.setItem('lastActivity', new Date().toISOString());
    }
};

// Initialize session
SessionManager.updateLastActivity();

// Export functions for global use
window.NetworkConfigurator = {
    validateIPv4,
    validateIPv6,
    validateMAC,
    formatMACAddress,
    showNotification,
    loadDevices,
    loadLogs,
    exportConfiguration,
    copyToClipboard,
    SessionManager
};