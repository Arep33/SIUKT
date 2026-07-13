package model;

public class Pesanan implements PunyaId {

    private int idPesanan;
    private String namaPelanggan;
    private String usernamePelanggan;
    private String namaProduk;
    private int jumlah;
    private double hargaSatuan;
    private String metodePembayaran;
    private String tanggalPesan;
    private StatusPesanan status;
    private JenisPesanan jenis;
    private String catatanKustom;
    private StatusBayar statusBayar;
    private String alamat;
    private String nomorTelepon;
    private String buktiPembayaran;

    private StatusPesanan statusSebelumRefund;

    private String kodeGrup;

    public Pesanan() {
    }

    public Pesanan(int idPesanan, String namaPelanggan, String namaProduk, int jumlah,
                   double hargaSatuan, String metodePembayaran, String tanggalPesan,
                   StatusPesanan status) {
        this.idPesanan = idPesanan;
        this.namaPelanggan = namaPelanggan;
        this.namaProduk = namaProduk;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.metodePembayaran = metodePembayaran;
        this.tanggalPesan = tanggalPesan;
        this.status = status;
    }

    @Override
    public int getId() {
        return idPesanan;
    }

    @Override
    public void setId(int id) {
        this.idPesanan = id;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getUsernamePelanggan() {
        return usernamePelanggan == null ? "" : usernamePelanggan;
    }

    public void setUsernamePelanggan(String usernamePelanggan) {
        this.usernamePelanggan = usernamePelanggan;
    }

    public boolean milik(String username, String namaTampilan) {
        String u = getUsernamePelanggan();
        if (!u.isEmpty()) {
            return username != null && u.equalsIgnoreCase(username.trim());
        }
        return namaPelanggan != null && namaTampilan != null
                && namaPelanggan.equalsIgnoreCase(namaTampilan.trim());
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public String getMetodePembayaran() {
        return metodePembayaran == null ? "" : metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getTanggalPesan() {
        return tanggalPesan;
    }

    public void setTanggalPesan(String tanggalPesan) {
        this.tanggalPesan = tanggalPesan;
    }

    public StatusPesanan getStatus() {
        return status == null ? StatusPesanan.MENUNGGU_KONFIRMASI : status;
    }

    public void setStatus(StatusPesanan status) {
        this.status = status;
    }

    public JenisPesanan getJenis() {
        return jenis == null ? JenisPesanan.REGULER : jenis;
    }

    public void setJenis(JenisPesanan jenis) {
        this.jenis = jenis;
    }

    public String getCatatanKustom() {
        return catatanKustom == null ? "" : catatanKustom;
    }

    public void setCatatanKustom(String catatanKustom) {
        this.catatanKustom = catatanKustom;
    }

    public StatusBayar getStatusBayar() {
        return statusBayar == null ? StatusBayar.BELUM_BAYAR : statusBayar;
    }

    public void setStatusBayar(StatusBayar statusBayar) {
        this.statusBayar = statusBayar;
    }

    public String getAlamat() {
        return alamat == null ? "" : alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNomorTelepon() {
        return nomorTelepon == null ? "" : nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        this.nomorTelepon = nomorTelepon;
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran == null ? "" : buktiPembayaran;
    }

    public void setBuktiPembayaran(String buktiPembayaran) {
        this.buktiPembayaran = buktiPembayaran;
    }

    public StatusPesanan getStatusSebelumRefund() {
        return statusSebelumRefund;
    }

    public void setStatusSebelumRefund(StatusPesanan statusSebelumRefund) {
        this.statusSebelumRefund = statusSebelumRefund;
    }

    public String getKodeGrup() {
        if (kodeGrup == null || kodeGrup.trim().isEmpty()) {
            return "P" + idPesanan;
        }
        return kodeGrup;
    }

    public void setKodeGrup(String kodeGrup) {
        this.kodeGrup = kodeGrup;
    }

    public boolean adaBuktiPembayaran() {
        return !getBuktiPembayaran().trim().isEmpty();
    }

    public boolean belumDibayar() {
        StatusBayar sb = getStatusBayar();
        return sb == StatusBayar.BELUM_BAYAR || sb == StatusBayar.DITOLAK;
    }

    public boolean isKustom() {
        return getJenis() == JenisPesanan.KUSTOM;
    }

    public double getTotalHarga() {
        return jumlah * hargaSatuan;
    }

    public int getTahun() {
        try {
            return Integer.parseInt(getTanggalPesan().substring(0, 4));
        } catch (Exception e) {
            return 0;
        }
    }

    public int getBulan() {
        try {
            return Integer.parseInt(getTanggalPesan().substring(5, 7));
        } catch (Exception e) {
            return 0;
        }
    }
}
