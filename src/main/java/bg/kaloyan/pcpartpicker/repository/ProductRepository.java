package bg.kaloyan.pcpartpicker.repository;

import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySourceAndSourceProductId(SourceType source, String sourceProductId);
}
