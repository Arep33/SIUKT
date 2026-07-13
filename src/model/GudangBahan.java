package model;

import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

@XStreamAlias("gudang")
public class GudangBahan implements Wadah<BahanBaku> {

    @XStreamImplicit
    private List<BahanBaku> daftarBahan = new ArrayList<>();

    @Override
    public List<BahanBaku> getIsi() {
        return daftarBahan;
    }

    @Override
    public void setIsi(List<BahanBaku> isi) {
        this.daftarBahan = isi;
    }
}
