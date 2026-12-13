module cl.duoc.brumaaustral {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.brumaaustral to javafx.fxml;
    exports cl.duoc.brumaaustral;
}