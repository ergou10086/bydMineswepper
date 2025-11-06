module hbnu.project.ergoutreeminesweeper {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.prefs;

    opens hbnu.project.ergoutreeminesweeper to javafx.fxml;
    exports hbnu.project.ergoutreeminesweeper;
    exports hbnu.project.ergoutreeminesweeper.network;
    exports hbnu.project.ergoutreeminesweeper.view;
}