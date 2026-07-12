package com.db.producer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.servlet.filter.OrderedRequestContextFilter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    IOrderProducerService orderProducerService;

    @PostMapping("/with-key")
    public ResponseEntity<String> sendWithKey(@RequestBody Order order){
            orderProducerService.sendWithKey(order);
            return ResponseEntity.accepted().body("Order created and event published");
    }
    @PostMapping("/without-key")
    public ResponseEntity<String> sendWithoutKey(@RequestBody Order order){
            orderProducerService.sendWithoutKey(order);
            return ResponseEntity.accepted().body("Order created and event published");
    }

}
