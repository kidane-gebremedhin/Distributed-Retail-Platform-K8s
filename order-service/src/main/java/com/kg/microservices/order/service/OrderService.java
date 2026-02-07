package com.kg.microservices.order.service;

import com.kg.microservices.order.client.InventoryClient;
import com.kg.microservices.order.dto.OrderRequest;
import com.kg.microservices.order.dto.OrderResponse;
import com.kg.microservices.order.event.OrderPlacedEvent;
import com.kg.microservices.order.model.Order;
import com.kg.microservices.order.repository.OrderRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
  private final OrderRepository orderRepository;
  private final InventoryClient inventoryClient;

  private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

  public OrderResponse placeOrder(OrderRequest orderRequest) {
    if (!inventoryClient.isInStock(orderRequest.skuCode(), orderRequest.quantity())) {
      throw new RuntimeException(String.format("Product with skuCode %s is out of stock", orderRequest.skuCode()));
    }

    Order order = new Order();
    order.setOrderNumber(orderRequest.orderNumber());
    order.setSkuCode(orderRequest.skuCode());
    order.setPrice(orderRequest.price());
    order.setQuantity(orderRequest.quantity());

    orderRepository.save(order);

    // Send message to Kafka topic
    var orderPlacedEvent = new OrderPlacedEvent(
        order.getOrderNumber(),
        orderRequest.userDetails().email(),
        Objects.requireNonNullElse(orderRequest.userDetails().firstName(), "NA"),
        Objects.requireNonNullElse(orderRequest.userDetails().lastName(), "NA"));
    log.info("Start - Sending OrderPlacedEvent {} to kafka topic order-placed", orderPlacedEvent);
    kafkaTemplate.send("order-placed", orderPlacedEvent);
    log.info("End - Sending OrderPlacedEvent {} to kafka topic order-placed", orderPlacedEvent);
    return new OrderResponse(order.getId(), order.getOrderNumber(), order.getSkuCode(), order.getPrice(), order.getQuantity());
  }

  public List<OrderResponse> getOrders() {
    return orderRepository.findAll()
        .stream()
        .map(order -> new OrderResponse(order.getId(), order.getOrderNumber(), order.getSkuCode(), order.getPrice(), order.getQuantity()))
        .toList();
  }
}
