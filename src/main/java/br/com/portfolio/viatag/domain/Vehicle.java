package br.com.portfolio.viatag.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "vehicles", uniqueConstraints = @UniqueConstraint(columnNames = "plate"))
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 7)
    private String plate;
    @Column(nullable = false, length = 60)
    private String brand;
    @Column(nullable = false, length = 60)
    private String model;

    protected Vehicle() { }
    public Vehicle(String plate, String brand, String model) {
        this.plate = plate;
        this.brand = brand;
        this.model = model;
    }
    public UUID getId() { return id; }
    public String getPlate() { return plate; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
}
