package cl.duoc.youride.model;

public enum EstadoEntrega {
    RESERVADA("Reservada"),
    PAGADA("Pagada"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoEntrega(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoEntrega desdeTexto(String texto) {
        for (EstadoEntrega estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto) || estado.name().equalsIgnoreCase(texto)) {
                return estado;
            }
        }
        return RESERVADA;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
