package br.com.portfolio.viatag.repository;
import br.com.portfolio.viatag.domain.WalletMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletMovementRepository extends JpaRepository<WalletMovement, UUID> {
    Optional<WalletMovement> findByExternalReference(String externalReference);
    List<WalletMovement> findByWallet_Tag_IdOrderByCreatedAtDesc(UUID tagId);
}
