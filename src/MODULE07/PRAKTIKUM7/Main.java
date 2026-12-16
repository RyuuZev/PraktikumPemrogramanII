package MODULE07.PRAKTIKUM7;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.*;

public class Main extends Application {

    private static final String SUCCESS_STYLE = "-fx-text-fill: #15803d; -fx-font-weight: bold;";
    private static final String ERROR_STYLE = "-fx-text-fill: #b91c1c; -fx-font-weight: bold;";

    private final TokoBukuDAO dao = new TokoBukuDAO();
    private final ObservableList<Pelanggan> customerData = FXCollections.observableArrayList();
    private final ObservableList<Buku> bookData = FXCollections.observableArrayList();
    private final ObservableList<Penjualan> salesData = FXCollections.observableArrayList();

    private CrudTab<Pelanggan> customerTab;
    private CrudTab<Buku> bookTab;
    private CrudTab<Penjualan> salesTab;

    @FunctionalInterface interface SqlAction { void run() throws SQLException; }
    @FunctionalInterface interface SqlSupplier<T> { T get() throws SQLException; }
    @FunctionalInterface interface SqlConsumer<T> { void accept(T item) throws SQLException; }
    @FunctionalInterface interface SqlIntConsumer { void accept(int id) throws SQLException; }
    private record FormRow(String label, Control control) {}

    @Override
    public void start(Stage primaryStage) {
        Label title = new Label("Sistem Toko Buku");
                title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

                VBox header = new VBox(title);
                header.setPadding(new Insets(16, 18, 14, 18));

        customerTab = buildCustomerTab();
        bookTab = buildBookTab();
        salesTab = buildSalesTab();

        TabPane tabPane = new TabPane(
                new Tab("Pelanggan", customerTab.root),
                new Tab("Buku", bookTab.root),
                new Tab("Penjualan", salesTab.root)
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane(tabPane);
        root.setTop(header);
        root.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-color: #f8fafc;");

        primaryStage.setTitle("PRAKTIKUM 7 - Java Database Connectivity");
        primaryStage.setScene(new Scene(root, 1000, 680));
        primaryStage.show();

        loadAllOnStartup();
    }

    private CrudTab<Pelanggan> buildCustomerTab() {
        TextField nameField = createField("Masukkan nama pelanggan");
        TextField emailField = createField("Masukkan email (contoh: nama@email.com)");
        TextField phoneField = createField("Masukkan nomor telepon");

        CrudTab<Pelanggan> tab = new CrudTab<>(
                customerData, "pelanggan",
                List.of(new FormRow("Nama", nameField), new FormRow("Email", emailField), new FormRow("Telepon", phoneField)),
                Pelanggan::getPelangganId,
                id -> {
                    String name = requireText(nameField.getText(), "Nama pelanggan");
                    String email = requireText(emailField.getText(), "Email pelanggan");
                    if (!email.contains("@")) throw new IllegalArgumentException("Format email tidak valid (harus mengandung '@').");
                    String phone = requireText(phoneField.getText(), "Nomor telepon");
                    return new Pelanggan(id, name, email, phone);
                },
                c -> { nameField.setText(c.getNama()); emailField.setText(c.getEmail()); phoneField.setText(c.getTelepon()); },
                () -> { nameField.clear(); emailField.clear(); phoneField.clear(); },
                dao::getAllPelanggan, dao::insertPelanggan, dao::updatePelanggan, dao::deletePelanggan,
                () -> salesTab.reloadQuietly()
        );
        return tab.addColumn("ID", Pelanggan::getPelangganId, 90)
                .addColumn("Nama", Pelanggan::getNama, 0)
                .addColumn("Email", Pelanggan::getEmail, 0)
                .addColumn("Telepon", Pelanggan::getTelepon, 0);
    }

    private CrudTab<Buku> buildBookTab() {
        TextField titleField = createField("Masukkan judul buku");
        TextField authorField = createField("Masukkan nama penulis");
        TextField priceField = createField("Masukkan harga (contoh: 85000)");
        TextField stockField = createField("Masukkan stok (contoh: 10)");

        CrudTab<Buku> tab = new CrudTab<>(
                bookData, "buku",
                List.of(new FormRow("Judul", titleField), new FormRow("Penulis", authorField),
                        new FormRow("Harga", priceField), new FormRow("Stok", stockField)),
                Buku::getBukuId,
                id -> new Buku(
                        id,
                        requireText(titleField.getText(), "Judul buku"),
                        requireText(authorField.getText(), "Nama penulis"),
                        parsePositiveDouble(priceField.getText(), "Harga"),
                        parseNonNegativeInt(stockField.getText(), "Stok")
                ),
                b -> {
                    titleField.setText(b.getJudul());
                    authorField.setText(b.getPenulis());
                    priceField.setText(String.format("%.0f", b.getHarga()));
                    stockField.setText(String.valueOf(b.getStok()));
                },
                () -> { titleField.clear(); authorField.clear(); priceField.clear(); stockField.clear(); },
                dao::getAllBuku, dao::insertBuku, dao::updateBuku, dao::deleteBuku,
                () -> salesTab.reloadQuietly()
        );
        return tab.addColumn("ID", Buku::getBukuId, 90)
                .addColumn("Judul", Buku::getJudul, 0)
                .addColumn("Penulis", Buku::getPenulis, 0)
                .addColumn("Harga", b -> String.format("%.0f", b.getHarga()), 0)
                .addColumn("Stok", Buku::getStok, 100);
    }

    private CrudTab<Penjualan> buildSalesTab() {
        ComboBox<Pelanggan> customerCombo = configureCombo(customerData, "Pilih pelanggan", Pelanggan::getNama);
        ComboBox<Buku> bookCombo = configureCombo(bookData, "Pilih buku", Buku::getJudul);
        TextField qtyField = createField("Masukkan jumlah beli");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(320);

        TextField totalField = createField("Otomatis dihitung (jumlah x harga)");
        totalField.setEditable(false);
        totalField.setStyle("-fx-background-color: #e2e8f0;");

        Runnable recalcTotal = () -> {
            Buku book = bookCombo.getValue();
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                totalField.setText(book != null && qty > 0 ? String.format("%.0f", qty * book.getHarga()) : "");
            } catch (NumberFormatException e) {
                totalField.clear();
            }
        };
        bookCombo.valueProperty().addListener((obs, o, n) -> recalcTotal.run());
        qtyField.textProperty().addListener((obs, o, n) -> recalcTotal.run());

        CrudTab<Penjualan> tab = new CrudTab<>(
                salesData, "penjualan",
                List.of(new FormRow("Pelanggan", customerCombo), new FormRow("Buku", bookCombo),
                        new FormRow("Jumlah", qtyField), new FormRow("Tanggal", datePicker),
                        new FormRow("Total Harga", totalField)),
                Penjualan::getPenjualanId,
                id -> {
                    Pelanggan c = customerCombo.getValue();
                    Buku b = bookCombo.getValue();
                    if (c == null) throw new IllegalArgumentException("Pelanggan wajib dipilih.");
                    if (b == null) throw new IllegalArgumentException("Buku wajib dipilih.");
                    int qty = parsePositiveInt(qtyField.getText(), "Jumlah pembelian");
                    LocalDate date = datePicker.getValue();
                    if (date == null) throw new IllegalArgumentException("Tanggal transaksi wajib dipilih.");
                    return new Penjualan(id, qty, qty * b.getHarga(), date, c.getPelangganId(), b.getBukuId(), c.getNama(), b.getJudul());
                },
                s -> {
                    selectById(customerCombo, customerData, Pelanggan::getPelangganId, s.getPelangganId());
                    selectById(bookCombo, bookData, Buku::getBukuId, s.getBukuId());
                    qtyField.setText(String.valueOf(s.getJumlah()));
                    datePicker.setValue(s.getTanggal());
                    totalField.setText(String.format("%.0f", s.getTotalHarga()));
                },
                () -> { customerCombo.setValue(null); bookCombo.setValue(null); qtyField.clear(); datePicker.setValue(LocalDate.now()); totalField.clear(); },
                () -> { customerData.setAll(dao.getAllPelanggan()); bookData.setAll(dao.getAllBuku()); return dao.getAllPenjualan(); },
                dao::insertPenjualan, dao::updatePenjualan, dao::deletePenjualan,
                () -> {}
        );
        return tab.addColumn("ID", Penjualan::getPenjualanId, 80)
                .addColumn("Pelanggan", Penjualan::getNamaPelanggan, 0)
                .addColumn("Buku", Penjualan::getJudulBuku, 0)
                .addColumn("Jumlah", Penjualan::getJumlah, 90)
                .addColumn("Total Harga", s -> String.format("%.0f", s.getTotalHarga()), 0)
                .addColumn("Tanggal", Penjualan::getTanggal, 0);
    }

    private void loadAllOnStartup() {
        try {
            customerData.setAll(dao.getAllPelanggan());
            bookData.setAll(dao.getAllBuku());
            salesData.setAll(dao.getAllPenjualan());
            customerTab.setStatus("Terhubung ke database. Data siap.", true);
            bookTab.setStatus("Terhubung ke database. Data siap.", true);
            salesTab.setStatus("Terhubung ke database. Data siap.", true);
        } catch (SQLException e) {
            customerData.clear();
            bookData.clear();
            salesData.clear();
            String msg = "Koneksi ke database gagal: " + e.getMessage();
            customerTab.setStatus(msg, false);
            bookTab.setStatus(msg, false);
            salesTab.setStatus(msg, false);
            Alert alert = new Alert(Alert.AlertType.WARNING,
                    "Pastikan MySQL di XAMPP aktif dan schema.sql sudah dijalankan.\n\nDetail: " + e.getMessage());
            alert.setTitle("Koneksi Database Gagal");
            alert.setHeaderText("Tidak dapat terhubung ke database praktikum7_tokobuku");
            alert.showAndWait();
        }
    }

    private static class CrudTab<T> {
        final ObservableList<T> items;
        final TableView<T> table;
        final Label statusLabel = new Label("Siap.");
        final Button updateBtn = new Button("Update");
        final Button deleteBtn = new Button("Hapus");
        final VBox root;
        final SqlSupplier<ObservableList<T>> loader;
        final Runnable formCleaner;

        CrudTab(ObservableList<T> items, String entityName, List<FormRow> rows, ToIntFunction<T> idGetter,
                Function<Integer, T> formParser, Consumer<T> formFiller, Runnable formCleaner,
                SqlSupplier<ObservableList<T>> loader, SqlConsumer<T> inserter, SqlConsumer<T> updater,
                SqlIntConsumer deleter, Runnable afterMutate) {
            this.items = items;
            this.loader = loader;
            this.formCleaner = formCleaner;

            GridPane form = new GridPane();
            form.setHgap(12);
            form.setVgap(10);
            for (int i = 0; i < rows.size(); i++) {
                form.add(new Label(rows.get(i).label()), 0, i);
                form.add(rows.get(i).control(), 1, i);
            }

            Button saveBtn = new Button("Simpan");
            Button reloadBtn = new Button("Muat Ulang");
            Button clearBtn = new Button("Bersihkan");
            updateBtn.setDisable(true);
            deleteBtn.setDisable(true);
            statusLabel.setWrapText(true);

            table = new TableView<>(items);
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            table.setPlaceholder(new Label("Belum ada data " + entityName + "."));

            table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
                if (selected != null) formFiller.accept(selected);
                updateBtn.setDisable(selected == null);
                deleteBtn.setDisable(selected == null);
            });

            saveBtn.setOnAction(e -> execute(() -> inserter.accept(formParser.apply(0)),
                    "Data " + entityName + " berhasil disimpan.",
                    "Gagal menyimpan: data duplikat atau melanggar aturan integritas database.", afterMutate));

            updateBtn.setOnAction(e -> execute(() -> {
                T selected = requireSelected(entityName);
                updater.accept(formParser.apply(idGetter.applyAsInt(selected)));
            }, "Data " + entityName + " berhasil diperbarui.",
                    "Gagal memperbarui: data duplikat atau melanggar aturan integritas database.", afterMutate));

            deleteBtn.setOnAction(e -> {
                T selected = table.getSelectionModel().getSelectedItem();
                if (selected == null) { setStatus("Pilih data " + entityName + " terlebih dahulu.", false); return; }
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Hapus data " + entityName + " terpilih?");
                confirm.setTitle("Konfirmasi Hapus");
                confirm.setHeaderText(null);
                if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                    execute(() -> deleter.accept(idGetter.applyAsInt(selected)),
                            "Data " + entityName + " berhasil dihapus.",
                            "Tidak dapat menghapus " + entityName + " karena masih digunakan pada data penjualan.", afterMutate);
                }
            });

            reloadBtn.setOnAction(e -> execute(() -> {}, "Data " + entityName + " berhasil dimuat ulang.", "", () -> {}));
            clearBtn.setOnAction(e -> { clearForm(); setStatus("Form " + entityName + " dibersihkan.", true); });

            root = new VBox(12, form, new HBox(8, saveBtn, updateBtn, deleteBtn, reloadBtn, clearBtn), statusLabel, table);
            root.setPadding(new Insets(16));
            VBox.setVgrow(table, Priority.ALWAYS);
        }

        <V> CrudTab<T> addColumn(String title, Function<T, V> getter, double maxWidth) {
            TableColumn<T, V> col = new TableColumn<>(title);
            col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
            if (maxWidth > 0) col.setMaxWidth(maxWidth);
            table.getColumns().add(col);
            return this;
        }

        private T requireSelected(String entityName) {
            T selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Pilih data " + entityName + " terlebih dahulu.");
            return selected;
        }

        private void execute(SqlAction action, String successMsg, String integrityMsg, Runnable afterMutate) {
            try {
                action.run();
                items.setAll(loader.get());
                clearForm();
                afterMutate.run();
                setStatus(successMsg, true);
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), false);
            } catch (SQLIntegrityConstraintViolationException e) {
                setStatus(integrityMsg, false);
            } catch (SQLException e) {
                setStatus("Kesalahan database: " + e.getMessage(), false);
            }
        }

        void reloadQuietly() {
            try { items.setAll(loader.get()); } catch (SQLException ignored) {}
        }

        void clearForm() {
            table.getSelectionModel().clearSelection();
            formCleaner.run();
            updateBtn.setDisable(true);
            deleteBtn.setDisable(true);
        }

        void setStatus(String message, boolean success) {
            statusLabel.setText(message);
            statusLabel.setStyle(success ? SUCCESS_STYLE : ERROR_STYLE);
        }
    }

    private static TextField createField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(320);
        return field;
    }

    private static <T> ComboBox<T> configureCombo(ObservableList<T> data, String prompt, Function<T, String> labelFn) {
        ComboBox<T> combo = new ComboBox<>(data);
        combo.setPromptText(prompt);
        combo.setPrefWidth(320);
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : labelFn.apply(item));
            }
        });
        combo.setConverter(new StringConverter<>() {
            @Override public String toString(T item) { return item == null ? "" : labelFn.apply(item); }
            @Override public T fromString(String s) { return null; }
        });
        return combo;
    }

    private static <T> void selectById(ComboBox<T> combo, ObservableList<T> list, ToIntFunction<T> idFn, int targetId) {
        combo.setValue(list.stream().filter(item -> idFn.applyAsInt(item) == targetId).findFirst().orElse(null));
    }

    private static String requireText(String value, String fieldName) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) throw new IllegalArgumentException(fieldName + " wajib diisi.");
        return trimmed;
    }

    private static double parsePositiveDouble(String value, String fieldName) {
        try {
            double num = Double.parseDouble(requireText(value, fieldName));
            if (num <= 0) throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
            return num;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka yang valid.");
        }
    }

    private static int parseNonNegativeInt(String value, String fieldName) {
        try {
            int num = Integer.parseInt(requireText(value, fieldName));
            if (num < 0) throw new IllegalArgumentException(fieldName + " tidak boleh negatif (>= 0).");
            return num;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat yang valid.");
        }
    }

    private static int parsePositiveInt(String value, String fieldName) {
        try {
            int num = Integer.parseInt(requireText(value, fieldName));
            if (num <= 0) throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
            return num;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat yang valid.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
