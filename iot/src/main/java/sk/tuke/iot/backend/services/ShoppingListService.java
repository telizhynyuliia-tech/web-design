package sk.tuke.iot.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sk.tuke.iot.backend.models.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ShoppingListService {

    @Autowired
    private DataService dataService;

    // Get entire shopping list
    public List<ShoppingItem> getShoppingList() {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsData = (List<Map<String, Object>>) data.get("items");

        if (itemsData == null) {
            return new ArrayList<>();
        }

        List<ShoppingItem> items = new ArrayList<>();
        for (Map<String, Object> itemData : itemsData) {
            items.add(mapToShoppingItem(itemData));
        }

        return items;
    }

    // Add item manually
    public ShoppingItem addItem(String itemName, String details,
                                double targetAmount, String unit) {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");

        if (items == null) {
            items = new ArrayList<>();
            data.put("items", items);
        }

        // Generate new ID
        int newId = 1;
        if (!items.isEmpty()) {
            newId = items.stream()
                    .mapToInt(item -> {
                        Object idObj = item.get("id");
                        if (idObj instanceof Double) {
                            return ((Double) idObj).intValue();
                        } else if (idObj instanceof Integer) {
                            return (Integer) idObj;
                        }
                        return 0;
                    })
                    .max()
                    .orElse(0) + 1;
        }

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ISO_DATE_TIME);

        Map<String, Object> newItem = new HashMap<>();
        newItem.put("id", newId);
        newItem.put("itemName", itemName);
        newItem.put("details", details);
        newItem.put("shelfId", null);
        newItem.put("targetAmount", targetAmount);
        newItem.put("unit", unit);
        newItem.put("isPurchased", false);
        newItem.put("autoAdded", false);
        newItem.put("addedAt", timestamp);

        items.add(newItem);

        // ✅ IMPORTANT: SAVE FILE!
        dataService.saveShoppingList(data);

        System.out.println("✅ Item added to shopping list: " + itemName);

        return mapToShoppingItem(newItem);
    }

    // Mark as purchased
    public boolean markAsPurchased(int id) {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");

        if (items == null) return false;

        boolean found = false;
        for (Map<String, Object> item : items) {
            Object idObj = item.get("id");
            int itemId = idObj instanceof Double ?
                    ((Double) idObj).intValue() :
                    (Integer) idObj;

            if (itemId == id) {
                item.put("isPurchased", true);
                found = true;
                break;
            }
        }

        if (found) {
            // ✅ IMPORTANT: SAVE FILE!
            dataService.saveShoppingList(data);
            System.out.println("✅ Item marked as purchased: " + id);
        }

        return found;
    }

    // Delete item
    public boolean deleteItem(int id) {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");

        if (items == null) return false;

        boolean removed = items.removeIf(item -> {
            Object idObj = item.get("id");
            int itemId = idObj instanceof Double ?
                    ((Double) idObj).intValue() :
                    (Integer) idObj;
            return itemId == id;
        });

        if (removed) {
            // ✅ IMPORTANT: SAVE FILE!
            dataService.saveShoppingList(data);
            System.out.println("✅ Item deleted: " + id);
        }

        return removed;
    }

    // Delete all purchased items
    public int deletePurchased() {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");

        if (items == null) return 0;

        int sizeBefore = items.size();
        items.removeIf(item -> {
            Object purchasedObj = item.get("isPurchased");
            return purchasedObj != null && (Boolean) purchasedObj;
        });
        int sizeAfter = items.size();

        // ✅ IMPORTANT: SAVE FILE!
        dataService.saveShoppingList(data);

        int deletedCount = sizeBefore - sizeAfter;
        System.out.println("✅ Deleted purchased items: " + deletedCount);

        return deletedCount;
    }

    // Automatic addition (called when stock is low)
    public void autoAddFromShelf(Shelf shelf) {
        System.out.println("========================================");
        System.out.println("📦 autoAddFromShelf called for: " + shelf.getName());
        System.out.println("   Shelf ID: " + shelf.getId());
        System.out.println("   Target: " + shelf.getTargetWeight() + shelf.getUnit());

        Map<String, Object> data = dataService.loadShoppingList();
        System.out.println("   Shopping list data loaded: " + (data != null ? "YES" : "NULL"));

        if (data == null) {
            System.err.println("❌ ERROR: Shopping list data is NULL!");
            return;
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");
        System.out.println("   Items list: " + (items != null ? items.size() + " items" : "NULL"));

        if (items == null) {
            System.out.println("   Creating new items list...");
            items = new ArrayList<>();
            data.put("items", items);
        }

        // Check: Does an item from this shelf already exist?
        final List<Map<String, Object>> finalItems = items;
        boolean exists = items.stream()
                .anyMatch(item -> {
                    Object shelfIdObj = item.get("shelfId");
                    if (shelfIdObj == null) return false;

                    int itemShelfId = shelfIdObj instanceof Double ?
                            ((Double) shelfIdObj).intValue() :
                            (Integer) shelfIdObj;

                    Object isPurchasedObj = item.get("isPurchased");
                    boolean isPurchased = isPurchasedObj != null && (Boolean) isPurchasedObj;

                    return itemShelfId == shelf.getId() && !isPurchased;
                });

        System.out.println("   Already exists? " + exists);

        if (exists) {
            System.out.println("⚠️ Item already in shopping list - SKIPPING");
            System.out.println("========================================");
            return;
        }

        // Generate new ID
        int newId = 1;
        if (!items.isEmpty()) {
            newId = items.stream()
                    .mapToInt(item -> {
                        Object idObj = item.get("id");
                        if (idObj instanceof Double) {
                            return ((Double) idObj).intValue();
                        } else if (idObj instanceof Integer) {
                            return (Integer) idObj;
                        }
                        return 0;
                    })
                    .max()
                    .orElse(0) + 1;
        }

        System.out.println("   New item ID: " + newId);

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ISO_DATE_TIME);

        String details = shelf.getSuggestedProducts() != null &&
                !shelf.getSuggestedProducts().isEmpty() ?
                String.join(", ", shelf.getSuggestedProducts()) : "";

        System.out.println("   Creating new item map...");
        Map<String, Object> newItem = new HashMap<>();
        newItem.put("id", newId);
        newItem.put("itemName", shelf.getName());
        newItem.put("details", details);
        newItem.put("shelfId", shelf.getId());
        newItem.put("targetAmount", shelf.getTargetWeight());
        newItem.put("unit", shelf.getUnit());
        newItem.put("isPurchased", false);
        newItem.put("autoAdded", true);
        newItem.put("addedAt", timestamp);

        System.out.println("   Item details: " + newItem);
        System.out.println("   Adding item to list...");
        items.add(newItem);
        System.out.println("   Items count after add: " + items.size());

        // Save file!
        System.out.println("   Calling saveShoppingList...");
        try {
            dataService.saveShoppingList(data);
            System.out.println("✅ Item saved successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error saving: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("========================================");
    }

    // Helper method to convert Map to ShoppingItem
    private ShoppingItem mapToShoppingItem(Map<String, Object> map) {
        Object idObj = map.get("id");
        int id = idObj instanceof Double ?
                ((Double) idObj).intValue() :
                (Integer) idObj;

        String itemName = (String) map.get("itemName");
        String details = (String) map.get("details");

        Integer shelfId = null;
        Object shelfIdObj = map.get("shelfId");
        if (shelfIdObj instanceof Double) {
            shelfId = ((Double) shelfIdObj).intValue();
        } else if (shelfIdObj instanceof Integer) {
            shelfId = (Integer) shelfIdObj;
        }

        Object amountObj = map.get("targetAmount");
        double targetAmount = amountObj instanceof Double ?
                (Double) amountObj :
                ((Integer) amountObj).doubleValue();

        String unit = (String) map.get("unit");
        boolean isPurchased = (Boolean) map.get("isPurchased");
        boolean autoAdded = (Boolean) map.get("autoAdded");
        String addedAt = (String) map.get("addedAt");

        return new ShoppingItem(id, itemName, details, shelfId,
                targetAmount, unit, isPurchased,
                autoAdded, addedAt);
    }

    public void removeFromShelfIfExists(int shelfId) {
        Map<String, Object> data = dataService.loadShoppingList();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");

        if (items == null) return;

        boolean removed = items.removeIf(item -> {
            Object shelfIdObj = item.get("shelfId");
            if (shelfIdObj == null) return false;

            int itemShelfId = shelfIdObj instanceof Double ?
                    ((Double) shelfIdObj).intValue() :
                    (Integer) shelfIdObj;

            // Remove only if NOT purchased
            Object isPurchasedObj = item.get("isPurchased");
            boolean isPurchased = isPurchasedObj != null && (Boolean) isPurchasedObj;

            return itemShelfId == shelfId && !isPurchased;
        });

        if (removed) {
            dataService.saveShoppingList(data);
            System.out.println("🗑️ Auto-removed from shopping list: shelf " + shelfId);
        }
    }
}