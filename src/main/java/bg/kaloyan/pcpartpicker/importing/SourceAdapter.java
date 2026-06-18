package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.SourceType;

import java.io.IOException;
import java.util.List;

public interface SourceAdapter {

    SourceType sourceType();

    List<ExternalProductCandidate> fetchProducts(PartCategory category, int limit) throws IOException, InterruptedException;
}
