package model;

public final class Sesi {

    private static Pengguna penggunaAktif;

    private static Keranjang keranjang = new Keranjang();

    private Sesi() {
    }

    public static Pengguna pengguna() {
        return penggunaAktif;
    }

    public static void masuk(Pengguna pengguna) {
        penggunaAktif = pengguna;
        keranjang = new Keranjang();
    }

    public static void keluar() {
        penggunaAktif = null;
        keranjang = new Keranjang();
    }

    public static Keranjang keranjang() {
        return keranjang;
    }

    public static String namaPelangganAktif() {
        return penggunaAktif == null ? "" : penggunaAktif.getNamaLengkap();
    }

    public static String usernameAktif() {
        return penggunaAktif == null ? "" : penggunaAktif.getUsername();
    }
}
