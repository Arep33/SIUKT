package controller;

import java.io.File;
import java.net.URL;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public final class FotoUtil {

    private FotoUtil() {
    }

    public static Image muat(String path, double lebar) {
        if (path == null || path.trim().isEmpty()) {

            return null;
        }

        try {

            File f = new File(path.trim());
            if (f.exists()) {

                return new Image(f.toURI().toString(), lebar, 0, true, true);
            }

            URL sumber = FotoUtil.class.getResource("/" + path.trim());
            if (sumber != null) {
                return new Image(sumber.toExternalForm(), lebar, 0, true, true);
            }
        } catch (Exception e) {

        }
        return null;
    }

    public static StackPane bingkai(String path, String namaUntukInisial, double lebar, double tinggi) {

        StackPane sp = new StackPane();
        sp.setPrefSize(lebar, tinggi);
        sp.setMinSize(lebar, tinggi);
        sp.setMaxSize(lebar, tinggi);

        Image img = muat(path, lebar);

        if (img != null && !img.isError()) {

            ImageView iv = new ImageView(img);
            iv.setFitWidth(lebar);
            iv.setFitHeight(tinggi);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            sp.getChildren().add(iv);
            sp.getStyleClass().add("bingkai-foto");
        } else {

            String nama = namaUntukInisial == null ? "" : namaUntukInisial.trim();

            Label huruf = new Label(nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase());

            huruf.getStyleClass().add(lebar <= 60 ? "placeholder-inisial-kecil" : "placeholder-inisial");
            sp.getChildren().add(huruf);
            sp.getStyleClass().add("placeholder-foto");
        }
        return sp;
    }

    public static StackPane miniatur(String path, String namaUntukInisial, double sisi) {
        return bingkai(path, namaUntukInisial, sisi, sisi);
    }

    public static <T> void kolomFoto(TableColumn<T, T> kolom, Function<T, String> path, Function<T, String> nama) {

        kolom.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));

        kolom.setCellFactory(col -> new TableCell<T, T>() {

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {

                    setGraphic(miniatur(path.apply(item), nama.apply(item), 32));
                }
            }
        });
    }
}
