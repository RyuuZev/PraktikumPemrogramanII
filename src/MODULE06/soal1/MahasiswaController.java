package MODULE06.soal1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MahasiswaController {

    @FXML
    private TableView<Mahasiswa> tabelMahasiswa;

    @FXML
    private TableColumn<Mahasiswa, String> kolomNim;

    @FXML
    private TableColumn<Mahasiswa, String> kolomNama;

    @FXML
    public void initialize() {
        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));

        tabelMahasiswa.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        ObservableList<Mahasiswa> data = FXCollections.observableArrayList(
                new Mahasiswa(1, "Muhammad Kurniawan Pasya", "2510817210026"),
                new Mahasiswa(2, "Muhammad Devin Yuwono", "2510817210007"),
                new Mahasiswa(3, "Muhammad Rizky Ramadhani", "2510817210004"),
                new Mahasiswa(4, "Rifqi Aufa Riyadh", "2510817210003"),
                new Mahasiswa(5, "Nathan Aziz", "2510817210004"),
                new Mahasiswa(6, "Ahmad Fauzan", "2510817210005"),
                new Mahasiswa(7, "Rizky Maulana", "2510817210006"),
                new Mahasiswa(8, "Siti Nurhaliza", "2510817210007"),
                new Mahasiswa(9, "Bagas Pratama", "2510817210008"),
                new Mahasiswa(10, "Nur Aisyah", "2510817210009")
        );

        tabelMahasiswa.setItems(data);
    }
}