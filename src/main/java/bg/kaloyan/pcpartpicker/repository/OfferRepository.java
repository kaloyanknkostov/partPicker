package bg.kaloyan.pcpartpicker.repository;

import bg.kaloyan.pcpartpicker.domain.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<Offer, Long> {
}
