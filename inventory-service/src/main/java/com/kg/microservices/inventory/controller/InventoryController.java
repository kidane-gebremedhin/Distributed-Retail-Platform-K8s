package com.kg.microservices.inventory.controller;

import com.kg.microservices.inventory.dto.InventoryRequest;
import com.kg.microservices.inventory.dto.InventoryResponse;
import com.kg.microservices.inventory.service.InventoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory")
public class InventoryController {
  private final InventoryService inventoryService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public InventoryResponse createInventory(@RequestBody InventoryRequest inventoryRequest) {
    return inventoryService.createInventory(inventoryRequest);
  }

  @GetMapping
  @ResponseStatus(HttpStatus.OK)
  public List<InventoryResponse> getInventories(Pageable pageable) {
    return inventoryService.getInventories(pageable);
  }

  @GetMapping("/is-in-stock/{skuCode}/{quantity}")
  @ResponseStatus(HttpStatus.OK)
  public boolean isInStock(@PathVariable String skuCode, @PathVariable Integer quantity) {
    return inventoryService.isInStock(skuCode, quantity);
  }
}
