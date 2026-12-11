package cl.mellplay.model;

import java.time.LocalDate;

public class Computador extends Equipo {
    private TipoComputador tipo;
    private int gbRespaldar;
    public Computador(String codigoOrden, LocalDate fechaIngreso, String marca, String modelo,
            String descripcionFalla, double tarifaBase, Cliente cliente, TipoComputador tipo,
            int gbRespaldar) throws IllegalArgumentException {
        super(codigoOrden, fechaIngreso, marca, modelo, descripcionFalla, tarifaBase, cliente);
        setTipo(tipo);
        setGbRespaldar(gbRespaldar);
    }

    public TipoComputador getTipo() {
        return tipo;
    }

    public void setTipo(TipoComputador tipo) throws IllegalArgumentException {
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de computador.");
        }
        this.tipo = tipo;
    }

    public int getGbRespaldar() {
        return gbRespaldar;
    }

    public void setGbRespaldar(int gbRespaldar) throws IllegalArgumentException {
        if (gbRespaldar<0 || gbRespaldar> 2000) {
            throw new IllegalArgumentException("Los GB a respaldar deben estar entre 0 y 2.000.");
        }
        this.gbRespaldar = gbRespaldar;
    }

    private int obtenerRecargoTipo() {
        switch (tipo) {
            case NOTEBOOK : return 15000;
            case ESCRITORIO : return 10000;
            case ALL_IN_ONE : return 18000;
            default : return 0;
        }
    }

    @Override
    public double calcularTotalReparacion() {
        // Solo se cobran bloques completos de 100 GB.
        int recargoRespaldo = (gbRespaldar / 100)* 1000;
        return aplicarDescuento(getTarifaBase() + obtenerRecargoTipo() + recargoRespaldo);
    }

    @Override
    protected String obtenerDetalleRecargos() {
        int recargoRespaldo = (gbRespaldar / 100)* 1000;
        StringBuilder detalle = new StringBuilder();
        detalle.append("Tipo de computador: ").append(tipo).append("\n");
        detalle.append(String.format("Recargo por tipo: $%,.0f%n", (double) obtenerRecargoTipo()));
        detalle.append("GB a respaldar: ").append(gbRespaldar).append("\n");
        detalle.append(String.format("Recargo respaldo: $%,.0f%n", (double) recargoRespaldo));
        return detalle.toString();
    }

    @Override
    protected String obtenerDescripcionTipo() {
        return "Computador - " + tipo;
    }

    @Override
    public int getMesesGarantia() {
        return 6;
    }
}
