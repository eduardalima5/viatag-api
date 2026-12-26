
package br.com.portfolio.viatag.repository;

import br.com.portfolio.viatag.domain.AutoRechargeSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AutoRechargeSettingsRepository
        extends JpaRepository<AutoRechargeSettings, UUID> {

    Optional<AutoRechargeSettings> findByTag_Id(UUID tagId);
}
