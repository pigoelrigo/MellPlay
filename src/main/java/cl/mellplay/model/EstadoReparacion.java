package cl.mellplay.model;

public enum EstadoReparacion {
    INGRESADO("Ingresado"), EN_DIAGNOSTICO("En diagnóstico"), EN_REPARACION("En reparación"),
            LISTO_PARA_RETIRO("Listo para retiro"), ENTREGADO("Entregado");
    private final String descripcion;
    EstadoReparacion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
