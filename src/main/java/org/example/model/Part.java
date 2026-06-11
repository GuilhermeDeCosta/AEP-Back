package org.example.model;
import java.util.List;
import java.util.UUID;

public class Part {
    // 🚀 Garante que toda peça tenha um ID, mesmo que o JSON não envie um
    public String id = java.util.UUID.randomUUID().toString();

    public String name;
    public String code;
    public String brandId;
    public String description;
    public int stock;
    public double price;
    public List<String> vehicleIds;
    public Brand brand;
}