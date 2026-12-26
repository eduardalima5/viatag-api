
package br.com.portfolio.viatag.domain;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "auto_recharge_settings")
public class AutoRechargeSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id", nullable = false, unique = true)
    private Tag tag;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal threshold;

    @Column(
        name = "recharge_amount",
        nullable = false,
        precision = 19,
        scale = 2
    )
    private BigDecimal rechargeAmount;

    protected AutoRechargeSettings() {
    }

    public AutoRechargeSettings(
        Tag tag,
        boolean enabled,
        BigDecimal threshold,
        BigDecimal rechargeAmount
    ) {
        this.tag = tag;
        update(enabled, threshold, rechargeAmount);
    }

    public void update(
        boolean enabled,
        BigDecimal threshold,
        BigDecimal rechargeAmount
    ) {
        this.enabled = enabled;
        this.threshold = threshold;
        this.rechargeAmount = rechargeAmount;
    }

    public UUID getId() {
        return id;
    }

    public Tag getTag() {
        return tag;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public BigDecimal getRechargeAmount() {
        return rechargeAmount;
    }
}
