module se.william.firstgameturnbasedcard {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.desktop;

    opens se.william.firstgameturnbasedcard to javafx.fxml;
    opens se.william.firstgameturnbasedcard.ui to javafx.graphics, javafx.fxml;
    exports se.william.firstgameturnbasedcard;
    exports se.william.firstgameturnbasedcard.ui;
    exports se.william.firstgameturnbasedcard.model;
    opens se.william.firstgameturnbasedcard.model to javafx.fxml, javafx.graphics;
}
