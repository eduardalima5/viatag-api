package br.com.portfolio.viatag.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tags", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class Tag {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true, length = 30)
    private String code;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false, unique = true)
    private Vehicle vehicle;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TagStatus status = TagStatus.INACTIVE;

    protected Tag() { }
    public Tag(String code, Vehicle vehicle) {
        this.code = code;
        this.vehicle = vehicle;
    }
    public void activate() { this.status = TagStatus.ACTIVE; }
    public UUID getId() { return id; }
    public String getCode() { return code; }
    public Vehicle getVehicle() { return vehicle; }
    public TagStatus getStatus() { return status; }
}
