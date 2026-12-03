module org.example.mangaverse {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.mangaverse to javafx.fxml;
    opens org.example.mangaverse.controller to javafx.fxml;
    opens org.example.mangaverse.modelo to javafx.base;

    exports org.example.mangaverse;
    exports org.example.mangaverse.controller;
    exports org.example.mangaverse.modelo;
}