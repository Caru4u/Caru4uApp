package Caru4u.Order_Servivce.controller;


import Caru4u.Order_Servivce.entity.Order;
import Caru4u.Order_Servivce.services.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/booking/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomerId(
            @PathVariable("customerId") Long customerId) {

        return ResponseEntity.ok(
                orderService.getOrdersByCustomerId(customerId)
        );
    }
}