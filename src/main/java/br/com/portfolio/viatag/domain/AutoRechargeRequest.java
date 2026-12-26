
package br.com.portfolio.viatag.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auto_recharge_requests")
public class AutoRechargeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trigger_movement_id", nullable = false, unique = true)
    private WalletMovement triggerMovement;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AutoRechargeStatus status = AutoRechargeStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected AutoRechargeRequest() {
    }

    public AutoRechargeRequest(
            Tag tag,
            WalletMovement triggerMovement,
            BigDecimal amount) {
        this.tag = tag;
        this.triggerMovement = triggerMovement;
        this.amount = amount;
    }

    public UUID getId() {
        return id;
    }

    public Tag getTag() {
        return tag;
    }

    public WalletMovement getTriggerMovement() {
        return triggerMovement;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public AutoRechargeStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void markCompleted() {
        if (this.status != AutoRechargeStatus.PENDING) {
            throw new IllegalStateException(
                    "A solicitacao nao esta pendente");
        }

        this.status = AutoRechargeStatus.COMPLETED;
    }

}
