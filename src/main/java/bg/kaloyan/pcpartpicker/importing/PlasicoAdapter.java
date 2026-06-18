package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlasicoAdapter implements SourceAdapter {

    @Override
    public SourceType sourceType() {
        return SourceType.PLASICO;
    }

    @Override
    public List<ExternalProductCandidate> fetchProducts(PartCategory category, int limit) {
        return List.of();
    }
}
