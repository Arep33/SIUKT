package controller;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Pengguna;
import model.Repositori;
import model.Sesi;

public class LoginController implements Initializable {

    @FXML
    private TextField tfUsername;

    @FXML
    private PasswordField tfPassword;

    @FXML
    private Label lblPesan;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblPesan.setText("");
    }

    @FXML
    private void masuk() {

        String user = tfUsername.getText() == null ? "" : tfUsername.getText().trim();
        String pass = tfPassword.getText() == null ? "" : tfPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblPesan.setOpacity(1);
            lblPesan.setText("Username dan password wajib diisi.");
            return;
        }

        List<Pengguna> daftar = Repositori.pengguna().muatSemua();
        Pengguna cocok = null;
        for (Pengguna p : daftar) {
            if (p.cocok(user, pass)) {
                cocok = p;
                break;
            }
        }

        if (cocok == null) {

            lblPesan.setText("Username atau password salah.");
            lblPesan.setOpacity(1);
            return;
        }

        Sesi.masuk(cocok);
        bukaAplikasi(cocok);
    }

    private void bukaAplikasi(Pengguna pengguna) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
            Parent akar = loader.load();

            MainController main = loader.getController();
            main.setPengguna(pengguna);

            Stage panggung = (Stage) tfUsername.getScene().getWindow();
            panggung.setScene(new Scene(akar, 1000, 640));
            panggung.setTitle("SIUKT - " + pengguna.getPeran().getLabel());
            panggung.centerOnScreen();
        } catch (Exception e) {

            Dialog.galat("Gagal membuka aplikasi: " + e.getMessage());
        }
    }

    @FXML
    private void bukaDaftar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/RegisterView.fxml"));
            Parent akar = loader.load();

            Stage panggung = new Stage();
            panggung.setTitle("Daftar Akun Pelanggan");

            panggung.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            panggung.setScene(new Scene(akar));
            panggung.showAndWait();
        } catch (Exception e) {
            Dialog.galat("Gagal membuka form daftar: " + e.getMessage());
        }
    }
}
