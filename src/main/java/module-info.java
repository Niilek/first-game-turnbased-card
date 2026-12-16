module se.william.firstgameturnbasedcard {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;
    requires javafx.media;
    requires java.desktop;


    opens se.william.firstgameturnbasedcard to javafx.fxml;
    exports se.william.firstgameturnbasedcard;
}