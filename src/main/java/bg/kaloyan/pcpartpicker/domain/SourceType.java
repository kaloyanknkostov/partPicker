package bg.kaloyan.pcpartpicker.domain;

public enum SourceType {
    PAZARUVAJ("Pazaruvaj"),
    PLASICO("Plasico"),
    JAR_COMPUTERS("JAR Computers"),
    SEED("Seed catalog");

    private final String label;

    SourceType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
