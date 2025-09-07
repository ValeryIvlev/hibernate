package com.ex.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String address;

    private String phone;

    @OneToOne
    @JoinColumn(name = "client_id",referencedColumnName = "id", unique = true)
    private Client client;

    public Profile(String address, String phone, Client client) {
        this.address = address;
        this.phone = phone;
        this.client = client;
    }
}
