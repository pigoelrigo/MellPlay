package cl.mellplay.model;

import java.time.LocalDate;

public class ConsolaVideojuegos extends Equipo {
    private Plataforma plataforma;
    private int cantidadControles;
    public ConsolaVideojuegos(String codigoOrden, LocalDate fechaIngreso, String marca, String modelo,
            String descripcionFalla, double tarifaBase, Cliente cliente, Plataforma plataforma,
            int cantidadControles) throws IllegalArgumentException {
        super(codigoOrden, fechaIngreso, marca, modelo, descripcionFalla, tarifaBase, cliente);
        setPlataforma(plataforma);
        setCantidadControles(cantidadControles);
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(Plataforma plataforma) throws IllegalArgumentException {
        if (plataforma == null) {
            throw new IllegalArgumentException("Debe seleccionar una plataforma.");
        }
        this.plataforma = plataforma;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) throws IllegalArgumentException {
        if (cantidadControles<0 || cantidadControles> 4) {
            throw new IllegalArgumentException("La cantidad de controles debe estar entre 0 y 4.");
        }
        this.cantidadControles = cantidadControles;
    }

    private int obtenerRecargoPlataforma() {
        switch (plataforma) {
            case PLAYSTATION : case XBOX : return 12000;
            case NINTENDO : return 8000;
            case RETRO : return 5000;
            default : return 0;
        }
    }

    @Override
    public double calcularTotalReparacion() {
        return aplicarDescuento(getTarifaBase() + obtenerRecargoPlataforma() + (2500* cantidadControles));
    }

    @Override
    protected String obtenerDetalleRecargos() {
        StringBuilder detalle = new StringBuilder();
        detalle.append("Plataforma: ").append(plataforma).append("\n");
        detalle.append(String.format("Recargo plataforma: $%,.0f%n", (double) obtenerRecargoPlataforma()));
        detalle.append("Cantidad de controles: ").append(cantidadControles).append("\n");
        detalle.append(String.format("Recargo controles: $%,.0f%n", (double)(cantidadControles* 2500)));
        return detalle.toString();
    }

    @Override
    protected String obtenerDescripcionTipo() {
        return "Consola de videojuegos - " + plataforma;
    }

    @Override
    public int getMesesGarantia() {
        return 3;
    }
}
