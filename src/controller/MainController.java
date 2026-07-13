package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Pengguna;
import model.Peran;
import model.Pesanan;
import model.Repositori;
import model.RepositoriXml;
import model.Sesi;

public class MainController {

    @FXML
    private BorderPane akar;

    @FXML
    private VBox kotakMenu;

    @FXML
    private Label lblPengguna;

    @FXML
    private Label lblPeran;

    @FXML
    private Button btnHapusAkun;

    private Pengguna pengguna;

    private Button tombolMenuAktif;

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
        lblPengguna.setText(pengguna.getNamaLengkap());
        lblPeran.setText(pengguna.getPeran().getLabel());

        boolean bolehHapusSendiri = pengguna.getPeran() == Peran.PELANGGAN;
        btnHapusAkun.setVisible(bolehHapusSendiri);
        btnHapusAkun.setManaged(bolehHapusSendiri);

        bangunMenu();
        bukaHalamanAwal();
    }

    private void bangunMenu() {

        kotakMenu.getChildren().clear();
        tombolMenuAktif = null;

        switch (pengguna.getPeran()) {
            case PEMILIK:
                tambahTombol("Dashboard", "/view/DashboardView.fxml");

                tambahTombol("Pesanan Masuk", "/view/PesananView.fxml");
                tambahTombol("Produk", "/view/ProdukView.fxml");
                tambahTombol("Bahan Baku", "/view/BahanView.fxml");
                tambahTombol("Pesanan untuk Dikerjakan", "/view/PesananPemilikView.fxml");
                break;
            case STAF:
                tambahTombol("Pesanan Masuk", "/view/PesananView.fxml");
                tambahTombol("Verifikasi Pembayaran", "/view/VerifikasiView.fxml");
                tambahTombol("Produk", "/view/ProdukView.fxml");
                tambahTombol("Bahan Baku", "/view/BahanView.fxml");
                break;
            case PELANGGAN:
            default:
                tambahTombol("Belanja (Katalog)", "/view/KatalogView.fxml");
                tambahTombol("Keranjang", "/view/KeranjangView.fxml");
                tambahTombol("Riwayat Pesanan Saya", "/view/RiwayatView.fxml");
                break;
        }
    }

    private void bukaHalamanAwal() {
        switch (pengguna.getPeran()) {
            case PEMILIK:
                tampilkan("/view/DashboardView.fxml");
                break;
            case STAF:
                tampilkan("/view/PesananView.fxml");
                break;
            case PELANGGAN:
            default:
                tampilkan("/view/KatalogView.fxml");
                break;
        }
    }

    private void tambahTombol(String teks, String berkasFxml) {
        Button tombol = new Button(teks);
        tombol.getStyleClass().add("menu-tombol");
        tombol.setMaxWidth(Double.MAX_VALUE);

        tombol.setOnAction(e -> {
            setMenuAktif(tombol);
            tampilkan(berkasFxml);
        });
        kotakMenu.getChildren().add(tombol);

        if (tombolMenuAktif == null) {
            setMenuAktif(tombol);
        }
    }

    private void setMenuAktif(Button tombol) {
        if (tombolMenuAktif != null) {
            tombolMenuAktif.getStyleClass().remove("menu-tombol-aktif");
        }
        tombol.getStyleClass().add("menu-tombol-aktif");
        tombolMenuAktif = tombol;
    }

    private void tampilkan(String berkasFxml) {
        try {

            Parent halaman = FXMLLoader.load(getClass().getResource(berkasFxml));
            akar.setCenter(halaman);
        } catch (IOException e) {

            Dialog.galat("Gagal memuat halaman: " + e.getMessage());
        }
    }

    @FXML
    private void keluar() {

        if (!Dialog.konfirmasi("Keluar dari akun " + pengguna.getNamaLengkap() + "?")) {
            return;
        }
        Sesi.keluar();
        kembaliKeLogin();
    }

    @FXML
    private void hapusAkun() {

        if (pengguna.getPeran() != Peran.PELANGGAN) {
            Dialog.peringatan("Akun dengan peran " + pengguna.getPeran().getLabel()
                    + " tidak dapat menghapus akunnya sendiri lewat fitur ini.");
            return;
        }

        String[] kredensial = Dialog.mintaLogin(
                "Untuk menghapus akun \"" + pengguna.getNamaLengkap() + "\", masukkan ulang "
                + "username dan password Anda seperti saat login.");
        if (kredensial == null) {
            return;
        }

        String user = kredensial[0] == null ? "" : kredensial[0].trim();
        String pass = kredensial[1] == null ? "" : kredensial[1];

        if (!user.equalsIgnoreCase(pengguna.getUsername()) || !pengguna.cocok(user, pass)) {
            Dialog.galat("Username atau password tidak cocok dengan akun yang sedang login. "
                    + "Akun tidak jadi dihapus.");
            return;
        }

        if (!Dialog.konfirmasi("PERINGATAN: Seluruh data akun \"" + pengguna.getNamaLengkap()
                + "\" akan dihapus permanen, termasuk semua pesanan miliknya. "
                + "Tindakan ini tidak bisa dibatalkan. Lanjut hapus akun?")) {
            return;
        }

        hapusSeluruhDataAkun();
        Dialog.info("Akun Anda beserta seluruh datanya telah dihapus permanen. "
                + "Anda akan kembali ke halaman masuk.");
        kembaliKeLogin();
    }

    private void hapusSeluruhDataAkun() {
        RepositoriXml<Pesanan> repoPesanan = Repositori.pesanan();
        String username = pengguna.getUsername();
        String nama = pengguna.getNamaLengkap();

        List<Pesanan> tersisa = new ArrayList<>();
        for (Pesanan ps : repoPesanan.muatSemua()) {
            if (!ps.milik(username, nama)) {
                tersisa.add(ps);
            }
        }
        repoPesanan.simpanSemua(tersisa);

        Repositori.pengguna().hapus(pengguna.getId());
        Sesi.keluar();
    }

    private void kembaliKeLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"));
            Parent akarLogin = loader.load();
            Stage panggung = (Stage) akar.getScene().getWindow();
            panggung.setScene(new Scene(akarLogin));
            panggung.setTitle("SIUKT - Masuk");
            panggung.centerOnScreen();
        } catch (IOException e) {
            Dialog.galat("Gagal kembali ke halaman login: " + e.getMessage());
        }
    }
}
