package controller;

import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Pengguna;
import model.Peran;
import model.Repositori;
import model.RepositoriXml;

public class RegisterController {

    private final RepositoriXml<Pengguna> repo = Repositori.pengguna();

    @FXML
    private TextField tfNama;
    @FXML
    private TextField tfUsername;
    @FXML
    private PasswordField tfPassword;

    @FXML
    private void daftar() {

        String nama = tfNama.getText() == null ? "" : tfNama.getText().trim();
        String user = tfUsername.getText() == null ? "" : tfUsername.getText().trim();
        String pass = tfPassword.getText() == null ? "" : tfPassword.getText();

        if (nama.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            Dialog.peringatan("Nama, username, dan password wajib diisi.");
            return;
        }

        if (pass.length() < 4) {
            Dialog.peringatan("Password minimal 4 karakter.");
            return;
        }

        List<Pengguna> daftar = repo.muatSemua();
        for (Pengguna p : daftar) {
            if (p.getUsername() != null && p.getUsername().equalsIgnoreCase(user)) {
                Dialog.peringatan("Username \"" + user + "\" sudah dipakai. Pilih yang lain.");
                return;
            }
        }

        Pengguna baru = new Pengguna(repo.idAcak8Digit(), user, pass, nama, Peran.PELANGGAN);
        repo.tambah(baru);
        Dialog.info("Akun pelanggan berhasil dibuat. Silakan login dengan username \"" + user + "\".");
        tutup();
    }

    @FXML
    private void batal() {
        tutup();
    }

    private void tutup() {

        Stage panggung = (Stage) tfUsername.getScene().getWindow();
        panggung.close();
    }
}
