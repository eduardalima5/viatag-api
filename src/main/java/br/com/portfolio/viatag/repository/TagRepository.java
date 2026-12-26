package br.com.portfolio.viatag.repository;
import br.com.portfolio.viatag.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface TagRepository extends JpaRepository<Tag, UUID> {
    boolean existsByVehicle_Id(UUID vehicleId);
}
