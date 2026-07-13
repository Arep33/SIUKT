package model;

public class BahanBaku implements PunyaId {

    public static final int AMBANG_BATAS = 10;

    private int idBahan;
    private String jenisBahan;
    private int jumlahTersisa;
    private String satuan;
    private String pathFoto;

    public BahanBaku() {
    }

    public BahanBaku(int idBahan, String jenisBahan, int jumlahTersisa, String satuan) {
        this(idBahan, jenisBahan, jumlahTersisa, satuan, "");
    }

    public BahanBaku(int idBahan, String jenisBahan, int jumlahTersisa, String satuan, String pathFoto) {
        this.idBahan = idBahan;
        this.jenisBahan = jenisBahan;
        this.jumlahTersisa = jumlahTersisa;
        this.satuan = satuan;
        this.pathFoto = pathFoto;
    }

    @Override
    public int getId() {
        return idBahan;
    }

    @Override
    public void setId(int id) {
        this.idBahan = id;
    }

    public String getJenisBahan() {
        return jenisBahan;
    }

    public void setJenisBahan(String jenisBahan) {
        this.jenisBahan = jenisBahan;
    }

    public int getJumlahTersisa() {
        return jumlahTersisa;
    }

    public void setJumlahTersisa(int jumlahTersisa) {
        this.jumlahTersisa = jumlahTersisa;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public String getPathFoto() {
        return pathFoto == null ? "" : pathFoto;
    }

    public void setPathFoto(String pathFoto) {
        this.pathFoto = pathFoto;
    }

    public boolean tersedia() {
        return jumlahTersisa > 0;
    }

    public StatusStok getStatusStok() {
        if (jumlahTersisa <= 0) {
            return StatusStok.HABIS;
        }
        if (jumlahTersisa < AMBANG_BATAS) {
            return StatusStok.MENIPIS;
        }
        return StatusStok.AMAN;
    }
}
