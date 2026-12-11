package cl.mellplay.controller;

import cl.mellplay.model.Cliente;
import cl.mellplay.model.Computador;
import cl.mellplay.model.ConsolaVideojuegos;
import cl.mellplay.model.Equipo;
import cl.mellplay.model.EstadoReparacion;
import cl.mellplay.model.Plataforma;
import cl.mellplay.model.TipoComputador;
import cl.mellplay.repository.EquipoRepository;
import javafx.fxml.FXML;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Controlador de las órdenes de reparación de MellPlay.
 * Coordina la vista y delega la persistencia al repositorio.
 */
public class MainController {

    // ---------- Tabla ----------
    @FXML private TableView<Equipo> tabla;

    // ---------- Búsqueda ----------
    @FXML private TextField buscar;

    // ---------- Datos ----------

    private final EquipoRepository repository = new EquipoRepository();
    private List<Equipo> datos = List.of();

    // ======================== Inicialización ========================
    @FXML
    private void initialize() {
        columna("Orden", Equipo::getCodigoOrden);
        columna("Tipo", Equipo::getTipoEquipo);
        columna("Cliente", e -> e.getCliente().getNombreCompleto());
        columna("Equipo", e -> e.getMarca() + " " + e.getModelo());
        columna("Estado", e -> e.getEstado().toString());
        columna("Total", e -> String.format(Locale.forLanguageTag("es-CL"), "$%,.2f", e.calcularTotalReparacion()));
        buscar.textProperty().addListener((o, a, b) -> filtrar());
    }

    // ======================== Acciones ========================

    @FXML
    public void recargar() {
        try {
            repository.cargar();
            datos = repository.listar();
            filtrar();
        } catch (SQLException | RuntimeException e) {
            error(e);
        }
    }

    @FXML
    private void nuevo() {
        formulario(null);
    }

    @FXML
    private void editar() {
        Equipo e = seleccionado();
        if (e != null) {
            formulario(e);
        }
    }

    @FXML
    private void eliminar() {
        Equipo e = seleccionado();
        if (e == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + e.getCodigoOrden() + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.getDialogPane().getStylesheets().add(css());
        if (confirmacion.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                repository.eliminar(e);
                recargar();
            } catch (SQLException | RuntimeException ex) {
                error(ex);
            }
        }
    }

    @FXML
    private void garantia() {
        Equipo e = seleccionado();
        if (e != null) {
            TextArea t = new TextArea(e.generarCertificadoGarantia());
            t.setEditable(false);
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Garantía");
            a.setHeaderText(e.getCodigoOrden());
            a.getDialogPane().setContent(t);
            a.getDialogPane().getStylesheets().add(css());
            a.showAndWait();
        }
    }

    // ======================== Apoyo ========================

    private void columna(String nombre, Function<Equipo, String> f) {
        TableColumn<Equipo, String> c = new TableColumn<>(nombre);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        tabla.getColumns().add(c);
    }

    private void filtrar() {
        String q = buscar.getText().trim().toLowerCase(Locale.ROOT);
        List<Equipo> resultados = datos.stream()
                .filter(equipo -> {
                    String texto = equipo.getCodigoOrden() + " "
                            + equipo.getCliente().getRut() + " "
                            + equipo.getCliente().getNombreCompleto();
                    return texto.toLowerCase(Locale.ROOT).contains(q);
                })
                .toList();

        tabla.setItems(FXCollections.observableArrayList(resultados));
    }

    private void error(Exception e) {
        String mensaje = e.getMessage();
        if (e instanceof SQLException s) {
            mensaje = s.getErrorCode() == 1062 ? "El código de orden o RUT ya existe." : "Error de base de datos: " + s.getMessage();
        }
        Alert a = new Alert(Alert.AlertType.ERROR, mensaje);
        a.getDialogPane().getStylesheets().add(css());
        a.showAndWait();
    }

    private Equipo seleccionado() {
        Equipo e = tabla.getSelectionModel().getSelectedItem();
        if (e == null) {
            error(new IllegalArgumentException("Seleccione una orden."));
        }
        return e;
    }

    private String css() {
        return getClass().getResource("/cl/mellplay/view/estilos.css").toExternalForm();
    }

    private TextField campo(String valor) {
        return new TextField(valor);
    }

    private <T> ComboBox<T> combo(List<T> valores) {
        return new ComboBox<>(FXCollections.observableArrayList(valores));
    }

    private void fila(GridPane g, String nombre, Control c) {
        int i = g.getRowCount();
        g.add(new Label(nombre), 0, i);
        g.add(c, 1, i);
        c.setMaxWidth(Double.MAX_VALUE);
    }

    // ======================== Formulario secundario ========================

    private void formulario(Equipo anterior) {
        try {
            // Datos comunes de la orden
            boolean esEdicion = anterior != null;
            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(esEdicion ? "Editar orden" : "Nueva orden");
            GridPane formulario = new GridPane();
            formulario.setHgap(12);
            formulario.setVgap(8);
            formulario.setPadding(new Insets(20));
            TextField codigo = campo(esEdicion ? anterior.getCodigoOrden() : "");
            codigo.setEditable(!esEdicion);
            fila(formulario, "Código OT", codigo);
            DatePicker fecha = new DatePicker(esEdicion ? anterior.getFechaIngreso() : LocalDate.now());
            fecha.setEditable(false);
            fila(formulario, "Fecha", fecha);
            ComboBox<String> tipo = combo(List.of("Consola", "Computador"));
            tipo.setValue(esEdicion ? anterior.getTipoEquipo() : "Consola");
            fila(formulario, "Tipo", tipo);
            TextField marca = campo(esEdicion ? anterior.getMarca() : "");
            TextField modelo = campo(esEdicion ? anterior.getModelo() : "");
            TextField falla = campo(esEdicion ? anterior.getDescripcionFalla() : "");
            TextField tarifa = campo(esEdicion ? Double.toString(anterior.getTarifaBase()) : "");
            fila(formulario, "Marca", marca);
            fila(formulario, "Modelo", modelo);
            fila(formulario, "Falla", falla);
            fila(formulario, "Tarifa base", tarifa);
            // Campos específicos por tipo
            ComboBox<Plataforma> plataforma = combo(Arrays.asList(Plataforma.values()));
            TextField controles = campo("0");
            ComboBox<TipoComputador> tipoComputador = combo(Arrays.asList(TipoComputador.values()));
            TextField gbRespaldar = campo("0");
            fila(formulario, "Plataforma", plataforma);
            fila(formulario, "Controles", controles);
            fila(formulario, "Tipo computador", tipoComputador);
            fila(formulario, "GB a respaldar", gbRespaldar);
            if (anterior instanceof ConsolaVideojuegos consola) {
                plataforma.setValue(consola.getPlataforma());
                controles.setText("" + consola.getCantidadControles());
            }
            if (anterior instanceof Computador computador) {
                tipoComputador.setValue(computador.getTipo());
                gbRespaldar.setText("" + computador.getGbRespaldar());
            }
            Runnable habilitar = () -> {
                boolean consola = "Consola".equals(tipo.getValue());
                plataforma.setDisable(!consola);
                controles.setDisable(!consola);
                tipoComputador.setDisable(consola);
                gbRespaldar.setDisable(consola);
            };
            tipo.valueProperty().addListener((o, a, b) -> habilitar.run());
            habilitar.run();
            // Asociación con el cliente
            ComboBox<Cliente> cliente = combo(repository.clientes());
            if (esEdicion) {
                cliente.getItems().stream()
                        .filter(campoCliente -> campoCliente.getRut().equals(anterior.getCliente().getRut()))
                        .findFirst().ifPresent(cliente::setValue);
            }
            fila(formulario, "Cliente existente", cliente);
            CheckBox clienteNuevo = new CheckBox("Registrar cliente nuevo");
            fila(formulario, "Cliente nuevo", clienteNuevo);
            TextField rut = campo("");
            TextField nombre = campo("");
            TextField telefono = campo("");
            TextField correo = campo("");
            TextField direccion = campo("");
            fila(formulario, "RUT", rut);
            fila(formulario, "Nombre", nombre);
            fila(formulario, "Teléfono", telefono);
            fila(formulario, "Correo", correo);
            fila(formulario, "Dirección", direccion);
            for (Control campoCliente : List.of(rut, nombre, telefono, correo, direccion)) {
                campoCliente.disableProperty().bind(clienteNuevo.selectedProperty().not());
            }
            cliente.disableProperty().bind(clienteNuevo.selectedProperty());
            // Estado y acciones del formulario
            EstadoReparacion actual = esEdicion ? anterior.getEstado() : EstadoReparacion.INGRESADO;
            List<EstadoReparacion> estados = new ArrayList<>();
            estados.add(actual);
            if (esEdicion && actual != EstadoReparacion.ENTREGADO) {
                estados.add(EstadoReparacion.values()[actual.ordinal() + 1]);
            }
            ComboBox<EstadoReparacion> estado = combo(estados);
            estado.setValue(esEdicion ? anterior.getEstado() : EstadoReparacion.INGRESADO);
            estado.setDisable(!esEdicion);
            fila(formulario, "Estado", estado);
            Button guardar = new Button("Guardar");
            guardar.setDefaultButton(true);
            guardar.setOnAction(evento -> {
                try {
                    Cliente clienteSeleccionado = clienteNuevo.isSelected() ? new Cliente(rut.getText(), nombre.getText(), telefono.getText(),
                            correo.getText(), direccion.getText()) : cliente.getValue();
                    double tarifaBase = numero(tarifa, "tarifa base");
                    Equipo equipo;
                    if ("Consola".equals(tipo.getValue())) {
                        equipo = new ConsolaVideojuegos(codigo.getText(), fecha.getValue(),
                                marca.getText(), modelo.getText(), falla.getText(), tarifaBase,
                                clienteSeleccionado, plataforma.getValue(), entero(controles, "controles"));
                    } else {
                        equipo = new Computador(codigo.getText(), fecha.getValue(),
                                marca.getText(), modelo.getText(), falla.getText(), tarifaBase,
                                clienteSeleccionado, tipoComputador.getValue(), entero(gbRespaldar, "GB"));
                    }
                    while (equipo.getEstado() != estado.getValue()) {
                        equipo.avanzarEstado();
                    }
                    repository.guardar(equipo, esEdicion, clienteNuevo.isSelected());
                    ventana.close();
                    recargar();
                } catch (SQLException | RuntimeException excepcion) {
                    error(excepcion);
                }
            });
            Button cancelar = new Button("Cancelar");
            cancelar.setOnAction(evento -> ventana.close());
            formulario.add(new HBox(10, guardar, cancelar), 1, formulario.getRowCount());
            ScrollPane scroll = new ScrollPane(formulario);
            scroll.setFitToWidth(true);
            Scene escena = new Scene(scroll, 650, 780);
            escena.getStylesheets().add(css());
            ventana.setScene(escena);
            ventana.showAndWait();
        } catch (SQLException | RuntimeException excepcion) {
            error(excepcion);
        }
    }

    // ======================== Lectura de datos ========================

    private double numero(TextField c, String nombre) {
        try {
            return Double.parseDouble(c.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un número válido para " + nombre + ".");
        }
    }

    private int entero(TextField c, String nombre) {
        try {
            return Integer.parseInt(c.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingrese un entero válido para " + nombre + ".");
        }
    }
}
