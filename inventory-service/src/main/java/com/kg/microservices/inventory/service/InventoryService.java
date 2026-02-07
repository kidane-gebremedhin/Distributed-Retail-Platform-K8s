package com.kg.microservices.inventory.service;

import com.kg.microservices.inventory.dto.InventoryRequest;
import com.kg.microservices.inventory.dto.InventoryResponse;
import com.kg.microservices.inventory.model.Inventory;
import com.kg.microservices.inventory.repository.InventoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {
  private final InventoryRepository inventoryRepository;

  public InventoryResponse createInventory(InventoryRequest inventoryRequest) {
    Inventory inventory = new Inventory();
    inventory.setSkuCode(inventoryRequest.skuCode());
    inventory.setQuantity(inventoryRequest.quantity());

    inventoryRepository.save(inventory);
    return new InventoryResponse(inventory.getId(), inventory.getSkuCode(), inventory.getQuantity());
  }

  public List<InventoryResponse> getInventories(Pageable pageable) {
    return inventoryRepository.findAll(pageable).stream().map(inventory ->
        new InventoryResponse(inventory.getId(), inventory.getSkuCode(), inventory.getQuantity())
    ).toList();
  }

  public boolean isInStock(String skuCode, Integer quantity) {
    return inventoryRepository.existsBySkuCodeAndQuantityGreaterThanEqual(skuCode, quantity);
  }
}
