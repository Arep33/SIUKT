package model;

import java.util.List;

public interface Wadah<T> {

    List<T> getIsi();

    void setIsi(List<T> isi);
}
