package bg.kaloyan.pcpartpicker.importing;

public record ImportResult(
        int processed,
        int created,
        int updated,
        int failed
) {
}
