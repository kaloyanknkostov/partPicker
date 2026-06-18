package bg.kaloyan.pcpartpicker.repository;

import bg.kaloyan.pcpartpicker.domain.PriceSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceSnapshotRepository extends JpaRepository<PriceSnapshot, Long> {
}
