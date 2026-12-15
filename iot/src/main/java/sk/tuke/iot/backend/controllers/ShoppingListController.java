package sk.tuke.iot.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sk.tuke.iot.backend.models.ShoppingItem;
import sk.tuke.iot.backend.services.ShoppingListService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shopping-list")
@CrossOrigin(origins = "*")
public class ShoppingListController {

    @Autowired
    private ShoppingListService shoppingListService;



    // GET /api/shopping-list - entire list
    @GetMapping
    public List<ShoppingItem> getShoppingList() {
        return shoppingListService.getShoppingList();
    }

    // POST /api/shopping-list - add item manually
    @PostMapping
    public ShoppingItem addItem(@RequestBody Map<String, Object> request) {
        String itemName = (String) request.get("itemName");
        String details = (String) request.getOrDefault("details", "");
        double targetAmount = ((Number) request.get("targetAmount")).doubleValue();
        String unit = (String) request.get("unit");

        return shoppingListService.addItem(itemName, details, targetAmount, unit);
    }

    // PUT /api/shopping-list/{id} - mark as purchased
    @PutMapping("/{id}")
    public Map<String, Object> markAsPurchased(@PathVariable int id) {
        boolean success = shoppingListService.markAsPurchased(id);
        return Map.of("success", success);
    }

    // DELETE /api/shopping-list/{id} - delete item
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteItem(@PathVariable int id) {
        boolean success = shoppingListService.deleteItem(id);
        return Map.of("success", success);
    }

    // DELETE /api/shopping-list/purchased - delete all purchased items
    @DeleteMapping("/purchased")
    public Map<String, Object> deletePurchased() {
        int deletedCount = shoppingListService.deletePurchased();
        return Map.of("deletedCount", deletedCount);
    }
}