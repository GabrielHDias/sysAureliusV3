package fechamento.model;

public enum Turno {
    DIA("Dia"),
    NOITE("Noite");

    private final String label;

    Turno(String label) { this.label = label; }

    public String getLabel() { return label; }

    public static Turno fromLabel(String s) {
        for (Turno t : values()) {
            if (t.label.equalsIgnoreCase(s.trim())) return t;
        }
        throw new IllegalArgumentException("Turno invalido: " + s);
    }
}
