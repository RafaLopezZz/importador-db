package com.lc.importador;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Aplicación principal JavaFX para el importador de Excel a Base de Datos
 * 
 * @author Alberto
 * @version 1.0.0
 */
public class MainApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Iniciando ImportadorDB JavaFX Application");
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            
            // Aplicar estilos
            scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
            
            primaryStage.setTitle("ImportadorDB - Excel to Database Importer");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            
            // Agregar icono si existe
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icons/app-icon.png")));
            } catch (Exception e) {
                logger.warn("No se pudo cargar el icono de la aplicación");
            }
            
            primaryStage.show();
            logger.info("Aplicación iniciada correctamente");
            
        } catch (IOException e) {
            logger.error("Error al iniciar la aplicación", e);
            System.exit(1);
        }
    }
    
    @Override
    public void stop() {
        logger.info("Cerrando aplicación");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
