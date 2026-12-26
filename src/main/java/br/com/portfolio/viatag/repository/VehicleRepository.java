package br.com.portfolio.viatag.repository;
import br.com.portfolio.viatag.domain.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    boolean existsByPlate(String plate);
}
