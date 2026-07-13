package model;

import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

@XStreamAlias("pengguna-list")
public class DaftarPengguna implements Wadah<Pengguna> {

    @XStreamImplicit
    private List<Pengguna> daftarPengguna = new ArrayList<>();

    @Override
    public List<Pengguna> getIsi() {
        return daftarPengguna;
    }

    @Override
    public void setIsi(List<Pengguna> isi) {
        this.daftarPengguna = isi;
    }
}
