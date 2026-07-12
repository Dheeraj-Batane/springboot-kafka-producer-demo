package com.db.producer;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Data
public class Order {
    private String orderId;
    private String customerId;
    private String productId;
    private String status;
    private Integer quantity;
    private Double amount;
}
