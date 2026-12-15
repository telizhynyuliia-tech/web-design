// Base API URL
const API_URL = 'http://localhost:8080/api';

// Functions for working with notifications
async function getNotifications() {
    try {
        const response = await fetch(`${API_URL}/notifications`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching notifications:', error);
        return [];
    }
}

async function getNotificationStats() {
    try {
        const response = await fetch(`${API_URL}/notifications/stats`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching stats:', error);
        return null;
    }
}

// Functions for working with the refrigerator
async function getShelves() {
    try {
        const response = await fetch(`${API_URL}/fridge/shelves`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching shelves:', error);
        return [];
    }
}

async function getShelf(id) {
    try {
        const response = await fetch(`${API_URL}/fridge/shelves/${id}`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching shelf:', error);
        return null;
    }
}

async function getClimate() {
    try {
        const response = await fetch(`${API_URL}/fridge/climate`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching climate:', error);
        return null;
    }
}

// Functions for working with the shopping list
async function getShoppingList() {
    try {
        const response = await fetch(`${API_URL}/shopping-list`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching shopping list:', error);
        return [];
    }
}

async function addToShoppingList(itemName, amount, unit) {
    try {
        const response = await fetch(`${API_URL}/shopping-list`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                itemName: itemName,
                details: '',
                targetAmount: amount,
                unit: unit
            })
        });
        return await response.json();
    } catch (error) {
        console.error('Error adding item:', error);
        return null;
    }
}

async function markAsPurchased(id) {
    try {
        const response = await fetch(`${API_URL}/shopping-list/${id}`, {
            method: 'PUT'
        });
        return await response.json();
    } catch (error) {
        console.error('Error marking as purchased:', error);
        return null;
    }
}

async function deleteShoppingItem(id) {
    try {
        const response = await fetch(`${API_URL}/shopping-list/${id}`, {
            method: 'DELETE'
        });
        return await response.json();
    } catch (error) {
        console.error('Error deleting item:', error);
        return null;
    }
}

// Functions for settings
async function getSettings() {
    try {
        const response = await fetch(`${API_URL}/settings`);
        return await response.json();
    } catch (error) {
        console.error('Error fetching settings:', error);
        return null;
    }
}

async function updateShelf(id, name, targetWeight) {
    try {
        const response = await fetch(`${API_URL}/settings/shelves/${id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                name: name,
                targetWeight: targetWeight
            })
        });
        return await response.json();
    } catch (error) {
        console.error('Error updating shelf:', error);
        return null;
    }
}