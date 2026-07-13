package controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import model.BahanBaku;
import model.Pesanan;
import model.Produk;
import model.Repositori;
import model.StatusPesanan;
import model.StatusStok;

public class DashboardController implements Initializable {

    private static final String[] NAMA_BULAN = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private static final String WARNA_AMAN = "#2e7d32";
    private static final String WARNA_MENIPIS = "#f9a825";
    private static final String WARNA_HABIS = "#c62828";
    private static final String WARNA_PRODUK = "#6d4c41";

    @FXML
    private Label kartuProduk;
    @FXML
    private Label kartuPesananBerjalan;
    @FXML
    private Label kartuBahanMenipis;
    @FXML
    private Label kartuPendapatan;

    @FXML
    private BarChart<String, Number> grafikStok;
    @FXML
    private BarChart<String, Number> grafikStokProduk;
    @FXML
    private LineChart<String, Number> grafikPenjualan;
    @FXML
    private PieChart grafikPesanan;
    @FXML
    private BarChart<Number, String> grafikTerlaris;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        List<Produk> daftarProduk = Repositori.produk().muatSemua();
        List<BahanBaku> daftarBahan = Repositori.bahan().muatSemua();
        List<Pesanan> daftarPesanan = Repositori.pesanan().muatSemua();

        int tahunIni = LocalDate.now().getYear();

        isiKartu(daftarProduk, daftarBahan, daftarPesanan);
        isiGrafikStokBahan(daftarBahan);
        isiGrafikStokProduk(daftarProduk);
        isiGrafikPenjualan(daftarPesanan, tahunIni);
        isiGrafikPesanan(daftarPesanan, tahunIni);
        isiGrafikTerlaris(daftarPesanan, tahunIni);
    }

    private void isiKartu(List<Produk> produk, List<BahanBaku> bahan, List<Pesanan> pesanan) {

        kartuProduk.setText(String.valueOf(produk.size()));

        int berjalan = 0;
        for (Pesanan p : pesanan) {
            if (p.getStatus() != StatusPesanan.SELESAI && p.getStatus() != StatusPesanan.DIBATALKAN) {
                berjalan++;
            }
        }
        kartuPesananBerjalan.setText(String.valueOf(berjalan));

        int menipis = 0;
        for (BahanBaku b : bahan) {
            if (b.getStatusStok() != StatusStok.AMAN) {
                menipis++;
            }
        }
        kartuBahanMenipis.setText(String.valueOf(menipis));

        double pendapatan = 0;
        for (Pesanan p : pesanan) {
            if (p.getStatus() == StatusPesanan.SELESAI) {
                pendapatan += p.getTotalHarga();
            }
        }
        kartuPendapatan.setText(Format.rupiah(pendapatan));
    }

    private void isiGrafikStokBahan(List<BahanBaku> bahan) {

        List<BahanBaku> urut = new ArrayList<>(bahan);
        urut.sort((a, b) -> Integer.compare(a.getJumlahTersisa(), b.getJumlahTersisa()));

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Bahan Baku");
        grafikStok.getData().clear();
        grafikStok.getData().add(seri);

        for (BahanBaku b : urut) {

            String nama = b.getJenisBahan()
                    + (b.getSatuan() == null ? "" : " (" + b.getSatuan() + ")");

            XYChart.Data<String, Number> data = new XYChart.Data<>(nama, b.getJumlahTersisa());
            seri.getData().add(data);
            warnaiBatang(data, warnaStatus(b.getStatusStok()));
        }

        grafikStok.setLegendVisible(false);
    }

    private void isiGrafikStokProduk(List<Produk> produk) {
        List<Produk> urut = new ArrayList<>(produk);
        urut.sort((a, b) -> Integer.compare(a.getStok(), b.getStok()));

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Produk");
        grafikStokProduk.getData().clear();
        grafikStokProduk.getData().add(seri);

        for (Produk p : urut) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(p.getNamaProduk(), p.getStok());
            seri.getData().add(data);

            warnaiBatang(data, p.getStok() <= 0 ? WARNA_HABIS : WARNA_PRODUK);
        }
        grafikStokProduk.setLegendVisible(false);
    }

    private void isiGrafikPenjualan(List<Pesanan> pesanan, int tahun) {

        int[] perBulan = new int[12];
        for (Pesanan p : pesanan) {

            if (p.getStatus() == StatusPesanan.SELESAI && p.getTahun() == tahun) {
                int bulan = p.getBulan();

                if (bulan >= 1 && bulan <= 12) {

                    perBulan[bulan - 1] += p.getJumlah();
                }
            }
        }

        XYChart.Series<String, Number> seri = new XYChart.Series<>();
        seri.setName("Produk selesai " + tahun);

        for (int i = 0; i < 12; i++) {
            seri.getData().add(new XYChart.Data<>(NAMA_BULAN[i], perBulan[i]));
        }
        grafikPenjualan.getData().clear();
        grafikPenjualan.getData().add(seri);
        grafikPenjualan.setLegendVisible(false);
    }

    private void isiGrafikPesanan(List<Pesanan> pesanan, int tahun) {
        int berhasil = 0;
        int gagal = 0;
        for (Pesanan p : pesanan) {

            if (p.getTahun() != tahun) {
                continue;
            }
            if (p.getStatus() == StatusPesanan.SELESAI) {
                berhasil++;
            } else if (p.getStatus() == StatusPesanan.DIBATALKAN) {
                gagal++;
            }

        }

        grafikPesanan.getData().clear();
        int tuntas = berhasil + gagal;

        if (tuntas == 0) {

            grafikPesanan.setTitle("Belum ada pesanan tuntas");
            return;
        }

        long persenBerhasil = Math.round(berhasil * 100.0 / tuntas);
        grafikPesanan.setTitle("Berhasil terjual " + persenBerhasil + "% dari " + tuntas + " pesanan tuntas");

        PieChart.Data irisanBerhasil = new PieChart.Data("Berhasil (" + berhasil + ")", berhasil);
        PieChart.Data irisanGagal = new PieChart.Data("Gagal / batal (" + gagal + ")", gagal);
        grafikPesanan.getData().add(irisanBerhasil);
        grafikPesanan.getData().add(irisanGagal);
        warnaiPie(irisanBerhasil, WARNA_AMAN);
        warnaiPie(irisanGagal, WARNA_HABIS);
    }

    private void warnaiPie(PieChart.Data data, String warnaHex) {
        Node node = data.getNode();
        if (node != null) {

            node.setStyle("-fx-pie-color: " + warnaHex + ";");
        } else {

            data.nodeProperty().addListener((obs, lama, baru) -> {
                if (baru != null) {
                    baru.setStyle("-fx-pie-color: " + warnaHex + ";");
                }
            });
        }
    }

    private void isiGrafikTerlaris(List<Pesanan> pesanan, int tahun) {

        Map<String, Integer> perProduk = new LinkedHashMap<>();
        for (Pesanan p : pesanan) {
            if (p.getStatus() == StatusPesanan.SELESAI && p.getTahun() == tahun) {

                String nama = p.getNamaProduk();
                Integer totalSebelumnya = perProduk.get(nama);
                if (totalSebelumnya == null) {
                    totalSebelumnya = 0;
                }
                perProduk.put(nama, totalSebelumnya + p.getJumlah());
            }
        }

        List<Map.Entry<String, Integer>> urut = new ArrayList<>(perProduk.entrySet());
        urut.sort((a, b) -> Integer.compare(a.getValue(), b.getValue()));

        XYChart.Series<Number, String> seri = new XYChart.Series<>();
        seri.setName("Produk terjual " + tahun);
        for (Map.Entry<String, Integer> baris : urut) {
            seri.getData().add(new XYChart.Data<>(baris.getValue(), baris.getKey()));
        }

        grafikTerlaris.getData().clear();
        grafikTerlaris.getData().add(seri);
        grafikTerlaris.setLegendVisible(false);
    }

    private String warnaStatus(StatusStok status) {
        switch (status) {
            case HABIS:
                return WARNA_HABIS;
            case MENIPIS:
                return WARNA_MENIPIS;
            default:
                return WARNA_AMAN;
        }
    }

    private void warnaiBatang(XYChart.Data<?, ?> data, String warnaHex) {
        Node node = data.getNode();
        if (node != null) {
            node.setStyle("-fx-bar-fill: " + warnaHex + ";");
        } else {
            data.nodeProperty().addListener((obs, lama, baru) -> {
                if (baru != null) {
                    baru.setStyle("-fx-bar-fill: " + warnaHex + ";");
                }
            });
        }
    }
}
