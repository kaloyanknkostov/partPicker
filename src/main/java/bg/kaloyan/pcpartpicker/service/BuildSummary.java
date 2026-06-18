package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.PcBuild;

import java.util.List;

public record BuildSummary(
        PcBuild build,
        Long totalBgnMinor,
        Long totalEurMinor,
        List<CompatibilityIssue> issues,
        PowerEstimate powerEstimate
) {
}
