module se.william.firstgameturnbasedcard {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;


    opens se.william.firstgameturnbasedcard to javafx.fxml;
    exports se.william.firstgameturnbasedcard;
}