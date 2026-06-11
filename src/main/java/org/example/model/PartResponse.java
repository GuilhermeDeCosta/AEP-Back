package org.example.model;

import java.util.List;
import java.util.Map;

public class PartResponse {
    private Map<String, Object> data;

    public PartResponse(List<Part> parts, int totalItems) {
        // Envelopa os dados exatamente no formato que o seu script.js lê (.data.parts)
        this.data = Map.of(
                "parts", parts,
                "pagination", Map.of("totalPages", 1, "totalItems", totalItems)
        );
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}