package model;

import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

@XStreamAlias("pesanan-list")
public class DaftarPesanan implements Wadah<Pesanan> {

    @XStreamImplicit
    private List<Pesanan> daftarPesanan = new ArrayList<>();

    @Override
    public List<Pesanan> getIsi() {
        return daftarPesanan;
    }

    @Override
    public void setIsi(List<Pesanan> isi) {
        this.daftarPesanan = isi;
    }
}
