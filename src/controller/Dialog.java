package controller;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public final class Dialog {

    private Dialog() {
    }

    private static Window jendelaAktif() {
        Window fokus = null;
        Window cadangan = null;

        for (Window w : Window.getWindows()) {

            if (!w.isShowing()) {

                continue;
            }
            if (cadangan == null) {
                cadangan = w;
            }

            if (w.isFocused()) {
                fokus = w;
            }
        }

        return fokus != null ? fokus : cadangan;
    }

    public static String[] mintaLogin(String pesan) {

        javafx.scene.control.Dialog<String[]> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Verifikasi Akun");
        dialog.setHeaderText(pesan);
        dialog.initOwner(jendelaAktif());

        ButtonType tombolVerifikasi = new ButtonType("Verifikasi", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(tombolVerifikasi, ButtonType.CANCEL);

        TextField tfUser = new TextField();
        tfUser.setPromptText("Username");
        PasswordField tfPass = new PasswordField();
        tfPass.setPromptText("Password");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Username"), 0, 0);
        grid.add(tfUser, 1, 0);
        grid.add(new Label("Password"), 0, 1);
        grid.add(tfPass, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(tombol -> {
            if (tombol == tombolVerifikasi) {

                return new String[] { tfUser.getText(), tfPass.getText() };
            }
            return null;
        });

        Optional<String[]> hasil = dialog.showAndWait();

        return hasil.orElse(null);
    }

    public static void info(String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, "Informasi", pesan);
    }

    public static void rincian(String judul, String isi) {
        TextArea area = new TextArea(isi);
        area.setEditable(false);
        area.setWrapText(false);
        area.setPrefColumnCount(42);
        area.setPrefRowCount(16);
        area.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 13px;");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(jendelaAktif());
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(area);
        alert.setResizable(true);
        alert.showAndWait();
    }

    public static void peringatan(String pesan) {
        tampilkan(Alert.AlertType.WARNING, "Peringatan", pesan);
    }

    public static void galat(String pesan) {
        tampilkan(Alert.AlertType.ERROR, "Kesalahan", pesan);
    }

    public static boolean konfirmasi(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(jendelaAktif());
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        Optional<ButtonType> jawaban = alert.showAndWait();

        return jawaban.isPresent() && jawaban.get() == ButtonType.OK;
    }

    private static void tampilkan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe, pesan);
        alert.initOwner(jendelaAktif());
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
