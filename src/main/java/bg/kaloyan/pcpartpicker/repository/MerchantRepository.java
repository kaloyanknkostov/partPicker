package bg.kaloyan.pcpartpicker.repository;

import bg.kaloyan.pcpartpicker.domain.Merchant;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    Optional<Merchant> findBySourceAndName(SourceType source, String name);
}
