package Space_Suit_Manager.Controller;

import Space_Suit_Manager.modelo.Traje_Espacial;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class TrajeController implements Initializable {

    // ========= CAMPOS DEL FORMULARIO =========
    @FXML private TextField txtId;
    @FXML private TextField txtTalla;
    @FXML private TextField txtPeso;
    @FXML private DatePicker dateInspeccion;

    // ========= TABLA =========
    @FXML private TableView<Traje_Espacial> tblTrajes;
    @FXML private TableColumn<Traje_Espacial, String> colId;
    @FXML private TableColumn<Traje_Espacial, String> colTalla;
    @FXML private TableColumn<Traje_Espacial, Double> colPeso;
    @FXML private TableColumn<Traje_Espacial, String> colFecha;

    // Lista observable
    private final ObservableList<Traje_Espacial> listaTrajes = FXCollections.observableArrayList();

    // Archivo serializado
    private final File archivo = new File("trajes_espaciales.dat");


    // ========= MÉTODOS PRINCIPALES =========
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Configurar columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id_traje"));
        colTalla.setCellValueFactory(new PropertyValueFactory<>("talla"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso_soportado"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha_inspeccion"));

        tblTrajes.setItems(listaTrajes);
    }

    // ========================= CRUD =========================

    @FXML
    private void guardarTraje(ActionEvent e) {

        try {
            String id = txtId.getText().trim();
            String talla = txtTalla.getText().trim();
            String pesoTxt = txtPeso.getText().trim();
            LocalDate fecha = dateInspeccion.getValue();

            if (id.isEmpty() || talla.isEmpty() || pesoTxt.isEmpty() || fecha == null) {
                mostrarAlerta("Error", "Todos los campos son obligatorios.");
                return;
            }

            double peso = Double.parseDouble(pesoTxt);

            Traje_Espacial traje = new Traje_Espacial(
                    id,
                    talla,
                    peso,
                    fecha.toString()
            );

            listaTrajes.add(traje);
            limpiarCampos();
            mostrarAlerta("Éxito", "Traje registrado correctamente.");

        } catch (NumberFormatException ex) {
            mostrarAlerta("Error", "El peso debe ser un número válido.");
        }
    }

    @FXML
    private void modificarTraje(ActionEvent e) {
        Traje_Espacial seleccionado = tblTrajes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un traje para modificar.");
            return;
        }

        try {
            String talla = txtTalla.getText().trim();
            String pesoTxt = txtPeso.getText().trim();
            LocalDate fecha = dateInspeccion.getValue();

            if (talla.isEmpty() || pesoTxt.isEmpty() || fecha == null) {
                mostrarAlerta("Error", "Todos los campos son obligatorios.");
                return;
            }

            seleccionado.setTalla(talla);
            seleccionado.setPeso_soportado(Double.parseDouble(pesoTxt));
            seleccionado.setFecha_inspeccion(fecha.toString());

            tblTrajes.refresh();
            limpiarCampos();
            mostrarAlerta("Éxito", "Traje modificado correctamente.");
        } catch (Exception ex) {
            mostrarAlerta("Error", "Datos inválidos.");
        }
    }

    @FXML
    private void eliminarTraje(ActionEvent e) {
        Traje_Espacial seleccionado = tblTrajes.getSelectionModel().getSelectedItem();

        if (seleccionado != null) {
            listaTrajes.remove(seleccionado);
            limpiarCampos();
            mostrarAlerta("Éxito", "Traje eliminado.");
        } else {
            mostrarAlerta("Atención", "Seleccione un traje para eliminar.");
        }
    }


    // ================= SERIALIZAR / DESERIALIZAR ================

    @FXML
    private void serializarTrajes(ActionEvent e) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(new ArrayList<>(listaTrajes));
            mostrarAlerta("Éxito", "Trajes guardados correctamente.");
        } catch (Exception ex) {
            mostrarAlerta("Error", "No se pudo guardar: " + ex.getMessage());
        }
    }

    @FXML
    private void deserializarTrajes(ActionEvent e) {

        if (!archivo.exists()) {
            mostrarAlerta("Aviso", "No existe archivo serializado.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {

            @SuppressWarnings("unchecked")
            ArrayList<Traje_Espacial> leidos = (ArrayList<Traje_Espacial>) ois.readObject();

            listaTrajes.setAll(leidos);
            tblTrajes.refresh();

            mostrarAlerta("Éxito", "Trajes cargados correctamente.");

        } catch (Exception ex) {
            mostrarAlerta("Error", "Error al leer archivo: " + ex.getMessage());
        }
    }


    // ========================= SELECCIÓN =========================

    @FXML
    private void mostrarSeleccion(MouseEvent e) {
        Traje_Espacial seleccionado = tblTrajes.getSelectionModel().getSelectedItem();

        if (seleccionado != null) {
            txtId.setText(seleccionado.getId_traje());
            txtTalla.setText(seleccionado.getTalla());
            txtPeso.setText(String.valueOf(seleccionado.getPeso_soportado()));
            dateInspeccion.setValue(LocalDate.parse(seleccionado.getFecha_inspeccion()));
        }
    }

    // ========================= MÉTODOS AUXILIARES =========================

    private void limpiarCampos() {
        txtId.clear();
        txtTalla.clear();
        txtPeso.clear();
        dateInspeccion.setValue(null);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
