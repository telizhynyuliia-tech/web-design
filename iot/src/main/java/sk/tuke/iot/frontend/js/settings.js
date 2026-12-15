// Load data when page opens
document.addEventListener('DOMContentLoaded', async () => {
    await loadSettings();
});

// Load settings
async function loadSettings() {
    const settings = await getSettings();

    if (!settings) return;

    // Load shelves
    const container = document.getElementById('settings-shelves');
    container.innerHTML = '';

    settings.shelves.forEach(shelf => {
        const shelfDiv = document.createElement('div');
        shelfDiv.className = 'card';
        shelfDiv.innerHTML = `
            <div style="margin-bottom: 10px;">
                <strong style="color: #fff;">Shelf ${shelf.id}</strong>
            </div>
            <label>Name</label>
            <input type="text" id="shelf-name-${shelf.id}" value="${shelf.name}">
            
            <label>Target weight (${shelf.unit})</label>
            <input type="number" id="shelf-target-${shelf.id}" value="${shelf.targetWeight}">
            
            <label>Weight sensor</label>
            <input type="text" id="shelf-sensor-${shelf.id}" value="${shelf.weightSensor}" disabled style="opacity: 0.5;">
            
            <button class="btn btn-primary" onclick="saveShelf(${shelf.id})">
                Save shelf ${shelf.id}
            </button>
        `;
        container.appendChild(shelfDiv);
    });

    // Load threshold values
    if (settings.climateThresholds) {
        document.getElementById('min-temp').value = settings.climateThresholds.minTemperature;
        document.getElementById('max-temp').value = settings.climateThresholds.maxTemperature;
        document.getElementById('min-humidity').value = settings.climateThresholds.minHumidity;
        document.getElementById('max-humidity').value = settings.climateThresholds.maxHumidity;
        document.getElementById('air-threshold').value = settings.climateThresholds.airQualityThreshold;
    }
}

// Save shelf settings
async function saveShelf(id) {
    const name = document.getElementById(`shelf-name-${id}`).value;
    const targetWeight = parseFloat(document.getElementById(`shelf-target-${id}`).value);

    if (!name || !targetWeight) {
        alert('Fill in all fields');
        return;
    }

    const result = await updateShelf(id, name, targetWeight);

    if (result && result.success) {
        alert('Shelf updated!');
        await loadSettings();
    } else {
        alert('Error saving');
    }
}

// Save threshold values
async function saveThresholds() {
    alert('Threshold saving function will be added later');
    // TODO: add API endpoint for saving thresholds
}

