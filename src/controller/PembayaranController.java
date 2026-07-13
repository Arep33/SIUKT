package controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Pesanan;
import model.Repositori;
import model.RepositoriXml;
import model.StatusBayar;

public class PembayaranController {

    private final RepositoriXml<Pesanan> repo = Repositori.pesanan();

    private List<Pesanan> grup = new ArrayList<>();

    @FXML private VBox paneForm;
    @FXML private TextField tfNama;
    @FXML private TextArea taAlamat;
    @FXML private TextField tfTelepon;
    @FXML private ComboBox<String> cbMetode;
    @FXML private Label lblProduk;
    @FXML private Label lblJumlah;
    @FXML private Label lblHarga;
    @FXML private Label lblTotal;

    @FXML private VBox paneBayar;
    @FXML private Label lblTotalBayar;
    @FXML private Label lblInstruksi;
    @FXML private Label lblFileBukti;
    @FXML private ImageView imgPratinjau;
    @FXML private ImageView imgQris;

    private static final String PATH_QRIS = "aset/qris.png";

    @FXML
    private void initialize() {
        cbMetode.setItems(FXCollections.observableArrayList(
                "Transfer Bank", "QRIS", "E-Wallet", "Tunai"));
    }

    public void siapkan(Pesanan p) {
        siapkanGrup(Collections.singletonList(p));
    }

    public void siapkanGrup(List<Pesanan> items) {
        this.grup = new ArrayList<>(items);
        Pesanan wakil = grup.get(0);

        tfNama.setText(wakil.getNamaPelanggan());
        taAlamat.setText(wakil.getAlamat());
        tfTelepon.setText(wakil.getNomorTelepon());

        cbMetode.setValue(wakil.getMetodePembayaran().isEmpty()
                ? "Transfer Bank" : wakil.getMetodePembayaran());

        lblProduk.setText(ringkasProduk());
        lblJumlah.setText(String.valueOf(totalKuantitas()) + " pcs (" + grup.size() + " produk)");
        lblHarga.setText("-");
        lblTotal.setText(Format.rupiah(totalHarga()));

        tampilkanForm();
    }

    private Pesanan wakil() {
        return grup.get(0);
    }

    private double totalHarga() {
        double t = 0;
        for (Pesanan p : grup) {
            t += p.getTotalHarga();
        }
        return t;
    }

    private int totalKuantitas() {
        int t = 0;
        for (Pesanan p : grup) {
            t += p.getJumlah();
        }
        return t;
    }

    private String ringkasProduk() {
        StringBuilder sb = new StringBuilder();
        for (Pesanan p : grup) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(p.getNamaProduk()).append(" x").append(p.getJumlah());
        }
        return sb.toString();
    }

    private void tampilkanForm() {
        paneForm.setVisible(true);
        paneForm.setManaged(true);
        paneBayar.setVisible(false);
        paneBayar.setManaged(false);
    }

    private void tampilkanBayar() {
        paneForm.setVisible(false);
        paneForm.setManaged(false);
        paneBayar.setVisible(true);
        paneBayar.setManaged(true);
    }

    @FXML
    private void bayarSekarang() {
        String nama = tfNama.getText() == null ? "" : tfNama.getText().trim();
        String alamat = taAlamat.getText() == null ? "" : taAlamat.getText().trim();
        String telp = tfTelepon.getText() == null ? "" : tfTelepon.getText().trim();
        String metode = cbMetode.getValue();

        if (nama.isEmpty()) {
            Dialog.peringatan("Nama penerima wajib diisi.");
            return;
        }
        if (alamat.isEmpty()) {
            Dialog.peringatan("Alamat pengiriman wajib diisi.");
            return;
        }
        if (telp.isEmpty()) {
            Dialog.peringatan("Nomor telepon wajib diisi agar bisa dihubungi.");
            return;
        }
        if (metode == null || metode.isEmpty()) {
            Dialog.peringatan("Silakan pilih metode pembayaran.");
            return;
        }

        for (Pesanan p : grup) {
            p.setNamaPelanggan(nama);
            p.setAlamat(alamat);
            p.setNomorTelepon(telp);
            p.setMetodePembayaran(metode);
            repo.perbarui(p);
        }

        siapkanInstruksi(metode);
        tampilkanBayar();
    }

    private void siapkanInstruksi(String metode) {
        String total = Format.rupiah(totalHarga());
        lblTotalBayar.setText("Total yang harus dibayar: " + total);
        String teks;

        switch (metode) {
            case "Transfer Bank":
                teks = "Transfer sejumlah " + total + " ke rekening:\n"
                        + "BCA  1234567890 \n\n"
                        + "Setelah transfer, unggah foto/struk bukti transfer di bawah ini, "
                        + "lalu tekan \"Selesaikan Pembayaran\".";
                break;
            case "QRIS":
                teks = "Scan kode QRIS toko lalu bayar sejumlah " + total + ".\n\n"
                        + "Simpan tangkapan layar bukti pembayaran QRIS, unggah di bawah ini, "
                        + "lalu tekan \"Selesaikan Pembayaran\".";
                break;
            case "E-Wallet":
                teks = "Kirim " + total + " ke OVO/DANA/GoPay:\n"
                        + "0812-3456-7890\n\n"
                        + "Unggah tangkapan layar bukti transfernya, lalu tekan \"Selesaikan Pembayaran\".";
                break;
            case "Tunai":
                teks = "Metode Tunai: bayar " + total + " langsung di toko.\n\n"
                        + "Unggah bukti pembayaran bila ada (opsional untuk Tunai), "
                        + "lalu tekan \"Selesaikan Pembayaran\" agar pesanan diteruskan ke staf.";
                break;
            default:
                teks = "";
        }
        lblInstruksi.setText(teks);

        boolean isTunai = "TUNAI".equals(metode);

        boolean isQris = "QRIS".equals(metode);
        imgQris.setVisible(isQris);
        imgQris.setManaged(isQris);
        imgQris.setImage(isQris ? FotoUtil.muat(PATH_QRIS, 200) : null);

        if (wakil().adaBuktiPembayaran()) {
            lblFileBukti.setText("Bukti: " + new File(wakil().getBuktiPembayaran()).getName());
            muatPratinjau(wakil().getBuktiPembayaran());
        } else {
            lblFileBukti.setText("Belum ada bukti diunggah.");
            imgPratinjau.setImage(null);
        }
    }

    private boolean butuhBukti() {
        String m = cbMetode.getValue();
        return !"Tunai".equals(m);
    }

    @FXML
    private void unggahBukti() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Bukti Pembayaran");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File dipilih = chooser.showOpenDialog(paneBayar.getScene().getWindow());

        if (dipilih == null) {
            return;
        }
        try {

            File folder = new File("bukti");
            if (!folder.exists()) {
                folder.mkdirs();
            }

            String namaFile = wakil().getKodeGrup() + "_" + dipilih.getName();
            Path tujuan = new File(folder, namaFile).toPath();
            Files.copy(dipilih.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            String pathSimpan = "bukti/" + namaFile;

            for (Pesanan p : grup) {
                p.setBuktiPembayaran(pathSimpan);
                repo.perbarui(p);
            }
            lblFileBukti.setText("Bukti: " + namaFile);
            muatPratinjau(pathSimpan);
        } catch (Exception e) {
            Dialog.galat("Gagal menyalin file bukti: " + e.getMessage());
        }
    }

    private void muatPratinjau(String path) {
        try {
            File f = new File(path);
            if (f.exists()) {
                imgPratinjau.setImage(new Image(f.toURI().toString(), 220, 0, true, true));
            }
        } catch (Exception e) {

            imgPratinjau.setImage(null);
        }
    }

    @FXML
    private void selesaikan() {

        if (butuhBukti() && !wakil().adaBuktiPembayaran()) {
            Dialog.peringatan("Untuk metode " + cbMetode.getValue()
                    + ", Anda harus mengunggah bukti pembayaran dulu sebelum menyelesaikannya.");
            return;
        }

        if (!Dialog.konfirmasi("Selesaikan pembayaran " + grup.size() + " produk"
                + " sebesar " + Format.rupiah(totalHarga()))) {
            return;
        }

        for (Pesanan p : grup) {
            p.setStatusBayar(StatusBayar.MENUNGGU_VERIFIKASI);
            repo.perbarui(p);
        }
        Dialog.info("Terima kasih. Pesanan Anda sudah dibuat "
      );
        tutup();
    }

    @FXML
    private void kembali() {
        tampilkanForm();
    }

    @FXML
    private void nantiSaja() {
        Dialog.info("Pembayaran ditunda. Pesanan tetap tersimpan di Riwayat Pesanan Saya ");
        tutup();
    }

    @FXML
    private void batal() {
        tutup();
    }

    private void tutup() {
        Stage panggung = (Stage) paneForm.getScene().getWindow();
        panggung.close();
    }
}
