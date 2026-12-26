package br.com.portfolio.viatag.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallet_movements", uniqueConstraints = @UniqueConstraint(columnNames = "external_reference"))
public class WalletMovement {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovementType type;
    @Column(name = "external_reference", nullable = false, unique = true, length = 120)
    private String externalReference;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;
    @Column(length = 120)
    private String location;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected WalletMovement() { }
    public WalletMovement(Wallet wallet, MovementType type, String externalReference,
                          BigDecimal amount, BigDecimal balanceAfter, String location) {
        this.wallet = wallet;
        this.type = type;
        this.externalReference = externalReference;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.location = location;
    }
    public UUID getId() { return id; }
    public Wallet getWallet() { return wallet; }
    public MovementType getType() { return type; }
    public String getExternalReference() { return externalReference; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getLocation() { return location; }
    public Instant getCreatedAt() { return createdAt; }
}
