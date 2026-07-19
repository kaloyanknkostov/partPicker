package bg.kaloyan.pcpartpicker.web.api;

import bg.kaloyan.pcpartpicker.service.BuildService;
import bg.kaloyan.pcpartpicker.service.BuildSummary;
import bg.kaloyan.pcpartpicker.service.CompatibilityIssue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BuildApiController {

    private final BuildService buildService;

    public BuildApiController(BuildService buildService) {
        this.buildService = buildService;
    }

    @GetMapping("/api/builds/{publicId}")
    public BuildDto build(@PathVariable String publicId) {
        return BuildDto.from(buildService.summaryByPublicId(publicId));
    }

    public record BuildDto(String publicId, Long totalBgnMinor, List<BuildItemDto> items, List<CompatibilityIssue> issues) {
        static BuildDto from(BuildSummary summary) {
            return new BuildDto(
                    summary.build().getPublicId(),
                    summary.totalBgnMinor(),
                    summary.build().getItems().stream()
                            .map(item -> new BuildItemDto(
                                    item.getCategory().name(),
                                    item.getProduct().getName(),
                                    item.priceBgnMinor(),
                                    item.getPreferredOffer() == null ? null : item.getPreferredOffer().getMerchant().getName()
                            ))
                            .toList(),
                    summary.issues()
            );
        }
    }

    public record BuildItemDto(String category, String productName, Long priceBgnMinor, String merchant) {
    }
}
