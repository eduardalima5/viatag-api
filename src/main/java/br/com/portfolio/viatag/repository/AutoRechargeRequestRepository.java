package br.com.portfolio.viatag.repository;

import br.com.portfolio.viatag.domain.AutoRechargeRequest;
import br.com.portfolio.viatag.domain.AutoRechargeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;
import java.util.UUID;

public interface AutoRechargeRequestRepository
        extends JpaRepository<AutoRechargeRequest, UUID> {

    boolean existsByTag_IdAndStatus(
            UUID tagId,
            AutoRechargeStatus status);

    List<AutoRechargeRequest> findByTag_IdOrderByCreatedAtDesc(UUID tagId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM AutoRechargeRequest r
            WHERE r.id = :id
            """)
    Optional<AutoRechargeRequest> findByIdForUpdate(
            @Param("id") UUID id);

}
