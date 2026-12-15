package sk.tuke.iot.backend.models;

import java.util.List;

public class Shelf {
    private int id;
    private String name;
    private String weightSensor;
    private double targetWeight;
    private String unit;
    private List<String> Products;

    public Shelf(){}

    public Shelf(int id, String name, String weightSensor, double targetWeight, String unit, List<String> Products){
        this.id = id;
        this.name = name;
        this.weightSensor = weightSensor;
        this.targetWeight = targetWeight;
        this.unit = unit;
        this.Products = Products;
    }

    public int getId() {return id;}
    public void setId(int id) {this.id = id;}
    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public String getWeightSensor() {return weightSensor;}
    public void setWeightSensor(String weightSensor) {this.weightSensor = weightSensor;}
    public double getTargetWeight() {return targetWeight;}
    public void setTargetWeight(double targetWeight) {this.targetWeight = targetWeight;}
    public String getUnit() {return unit;}
    public void setUnit(String unit) {this.unit = unit;}
    public List<String> getSuggestedProducts() {return Products;}
    public void setProducts(List<String> products) {this.Products = products;}
}