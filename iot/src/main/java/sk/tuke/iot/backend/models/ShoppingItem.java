package sk.tuke.iot.backend.models;

public class ShoppingItem {
    private int id;
    private String itemName;
    private String details;
    private Integer shelfId;  // может быть null
    private double targetAmount;
    private String unit;
    private boolean isPurchased;
    private boolean autoAdded;
    private String addedAt;

    // Конструктор по умолчанию
    public ShoppingItem() {}

    // Конструктор с параметрами
    public ShoppingItem(int id, String itemName, String details, Integer shelfId,
                        double targetAmount, String unit, boolean isPurchased,
                        boolean autoAdded, String addedAt) {
        this.id = id;
        this.itemName = itemName;
        this.details = details;
        this.shelfId = shelfId;
        this.targetAmount = targetAmount;
        this.unit = unit;
        this.isPurchased = isPurchased;
        this.autoAdded = autoAdded;
        this.addedAt = addedAt;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public Integer getShelfId() { return shelfId; }
    public void setShelfId(Integer shelfId) { this.shelfId = shelfId; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public boolean isPurchased() { return isPurchased; }
    public void setPurchased(boolean purchased) { isPurchased = purchased; }

    public boolean isAutoAdded() { return autoAdded; }
    public void setAutoAdded(boolean autoAdded) { this.autoAdded = autoAdded; }

    public String getAddedAt() { return addedAt; }
    public void setAddedAt(String addedAt) { this.addedAt = addedAt; }
}