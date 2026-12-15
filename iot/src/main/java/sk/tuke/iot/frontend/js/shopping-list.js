// Load data when page opens
document.addEventListener('DOMContentLoaded', async () => {
    await loadShoppingList();
});

// Load shopping list
async function loadShoppingList() {
    const items = await getShoppingList();
    const container = document.getElementById('shopping-list');

    if (items.length === 0) {
        container.innerHTML = '<div class="empty-state"><div class="empty-state-icon">✅</div><div class="empty-state-text">List is empty</div></div>';
        return;
    }

    container.innerHTML = '';

    items.forEach(item => {
        const itemDiv = document.createElement('div');
        itemDiv.className = `shopping-item ${item.purchased ? 'purchased' : ''}`;

        itemDiv.innerHTML = `
            <div class="shopping-item-info">
                <div class="shopping-item-name">${item.itemName}</div>
                <div class="shopping-item-details">
                    ${item.targetAmount}${item.unit}
                    ${item.details ? ' • ' + item.details : ''}
                    ${item.autoAdded ? ' • Auto' : ''}
                </div>
            </div>
            <div class="shopping-item-actions">
                ${!item.purchased ? `
                    <button class="icon-btn" onclick="togglePurchased(${item.id})" title="Mark as purchased">
                        ✓
                    </button>
                ` : ''}
                <button class="icon-btn" onclick="deleteItem(${item.id})" title="Delete">
                    ✕
                </button>
            </div>
        `;

        container.appendChild(itemDiv);
    });
}

// Show add form
function showAddForm() {
    document.getElementById('add-form').style.display = 'block';
}

// Hide add form
function hideAddForm() {
    document.getElementById('add-form').style.display = 'none';
    document.getElementById('new-item-name').value = '';
    document.getElementById('new-item-amount').value = '';
    document.getElementById('new-item-unit').value = '';
}

// Add new item
async function addNewItem() {
    const name = document.getElementById('new-item-name').value.trim();
    const amount = parseFloat(document.getElementById('new-item-amount').value);
    const unit = document.getElementById('new-item-unit').value.trim();

    if (!name || !amount || !unit) {
        alert('Fill in all fields');
        return;
    }

    await addToShoppingList(name, amount, unit);
    hideAddForm();
    await loadShoppingList();
}

// Mark as purchased
async function togglePurchased(id) {
    await markAsPurchased(id);
    await loadShoppingList();
}

// Delete item
async function deleteItem(id) {
    if (confirm('Delete item?')) {
        await deleteShoppingItem(id);
        await loadShoppingList();
    }
}

// Clear purchased items
async function clearPurchased() {
    if (confirm('Delete all purchased items?')) {
        // Need to add endpoint in API for bulk deletion
        const items = await getShoppingList();
        for (const item of items) {
            if (item.purchased) {
                await deleteShoppingItem(item.id);
            }
        }
        await loadShoppingList();
    }
}