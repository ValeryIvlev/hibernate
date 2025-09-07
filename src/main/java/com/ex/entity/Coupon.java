package com.ex.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "coupon")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private Integer discount;

    @ManyToMany(mappedBy = "coupons")
    private List<Client> clients = new ArrayList<>();

    public Coupon(String code, Integer discount) {
        this.code = code;
        this.discount = discount;
    }
}
