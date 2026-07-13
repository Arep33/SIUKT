package model;

public class Pengguna implements PunyaId {

    private int idPengguna;
    private String username;
    private String password;
    private String namaLengkap;
    private Peran peran;

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String username, String password,
                    String namaLengkap, Peran peran) {

        this.idPengguna = idPengguna;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.peran = peran;
    }

    @Override
    public int getId() {
        return idPengguna;
    }

    @Override
    public void setId(int id) {
        this.idPengguna = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNamaLengkap() {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            return username;
        }
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public Peran getPeran() {
        return peran == null ? Peran.PELANGGAN : peran;
    }

    public void setPeran(Peran peran) {
        this.peran = peran;
    }

    public boolean cocok(String username, String password) {

        if (this.username == null || this.password == null) {
            return false;
        }

        return this.username.equalsIgnoreCase(username == null ? "" : username.trim())
                && this.password.equals(password);
    }
}
