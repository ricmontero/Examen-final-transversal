module cl.duoc.brumaaustral {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.brumaaustral to javafx.fxml;
    exports cl.duoc.brumaaustral;
}