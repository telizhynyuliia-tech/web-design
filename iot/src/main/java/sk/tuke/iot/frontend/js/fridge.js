// Load data when page opens
document.addEventListener('DOMContentLoaded', async () => {
    await loadClimate();
    await loadShelves();
});

// Load climate data
async function loadClimate() {
    const climate = await getClimate();

    if (climate) {

        const tempUnit = climate.temperatureUnit || 'celsius';
        const symbol = tempUnit === 'fahrenheit' ? '°F' : tempUnit === 'kelvin' ? 'K' : '°C';

        document.getElementById('climate-temp').textContent = `${climate.temperature}${symbol}`;
        document.getElementById('climate-humidity').textContent = `${climate.humidity}%`;
        document.getElementById('climate-air').textContent = `${climate.airQuality} ppm`;

        // Color depending on status
        const tempElement = document.getElementById('climate-temp');
        if (climate.status === 'warning') {
            tempElement.style.color = '#ff9500';
        } else {
            tempElement.style.color = '#30d158';
        }
    }
}

// Load shelves
async function loadShelves() {
    const shelves = await getShelves();
    const container = document.getElementById('shelves-list');

    if (shelves.length === 0) {
        container.innerHTML = '<div class="empty-state"><div class="empty-state-icon">📭</div><div class="empty-state-text">No shelves</div></div>';
        return;
    }

    container.innerHTML = '';

    // Get detailed information for each shelf
    for (const shelf of shelves) {
        const shelfDetails = await getShelf(shelf.id);

        if (!shelfDetails) continue;

        const shelfDiv = document.createElement('div');
        shelfDiv.className = 'shelf-card';

        // Determine status color
        let statusColor = '#30d158'; // ok
        let statusText = 'Normal';
        if (shelfDetails.status === 'low') {
            statusColor = '#ff9500';
            statusText = 'Low stock';
        } else if (shelfDetails.status === 'error') {
            statusColor = '#ff3b30';
            statusText = 'Error';
        }

        shelfDiv.innerHTML = `
            <div class="shelf-header">
                <div class="shelf-name">${shelfDetails.name}</div>
                <div class="status" style="color: ${statusColor}">${statusText}</div>
            </div>
            <div class="shelf-weight" style="color: ${statusColor}">
                ${Math.round(shelfDetails.currentWeight)}${shelfDetails.unit}
            </div>
            <div class="shelf-target">
                Target weight: ${shelfDetails.targetWeight}${shelfDetails.unit}
            </div>
            <div class="divider"></div>
            <div class="shelf-products">
                ${shelfDetails.suggestedProducts && shelfDetails.suggestedProducts.length > 0
            ? shelfDetails.suggestedProducts.join(', ')
            : 'No products'}
            </div>
        `;

        container.appendChild(shelfDiv);
    }
}