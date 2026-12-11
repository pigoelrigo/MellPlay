package cl.mellplay.model;

import java.util.ArrayList;
import java.util.List;

/** Representa a una persona que solicita servicios de reparación. */
public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;
    private String direccion;
    private final List<Equipo> equipos = new ArrayList<>();
    public Cliente(String rut, String nombreCompleto, String telefono, String correo,
            String direccion) throws IllegalArgumentException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws IllegalArgumentException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws IllegalArgumentException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws IllegalArgumentException {
        if (telefono == null || !telefono.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws IllegalArgumentException {
        if (correo == null || !correo.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El correo electrónico ingresado no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) throws IllegalArgumentException {
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección es obligatoria.");
        }
        this.direccion = direccion.trim();
    }
    /** Se entrega una copia para proteger la colección interna. */
    public List<Equipo> getEquipos() {
        return new ArrayList<>(equipos);
    }

    public void agregarEquipo(Equipo equipo) {
        if (equipo != null && !equipos.contains(equipo)) {
            equipos.add(equipo);
        }
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
