module se233.project1 {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.fxml;
    requires ffmpeg;
    requires org.slf4j;

    opens se233.audioconverter to javafx.fxml;
    opens se233.audioconverter.controller to javafx.fxml;
    opens se233.audioconverter.view to javafx.fxml;
    opens se233.audioconverter.model to javafx.fxml;

    exports se233.audioconverter;
}


