package controller;

import java.text.NumberFormat;
import java.util.Locale;

public final class Format {

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    private Format() {
    }

    public static String rupiah(double nilai) {

        return RUPIAH.format(nilai);
    }
}
