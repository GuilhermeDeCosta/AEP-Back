package org.example.controller;

import org.example.model.Brand;
import org.example.model.Part;
import org.example.model.PartResponse;
import org.example.model.Vehicle;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*", allowedHeaders = "*") // 🚀 CORS liberado para Localhost e Expo Snack
public class BuscaPecasController {

    private final List<Brand> brands = List.of(
            new Brand("m1", "Toyota"),
            new Brand("m2", "Honda"),
            new Brand("m3", "Volkswagen"),
            new Brand("m4", "Fiat")
    );

    private final List<Vehicle> vehicles = List.of(
            new Vehicle("v1", "Corolla", 2022, brands.get(0)),
            new Vehicle("v2", "Civic", 2021, brands.get(1)),
            new Vehicle("v3", "Gol", 2020, brands.get(2))
    );

    private final List<Part> partsDatabase = new ArrayList<>();

    // Rota 1: Status da API (Bolinha verde no HTML)
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    // Rota 2: Listar Marcas no Dropdown/Filtros
    @GetMapping("/brands")
    public ResponseEntity<List<Brand>> getBrands() {
        return ResponseEntity.ok(brands);
    }

    // Rota 3: Listar Veículos no Select Múltiplo
    @GetMapping("/vehicles")
    public ResponseEntity<List<Vehicle>> getVehicles() {
        return ResponseEntity.ok(vehicles);
    }

    // Rota 4: Buscar Peças (Preenche a Grid do HTML usando a tipagem PartResponse)
    @GetMapping("/parts/search")
    public ResponseEntity<PartResponse> searchParts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String brandId) {

        List<Part> filteredParts = partsDatabase;

        // Filtro por marca (clique nos botões de marcas do HTML)
        if (brandId != null && !brandId.isBlank()) {
            filteredParts = filteredParts.stream()
                    .filter(p -> brandId.equals(p.brandId))
                    .collect(Collectors.toList());
        }

        // Filtro de pesquisa digitada (input de busca do HTML)
        if (search != null && !search.isBlank()) {
            String term = search.toLowerCase();
            filteredParts = filteredParts.stream()
                    .filter(p -> (p.name != null && p.name.toLowerCase().contains(term)) ||
                            (p.code != null && p.code.toLowerCase().contains(term)))
                    .collect(Collectors.toList());
        }

        // Envelopa o resultado no padrão .data.parts exigido pelo seu script.js
        PartResponse response = new PartResponse(filteredParts, filteredParts.size());
        return ResponseEntity.ok(response);
    }

    // Rota 5: Cadastrar Nova Peça via Modal
    @PostMapping("/parts")
    public ResponseEntity<Map<String, String>> createPart(@RequestBody Part novaPeca) {
        // 1. Gera um novo ID caso o objeto recebido esteja vindo sem um (essencial para não sobrescrever)
        if (novaPeca.id == null || novaPeca.id.isBlank()) {
            novaPeca.id = java.util.UUID.randomUUID().toString();
        }

        // 2. Vincula a marca
        novaPeca.brand = brands.stream()
                .filter(b -> b.id().equals(novaPeca.brandId))
                .findFirst()
                .orElse(new Brand("0", "Sem Marca"));

        // 3. Adiciona na lista (o "0" garante que ela sempre apareça primeiro)
        partsDatabase.add(0, novaPeca);

        return ResponseEntity.ok(Map.of("message", "Peça salva com sucesso!"));
    }

    // Rota 6: Deletar Peça
    @DeleteMapping("/parts/{id}")
    public ResponseEntity<Map<String, String>> deletePart(@PathVariable String id) {
        // Remove da lista a peça que tiver o ID correspondente
        boolean removed = partsDatabase.removeIf(p -> p.id.equals(id));

        if (removed) {
            return ResponseEntity.ok(Map.of("message", "Peça excluída com sucesso!"));
        }
        return ResponseEntity.notFound().build();
    }

    // Rota 7: Editar Peça
    @PutMapping("/parts/{id}")
    public ResponseEntity<Map<String, String>> updatePart(@PathVariable String id, @RequestBody Part partAtualizada) {
        for (int i = 0; i < partsDatabase.size(); i++) {
            if (partsDatabase.get(i).id.equals(id)) {
                // Atualiza a marca corretamente
                partAtualizada.brand = brands.stream()
                        .filter(b -> b.id().equals(partAtualizada.brandId))
                        .findFirst()
                        .orElse(new Brand("0", "Sem Marca"));

                // Mantém o ID original da peça que está sendo editada
                partAtualizada.id = id;

                // Substitui a peça antiga pela nova na lista
                partsDatabase.set(i, partAtualizada);
                return ResponseEntity.ok(Map.of("message", "Peça atualizada com sucesso!"));
            }
        }
        return ResponseEntity.notFound().build();
    }
}