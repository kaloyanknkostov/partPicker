package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.PcBuild;
import bg.kaloyan.pcpartpicker.domain.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class CompatibilityService {

    @Autowired(required = false)
    private MessageSource messageSource;

    private String getMessage(String key, Object... args) {
        if (messageSource != null) {
            return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
        }
        try {
            java.util.ResourceBundle bundle = java.util.ResourceBundle.getBundle("messages", new java.util.Locale("bg"), new java.util.ResourceBundle.Control() {
                @Override
                public java.util.List<java.util.Locale> getCandidateLocales(String name, java.util.Locale locale) {
                    return java.util.Arrays.asList(locale, java.util.Locale.ROOT);
                }

                @Override
                public java.util.Locale getFallbackLocale(String name, java.util.Locale locale) {
                    return null;
                }
            });
            String pattern = bundle.getString(key);
            return java.text.MessageFormat.format(pattern, args);
        } catch (Exception e) {
            return key;
        }
    }

    // Form factor hierarchy: a case that supports a larger form factor also supports smaller ones.
    // Order: E-ATX > ATX > Micro-ATX > Mini-ITX
    private static final List<String> FORM_FACTOR_HIERARCHY = List.of(
            "mini-itx", "micro-atx", "matx", "atx", "e-atx", "eatx"
    );

    // Maps socket to its supported chipsets for validation context
    private static final Map<String, Set<String>> SOCKET_ALIASES = Map.of(
            "lga1700", Set.of("lga1700", "lga 1700"),
            "lga1851", Set.of("lga1851", "lga 1851"),
            "am4", Set.of("am4"),
            "am5", Set.of("am5")
    );

    // DDR generation names that should be treated as equivalent
    private static final Map<String, String> MEMORY_TYPE_ALIASES = Map.of(
            "ddr4", "ddr4",
            "ddr-4", "ddr4",
            "ddr 4", "ddr4",
            "ddr5", "ddr5",
            "ddr-5", "ddr5",
            "ddr 5", "ddr5"
    );

    public List<CompatibilityIssue> inspect(PcBuild build) {
        List<CompatibilityIssue> issues = new ArrayList<>();
        checkCpuMotherboard(build, issues);
        checkRamMotherboard(build, issues);
        checkRamCpu(build, issues);
        checkRamSpeed(build, issues);
        checkRamCapacity(build, issues);
        checkCaseMotherboard(build, issues);
        checkCoolerCpu(build, issues);
        checkPsuEstimate(build, issues);
        checkStorageInterface(build, issues);
        checkGpuPsuConnector(build, issues);
        if (issues.isEmpty() && !build.getItems().isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.OK, getMessage("compatibility.no_issues")));
        }
        return issues;
    }

    // ══════════════════════════════════════════════════════════════════
    // Power estimate calculator
    // ══════════════════════════════════════════════════════════════════

    public PowerEstimate estimatePower(PcBuild build) {
        int cpuPower = build.productFor(PartCategory.CPU)
                .flatMap(p -> p.specValue("tdp_watts"))
                .flatMap(this::parseInteger)
                .orElse(0);

        int gpuPower = build.productFor(PartCategory.GPU)
                .flatMap(p -> p.specValue("tdp_watts"))
                .flatMap(this::parseInteger)
                .orElse(0);

        // RAM typically draws 3-5W per module; estimate 5W per stick
        int ramPower = build.productFor(PartCategory.RAM).isPresent() ? 10 : 0;

        // SSD draws ~5-7W, HDD ~8-10W
        int storagePower = build.productFor(PartCategory.STORAGE).isPresent() ? 8 : 0;

        // Base: motherboard (~50W), fans (~10W), peripherals (~15W)
        int basePower = build.getItems().isEmpty() ? 0 : 75;

        int totalEstimate = basePower + cpuPower + gpuPower + ramPower + storagePower;

        int gpuRecommended = build.productFor(PartCategory.GPU)
                .flatMap(p -> p.specValue("recommended_psu_watts"))
                .flatMap(this::parseInteger)
                .orElse(0);

        int recommended = Math.max(totalEstimate, gpuRecommended);
        int withHeadroom = recommended > 0 ? (int) Math.ceil(recommended * 1.2) : 0;

        Integer psuWattage = build.productFor(PartCategory.PSU)
                .flatMap(p -> p.specValue("wattage"))
                .flatMap(this::parseInteger)
                .orElse(null);

        String psuStatus;
        if (psuWattage == null) {
            psuStatus = "none";
        } else if (recommended > 0 && psuWattage < recommended) {
            psuStatus = "insufficient";
        } else if (recommended > 0 && psuWattage < withHeadroom) {
            psuStatus = "tight";
        } else if (recommended > 0) {
            psuStatus = "good";
        } else {
            psuStatus = "no_data";
        }

        return new PowerEstimate(
                basePower, cpuPower, gpuPower, ramPower, storagePower,
                totalEstimate, gpuRecommended, recommended, withHeadroom,
                psuWattage, psuStatus
        );
    }

    // ── CPU ↔ Motherboard: socket must match exactly ──────────────────
    private void checkCpuMotherboard(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> cpu = build.productFor(PartCategory.CPU);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (cpu.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<String> cpuSocket = cpu.get().specValue("socket");
        Optional<String> mbSocket = motherboard.get().specValue("socket");
        if (cpuSocket.isEmpty() || mbSocket.isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.cpu_mb_socket_missing")));
            return;
        }
        if (!socketsMatch(cpuSocket.get(), mbSocket.get())) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.cpu_mb_socket_mismatch", cpuSocket.get(), mbSocket.get())));
        }
    }

    // ── RAM ↔ Motherboard: DDR generation must match ──────────────────
    private void checkRamMotherboard(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> ram = build.productFor(PartCategory.RAM);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (ram.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<String> ramType = ram.get().specValue("memory_type");
        Optional<String> mbType = motherboard.get().specValue("memory_type");
        if (ramType.isEmpty() || mbType.isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.ram_mb_type_missing")));
            return;
        }
        if (!memoryTypesMatch(ramType.get(), mbType.get())) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.ram_mb_type_mismatch", ramType.get(), mbType.get())));
        }
    }

    // ── RAM ↔ CPU: some CPUs only support DDR4 or DDR5 ────────────────
    private void checkRamCpu(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> ram = build.productFor(PartCategory.RAM);
        Optional<Product> cpu = build.productFor(PartCategory.CPU);
        if (ram.isEmpty() || cpu.isEmpty()) {
            return;
        }
        Optional<String> cpuMemType = cpu.get().specValue("memory_type");
        Optional<String> ramType = ram.get().specValue("memory_type");
        if (cpuMemType.isEmpty() || ramType.isEmpty()) {
            return;
        }
        if (!memoryTypesMatch(ramType.get(), cpuMemType.get())) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.ram_cpu_mismatch", cpuMemType.get(), ramType.get())));
        }
    }

    // ── RAM speed ↔ Motherboard max speed ─────────────────────────────
    private void checkRamSpeed(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> ram = build.productFor(PartCategory.RAM);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (ram.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<Integer> ramSpeed = ram.get().specValue("speed_mhz").flatMap(this::parseInteger);
        Optional<Integer> mbMaxSpeed = motherboard.get().specValue("max_memory_speed_mhz").flatMap(this::parseInteger);
        if (ramSpeed.isEmpty() || mbMaxSpeed.isEmpty()) {
            return;  // No data = no warning
        }
        if (ramSpeed.get() > mbMaxSpeed.get()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.ram_mb_speed_warning", ramSpeed.get(), mbMaxSpeed.get())));
        }
    }

    // ── RAM capacity ↔ Motherboard max capacity ───────────────────────
    private void checkRamCapacity(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> ram = build.productFor(PartCategory.RAM);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (ram.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<Integer> ramCapacity = ram.get().specValue("capacity")
                .flatMap(this::parseCapacityGb);
        Optional<Integer> mbMaxCapacity = motherboard.get().specValue("max_memory_gb")
                .flatMap(this::parseInteger);
        if (ramCapacity.isEmpty() || mbMaxCapacity.isEmpty()) {
            return;
        }
        if (ramCapacity.get() > mbMaxCapacity.get()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.ram_mb_capacity_warning", ramCapacity.get(), mbMaxCapacity.get())));
        }
    }

    // ── Case ↔ Motherboard: form factor compatibility ─────────────────
    private void checkCaseMotherboard(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> pcCase = build.productFor(PartCategory.CASE);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (pcCase.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<String> formFactor = motherboard.get().specValue("form_factor");
        Optional<String> supported = pcCase.get().specValue("motherboard_support");
        if (formFactor.isEmpty() || supported.isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.case_mb_form_factor_missing")));
            return;
        }
        if (!formFactorSupported(supported.get(), formFactor.get())) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.case_mb_form_factor_mismatch", formFactor.get(), supported.get())));
        }
    }

    // ── Cooler ↔ CPU: cooler must support CPU socket ──────────────────
    private void checkCoolerCpu(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> cooler = build.productFor(PartCategory.COOLER);
        Optional<Product> cpu = build.productFor(PartCategory.CPU);
        if (cooler.isEmpty() || cpu.isEmpty()) {
            return;
        }
        Optional<String> cpuSocket = cpu.get().specValue("socket");
        Optional<String> supportedSockets = cooler.get().specValue("supported_sockets");
        if (cpuSocket.isEmpty() || supportedSockets.isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.cooler_cpu_socket_missing")));
            return;
        }
        if (!socketInList(supportedSockets.get(), cpuSocket.get())) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.cooler_cpu_socket_mismatch", cpuSocket.get(), supportedSockets.get())));
        }
    }

    // ── PSU wattage estimate ──────────────────────────────────────────
    private void checkPsuEstimate(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> psu = build.productFor(PartCategory.PSU);
        if (psu.isEmpty()) {
            return;
        }
        Optional<Integer> watts = psu.get().specValue("wattage").flatMap(this::parseInteger);
        if (watts.isEmpty()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN, getMessage("compatibility.psu_wattage_missing")));
            return;
        }

        PowerEstimate estimate = estimatePower(build);

        if (estimate.recommended() > 0 && watts.get() < estimate.recommended()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.psu_wattage_insufficient", watts.get(), estimate.recommended(), estimate.withHeadroom())));
        } else if (estimate.recommended() > 0 && watts.get() < estimate.withHeadroom()) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.UNKNOWN,
                    getMessage("compatibility.psu_wattage_tight", watts.get(), estimate.recommended(), estimate.withHeadroom())));
        }
    }

    // ── Storage ↔ Motherboard: NVMe vs SATA compatibility hint ────────
    private void checkStorageInterface(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> storage = build.productFor(PartCategory.STORAGE);
        Optional<Product> motherboard = build.productFor(PartCategory.MOTHERBOARD);
        if (storage.isEmpty() || motherboard.isEmpty()) {
            return;
        }
        Optional<String> storageInterface = storage.get().specValue("interface");
        if (storageInterface.isEmpty()) {
            return;
        }
        Optional<String> m2Slots = motherboard.get().specValue("m2_slots");
        String iface = storageInterface.get().toLowerCase(Locale.ROOT);
        if (iface.contains("nvme") || iface.contains("m.2")) {
            if (m2Slots.isPresent()) {
                Optional<Integer> slotCount = parseInteger(m2Slots.get());
                if (slotCount.isPresent() && slotCount.get() <= 0) {
                    issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                            getMessage("compatibility.storage_m2_slots_missing", storageInterface.get())));
                }
            }
        }
    }

    // ── GPU ↔ PSU: high-end GPU power connector check ─────────────────
    private void checkGpuPsuConnector(PcBuild build, List<CompatibilityIssue> issues) {
        Optional<Product> gpu = build.productFor(PartCategory.GPU);
        Optional<Product> psu = build.productFor(PartCategory.PSU);
        if (gpu.isEmpty() || psu.isEmpty()) {
            return;
        }
        Optional<String> gpuPowerConnector = gpu.get().specValue("power_connector");
        Optional<String> psuConnectors = psu.get().specValue("connectors");
        if (gpuPowerConnector.isEmpty() || psuConnectors.isEmpty()) {
            return;
        }
        String gpuConn = gpuPowerConnector.get().toLowerCase(Locale.ROOT);
        String psuConn = psuConnectors.get().toLowerCase(Locale.ROOT);
        if (gpuConn.contains("12vhpwr") && !psuConn.contains("12vhpwr") && !psuConn.contains("12v-2x6")) {
            issues.add(new CompatibilityIssue(CompatibilitySeverity.WARNING,
                    getMessage("compatibility.gpu_psu_12vhpwr_warning")));
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // Helper methods
    // ══════════════════════════════════════════════════════════════════

    private boolean socketsMatch(String socket1, String socket2) {
        return normalizeSocket(socket1).equals(normalizeSocket(socket2));
    }

    private String normalizeSocket(String socket) {
        String lower = socket.toLowerCase(Locale.ROOT).trim();
        return lower.replaceAll("[\\s\\-_]+", "");
    }

    private boolean memoryTypesMatch(String type1, String type2) {
        return normalizeMemoryType(type1).equals(normalizeMemoryType(type2));
    }

    private String normalizeMemoryType(String type) {
        String lower = type.toLowerCase(Locale.ROOT).trim();
        return MEMORY_TYPE_ALIASES.getOrDefault(lower, lower.replaceAll("[\\s\\-_]+", ""));
    }

    private boolean formFactorSupported(String supportedList, String formFactor) {
        String normalizedTarget = normalizeFormFactor(formFactor);
        for (String supported : supportedList.split("[,;/]+")) {
            if (normalizeFormFactor(supported.trim()).equals(normalizedTarget)) {
                return true;
            }
        }
        return false;
    }

    private String normalizeFormFactor(String ff) {
        String lower = ff.toLowerCase(Locale.ROOT).trim();
        return switch (lower) {
            case "matx", "m-atx", "m atx", "microatx", "micro atx" -> "micro-atx";
            case "mitx", "m-itx", "m itx", "miniitx", "mini itx" -> "mini-itx";
            case "eatx", "e atx", "extended atx", "extended-atx" -> "e-atx";
            default -> lower;
        };
    }

    private boolean socketInList(String supportedList, String socket) {
        String normalizedTarget = normalizeSocket(socket);
        for (String supported : supportedList.split("[,;/]+")) {
            if (normalizeSocket(supported.trim()).equals(normalizedTarget)) {
                return true;
            }
        }
        return false;
    }

    private Optional<Integer> parseInteger(String value) {
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(digits));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** Parse capacity strings like "16GB", "32 GB", "2TB" into GB */
    private Optional<Integer> parseCapacityGb(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String upper = value.toUpperCase(Locale.ROOT).trim();
        String digits = upper.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return Optional.empty();
        }
        int amount = Integer.parseInt(digits);
        if (upper.contains("TB")) {
            return Optional.of(amount * 1024);
        }
        return Optional.of(amount);
    }
}
