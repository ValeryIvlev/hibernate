package com.ex.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_date")
    private LocalDateTime orderDate;
    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    private String phone;
    private String status;
    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    public Order(LocalDateTime orderDate, BigDecimal totalAmount, String status, Client client) {
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.client = client;
    }

    public Order(BigDecimal totalAmount, String status, Client client) {
        this.orderDate = LocalDateTime.now();
        this.totalAmount = totalAmount;
        this.status = status;
        this.client = client;
    }

}
