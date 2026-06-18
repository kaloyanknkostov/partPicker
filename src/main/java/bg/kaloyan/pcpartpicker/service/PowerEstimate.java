package bg.kaloyan.pcpartpicker.service;

/**
 * Breakdown of estimated power consumption for a PC build.
 * All values are in watts. A value of 0 means no part selected for that category.
 */
public record PowerEstimate(
        int basePower,
        int cpuPower,
        int gpuPower,
        int ramPower,
        int storagePower,
        int totalEstimate,
        int gpuRecommended,
        int recommended,
        int withHeadroom,
        Integer psuWattage,
        String psuStatus
) {
    /** Percentage of PSU capacity used (0-100+). Returns 0 if no PSU selected. */
    public int usagePercent() {
        if (psuWattage == null || psuWattage <= 0) {
            return 0;
        }
        return Math.min((int) Math.round((double) recommended * 100 / psuWattage), 150);
    }

    /** CSS color class for the progress bar */
    public String barColor() {
        if (psuWattage == null || psuWattage <= 0) {
            return "bg-slate-300";
        }
        int pct = usagePercent();
        if (pct > 100) return "bg-red-500";
        if (pct > 85) return "bg-amber-500";
        return "bg-teal-500";
    }

    public boolean hasPsu() {
        return psuWattage != null && psuWattage > 0;
    }

    public boolean hasAnyComponent() {
        return cpuPower > 0 || gpuPower > 0;
    }
}
