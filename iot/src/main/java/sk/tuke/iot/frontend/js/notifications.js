// Load data when page opens
document.addEventListener('DOMContentLoaded', async () => {
    await loadStats();
    await loadNotifications();
});

// Load statistics
async function loadStats() {
    const stats = await getNotificationStats();

    if (stats) {
        document.getElementById('stat-low-stock').textContent = stats.lowStockCount || 0;
        document.getElementById('stat-spoiled').textContent = stats.spoiledCount || 0;
        document.getElementById('stat-unread').textContent = stats.unreadNotifications || 0;
    }
}

// Load notifications
async function loadNotifications() {
    const notifications = await getNotifications();
    const container = document.getElementById('notifications-list');

    if (notifications.length === 0) {
        container.innerHTML = '<p style="text-align: center; color: #999; padding: 50px;">No notifications</p>';
        return;
    }

    container.innerHTML = '';

    notifications.forEach(notification => {
        const notifDiv = document.createElement('div');
        notifDiv.className = `notification ${notification.severity}`;

        // Determine icon by type
        let icon = '📢';
        if (notification.type === 'low_stock') icon = '⚠️';
        if (notification.type === 'spoiled') icon = '🚨';
        if (notification.type === 'climate_warning') icon = '🌡️';
        if (notification.type === 'sensor_error') icon = '❌';

        notifDiv.innerHTML = `
            <div class="notification-message">
                ${icon} ${notification.message}
            </div>
            <div class="notification-time">
                ${formatTime(notification.createdAt)}
            </div>
        `;

        container.appendChild(notifDiv);
    });
}

// Format time
function formatTime(timestamp) {
    if (!timestamp) return 'Recently';

    const date = new Date(timestamp);
    const now = new Date();
    const diff = Math.floor((now - date) / 1000 / 60); // minutes

    if (diff < 1) return 'Just now';
    if (diff < 60) return `${diff} min ago`;
    if (diff < 1440) return `${Math.floor(diff / 60)} h ago`;
    return `${Math.floor(diff / 1440)} d ago`;
}