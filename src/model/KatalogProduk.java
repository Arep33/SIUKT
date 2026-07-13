package model;

import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

@XStreamAlias("katalog")
public class KatalogProduk implements Wadah<Produk> {

    @XStreamImplicit
    private List<Produk> daftarProduk = new ArrayList<>();

    @Override
    public List<Produk> getIsi() {
        return daftarProduk;
    }

    @Override
    public void setIsi(List<Produk> isi) {
        this.daftarProduk = isi;
    }
}
