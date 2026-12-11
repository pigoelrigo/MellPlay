package cl.mellplay.model;

import java.time.LocalDate;

/** Clase base de las órdenes de reparación. */
public abstract class Equipo implements Garantizable {
    private final String codigoOrden;
    private LocalDate fechaIngreso;
    private String marca;
    private String modelo;
    private String descripcionFalla;
    private double tarifaBase;
    private EstadoReparacion estado;
    private Cliente cliente;
    public Equipo(String codigoOrden, LocalDate fechaIngreso, String marca, String modelo, String descripcionFalla,
            double tarifaBase, Cliente cliente) throws IllegalArgumentException {
        if (codigoOrden == null || !codigoOrden.matches("^OT-\\d{5}$")) {
            throw new IllegalArgumentException("El código debe tener el formato OT-12345 (cinco dígitos).");
        }
        this.codigoOrden = codigoOrden;
        setFechaIngreso(fechaIngreso);
        setMarca(marca);
        setModelo(modelo);
        setDescripcionFalla(descripcionFalla);
        setTarifaBase(tarifaBase);
        setCliente(cliente);
        this.estado = EstadoReparacion.INGRESADO;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public EstadoReparacion getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) throws IllegalArgumentException {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public void setMarca(String marca) throws IllegalArgumentException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public void setModelo(String modelo) throws IllegalArgumentException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public void setDescripcionFalla(String descripcionFalla) throws IllegalArgumentException {
        if (descripcionFalla == null || descripcionFalla.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la falla es obligatoria.");
        }
        this.descripcionFalla = descripcionFalla.trim();
    }

    public void setTarifaBase(double tarifaBase) throws IllegalArgumentException {
        if (!Double.isFinite(tarifaBase) || tarifaBase<15000 || tarifaBase> 200000) {
            throw new IllegalArgumentException("La tarifa base debe estar entre $15.000 y $200.000.");
        }
        this.tarifaBase = tarifaBase;
    }

    public void setCliente(Cliente cliente) throws IllegalArgumentException {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar el equipo a un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract double calcularTotalReparacion();
    public double aplicarDescuento(double total) {
        return cliente.getEquipos().size() >= 3 ? total* 0.9 : total;
    }

    public String getDescripcionFalla() {
        return descripcionFalla;
    }

    public String getTipoEquipo() {
        return this instanceof ConsolaVideojuegos ? "Consola" : "Computador";
    }

    protected abstract String obtenerDetalleRecargos();
    protected abstract String obtenerDescripcionTipo();
    /** El enum define el orden permitido del flujo de reparación. */
    public void avanzarEstado() throws IllegalStateException {
        if (estado == EstadoReparacion.ENTREGADO) {
            throw new IllegalStateException("La orden ya fue entregada y no puede avanzar.");
        }
        EstadoReparacion[] estados = EstadoReparacion.values();
        estado = estados[estado.ordinal() + 1];
    }

    @Override
    public String generarCertificadoGarantia() {
        StringBuilder texto = new StringBuilder();
        texto.append("==============================================\n");
        texto.append("       MELLPLAY - CERTIFICADO DE GARANTÍA\n");
        texto.append("==============================================\n\n");
        texto.append("DATOS DEL CLIENTE\n");
        texto.append("Nombre: ").append(cliente.getNombreCompleto()).append("\n");
        texto.append("RUT: ").append(cliente.getRut()).append("\n");
        texto.append("Teléfono: ").append(cliente.getTelefono()).append("\n");
        texto.append("Correo: ").append(cliente.getCorreo()).append("\n");
        texto.append("Dirección: ").append(cliente.getDireccion()).append("\n\n");
        texto.append("DATOS DE LA ORDEN\n");
        texto.append("Código: ").append(codigoOrden).append("\n");
        texto.append("Fecha de ingreso: ").append(fechaIngreso).append("\n");
        texto.append("Equipo: ").append(marca).append(" ").append(modelo).append("\n");
        texto.append("Tipo: ").append(obtenerDescripcionTipo()).append("\n");
        texto.append("Falla: ").append(descripcionFalla).append("\n");
        texto.append("Estado: ").append(estado).append("\n\n");
        texto.append("DETALLE DEL COBRO\n");
        texto.append(String.format("Tarifa base: $%,.0f%n", tarifaBase));
        texto.append(obtenerDetalleRecargos());
        if (cliente.getEquipos().size() >= 3) texto.append("Descuento por cantidad: 10%\n");
        texto.append(String.format("TOTAL: $%,.0f%n", calcularTotalReparacion()));
        texto.append("\nGARANTÍA: ").append(getMesesGarantia()).append(" meses\n");
        texto.append("==============================================\n");
        texto.append("         Gracias por preferir MellPlay\n");
        return texto.toString();
    }
}
