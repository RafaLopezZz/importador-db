package com.lc.importador.controller;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lc.importador.model.ColumnMapping;
import com.lc.importador.model.DatabaseConfig;
import com.lc.importador.model.DatabaseEngine;
import com.lc.importador.model.ExcelSheet;
import com.lc.importador.model.ImportOptions;
import com.lc.importador.model.ImportResult;
import com.lc.importador.model.SqlDataType;
import com.lc.importador.service.DatabaseConnectionService;
import com.lc.importador.service.ExcelReaderService;
import com.lc.importador.service.ImportService;
import com.lc.importador.service.ReportService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Controlador principal de la interfaz JavaFX
 */
public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    
    // Servicios
    private final ExcelReaderService excelReaderService = new ExcelReaderService();
    private final DatabaseConnectionService dbConnectionService = new DatabaseConnectionService();
    private final ImportService importService = new ImportService(dbConnectionService);
    private final ReportService reportService = new ReportService();
    
    // UI Components - File Selection
    @FXML private TextField filePathTextField;
    @FXML private Button browseButton;
    @FXML private Button loadSheetsButton;
    
    // UI Components - Sheets
    @FXML private TableView<ExcelSheet> sheetsTableView;
    @FXML private TableColumn<ExcelSheet, Boolean> sheetSelectColumn;
    @FXML private TableColumn<ExcelSheet, String> sheetNameColumn;
    @FXML private TableColumn<ExcelSheet, Number> sheetRowsColumn;
    @FXML private TableColumn<ExcelSheet, Number> sheetColumnsColumn;
    @FXML private TableColumn<ExcelSheet, Boolean> sheetHasHeaderColumn;
    @FXML private Button previewButton;
    
    // UI Components - Column Mapping
    @FXML private TableView<ColumnMapping> mappingTableView;
    @FXML private TableColumn<ColumnMapping, Boolean> mappingIncludedColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingExcelColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingSqlColumn;
    @FXML private TableColumn<ColumnMapping, SqlDataType> mappingTypeColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingSampleColumn;
    @FXML private Button inferMappingButton;
    
    // UI Components - Database Config
    @FXML private ComboBox<DatabaseEngine> dbEngineComboBox;
    @FXML private TextField dbHostTextField;
    @FXML private TextField dbPortTextField;
    @FXML private TextField dbNameTextField;
    @FXML private TextField dbUserTextField;
    @FXML private PasswordField dbPasswordField;
    @FXML private Button testConnectionButton;
    @FXML private Label connectionStatusLabel;
    
    // UI Components - Import Options
    @FXML private TextField tableNameTextField;
    @FXML private CheckBox createTableCheckBox;
    @FXML private CheckBox overwriteCheckBox;
    @FXML private CheckBox appendCheckBox;
    @FXML private CheckBox dryRunCheckBox;
    @FXML private CheckBox useTransactionsCheckBox;
    @FXML private Spinner<Integer> batchSizeSpinner;
    @FXML private Button importButton;
    @FXML private Button cancelButton;
    
    // UI Components - Progress
    @FXML private ProgressBar progressBar;
    @FXML private Label progressLabel;
    @FXML private TextArea logTextArea;
    
    private ObservableList<ExcelSheet> sheets = FXCollections.observableArrayList();
    private ObservableList<ColumnMapping> columnMappings = FXCollections.observableArrayList();
    private Task<Void> currentImportTask;
    
    @FXML
    public void initialize() {
        logger.info("Inicializando controlador principal");
        setupSheetsTable();
        setupMappingTable();
        setupDatabaseConfig();
        setupImportOptions();
        setupEventHandlers();
        
        log("ImportadorDB iniciado correctamente");
        log("Seleccione un archivo Excel para comenzar");
    }
    
    private void setupSheetsTable() {
        sheetSelectColumn.setCellValueFactory(cellData -> cellData.getValue().selectedProperty());
        sheetSelectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(sheetSelectColumn));
        
        sheetNameColumn.setCellValueFactory(cellData -> cellData.getValue().sheetNameProperty());
        sheetRowsColumn.setCellValueFactory(cellData -> cellData.getValue().rowCountProperty());
        sheetColumnsColumn.setCellValueFactory(cellData -> cellData.getValue().columnCountProperty());
        
        sheetHasHeaderColumn.setCellValueFactory(cellData -> cellData.getValue().hasHeaderProperty());
        sheetHasHeaderColumn.setCellFactory(CheckBoxTableCell.forTableColumn(sheetHasHeaderColumn));
        
        sheetsTableView.setItems(sheets);
        sheetsTableView.setEditable(true);
    }
    
    private void setupMappingTable() {
        mappingIncludedColumn.setCellValueFactory(cellData -> cellData.getValue().includedProperty());
        mappingIncludedColumn.setCellFactory(CheckBoxTableCell.forTableColumn(mappingIncludedColumn));
        
        mappingExcelColumn.setCellValueFactory(cellData -> cellData.getValue().excelColumnNameProperty());
        
        mappingSqlColumn.setCellValueFactory(cellData -> cellData.getValue().sqlColumnNameProperty());
        mappingSqlColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        mappingSqlColumn.setOnEditCommit(event -> {
            event.getRowValue().setSqlColumnName(event.getNewValue());
        });
        
        mappingTypeColumn.setCellValueFactory(cellData -> cellData.getValue().sqlDataTypeProperty());
        mappingTypeColumn.setCellFactory(ComboBoxTableCell.forTableColumn(SqlDataType.values()));
        mappingTypeColumn.setOnEditCommit(event -> {
            event.getRowValue().setSqlDataType(event.getNewValue());
        });
        
        mappingSampleColumn.setCellValueFactory(cellData -> cellData.getValue().sampleDataProperty());
        
        mappingTableView.setItems(columnMappings);
        mappingTableView.setEditable(true);
    }
    
    private void setupDatabaseConfig() {
        dbEngineComboBox.setItems(FXCollections.observableArrayList(DatabaseEngine.values()));
        dbEngineComboBox.setValue(DatabaseEngine.MYSQL);
        dbEngineComboBox.setOnAction(e -> {
            DatabaseEngine engine = dbEngineComboBox.getValue();
            dbPortTextField.setText(String.valueOf(engine.getDefaultPort()));
        });
        
        dbHostTextField.setText("localhost");
        dbPortTextField.setText("3306");
        dbUserTextField.setText("root");
    }
    
    private void setupImportOptions() {
        createTableCheckBox.setSelected(true);
        useTransactionsCheckBox.setSelected(true);
        
        batchSizeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(100, 10000, 1000, 100));
        
        // Manejar exclusión mutua de overwrite y append
        overwriteCheckBox.setOnAction(e -> {
            if (overwriteCheckBox.isSelected()) {
                appendCheckBox.setSelected(false);
            }
        });
        
        appendCheckBox.setOnAction(e -> {
            if (appendCheckBox.isSelected()) {
                overwriteCheckBox.setSelected(false);
            }
        });
    }
    
    private void setupEventHandlers() {
        browseButton.setOnAction(e -> handleBrowse());
        loadSheetsButton.setOnAction(e -> handleLoadSheets());
        previewButton.setOnAction(e -> handlePreview());
        inferMappingButton.setOnAction(e -> handleInferMapping());
        testConnectionButton.setOnAction(e -> handleTestConnection());
        importButton.setOnAction(e -> handleImport());
        cancelButton.setOnAction(e -> handleCancel());
    }
    
    @FXML
    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo Excel");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Excel Files", "*.xlsx", "*.xls"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File selectedFile = fileChooser.showOpenDialog(getStage());
        if (selectedFile != null) {
            filePathTextField.setText(selectedFile.getAbsolutePath());
            log("Archivo seleccionado: " + selectedFile.getName());
        }
    }
    
    @FXML
    private void handleLoadSheets() {
        String filePath = filePathTextField.getText();
        if (filePath.isEmpty()) {
            showError("Error", "Por favor seleccione un archivo Excel");
            return;
        }
        
        Task<List<ExcelSheet>> task = new Task<>() {
            @Override
            protected List<ExcelSheet> call() throws Exception {
                updateMessage("Leyendo hojas del archivo Excel...");
                return excelReaderService.readSheets(filePath);
            }
        };
        
        task.setOnSucceeded(e -> {
            List<ExcelSheet> loadedSheets = task.getValue();
            sheets.clear();
            sheets.addAll(loadedSheets);
            log("Cargadas " + loadedSheets.size() + " hojas");
            progressLabel.textProperty().unbind();
            progressLabel.setText("Hojas cargadas: " + loadedSheets.size());
        });
        
        task.setOnFailed(e -> {
            progressLabel.textProperty().unbind();
            showError("Error al cargar hojas", task.getException().getMessage());
            log("ERROR: " + task.getException().getMessage());
        });
        
        progressLabel.textProperty().bind(task.messageProperty());
        new Thread(task).start();
    }
    
    @FXML
    private void handlePreview() {
        // Primero intentar con la fila seleccionada en el TableView
        ExcelSheet tableSelected = sheetsTableView.getSelectionModel().getSelectedItem();
        
        // Si no hay fila seleccionada, buscar la primera hoja con checkbox marcado
        final ExcelSheet selectedSheet = tableSelected != null ? tableSelected : 
            sheets.stream()
                .filter(ExcelSheet::isSelected)
                .findFirst()
                .orElse(null);
        
        if (selectedSheet == null) {
            showError("Error", "Por favor seleccione una hoja (marque el checkbox o haga clic en la fila)");
            return;
        }
        
        Task<List<List<String>>> task = new Task<>() {
            @Override
            protected List<List<String>> call() throws Exception {
                updateMessage("Cargando previsualización...");
                return excelReaderService.readPreview(filePathTextField.getText(), 
                    selectedSheet.getSheetIndex(), 20);
            }
        };
        
        task.setOnSucceeded(e -> {
            List<List<String>> preview = task.getValue();
            showPreviewDialog(preview, selectedSheet.getSheetName());
        });
        
        task.setOnFailed(e -> {
            showError("Error al previsualizar", task.getException().getMessage());
        });
        
        new Thread(task).start();
    }
    
    @FXML
    private void handleInferMapping() {
        // Primero intentar con la fila seleccionada en el TableView
        ExcelSheet tableSelected = sheetsTableView.getSelectionModel().getSelectedItem();
        
        // Si no hay fila seleccionada, buscar la primera hoja con checkbox marcado
        final ExcelSheet selectedSheet = tableSelected != null ? tableSelected : 
            sheets.stream()
                .filter(ExcelSheet::isSelected)
                .findFirst()
                .orElse(null);
        
        if (selectedSheet == null) {
            showError("Error", "Por favor seleccione una hoja (marque el checkbox o haga clic en la fila)");
            return;
        }
        
        Task<List<ColumnMapping>> task = new Task<>() {
            @Override
            protected List<ColumnMapping> call() throws Exception {
                updateMessage("Infiriendo mapeo de columnas...");
                return excelReaderService.inferColumnMapping(
                    filePathTextField.getText(),
                    selectedSheet.getSheetIndex(),
                    selectedSheet.isHasHeader(),
                    200
                );
            }
        };
        
        task.setOnSucceeded(e -> {
            List<ColumnMapping> mappings = task.getValue();
            columnMappings.clear();
            columnMappings.addAll(mappings);
            
            // Sugerir nombre de tabla
            if (tableNameTextField.getText().isEmpty()) {
                String suggestedName = selectedSheet.getSheetName()
                    .replaceAll("[^a-zA-Z0-9_]", "_")
                    .toLowerCase();
                tableNameTextField.setText(suggestedName);
            }
            
            log("Mapeo inferido: " + mappings.size() + " columnas");
            progressLabel.textProperty().unbind();
            progressLabel.setText("Columnas mapeadas: " + mappings.size());
        });
        
        task.setOnFailed(e -> {
            progressLabel.textProperty().unbind();
            showError("Error al inferir mapeo", task.getException().getMessage());
            log("ERROR: " + task.getException().getMessage());
        });
        
        progressLabel.textProperty().bind(task.messageProperty());
        new Thread(task).start();
    }
    
    @FXML
    private void handleTestConnection() {
        DatabaseConfig config = buildDatabaseConfig();
        
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                updateMessage("Probando conexión...");
                return dbConnectionService.testConnection(config);
            }
        };
        
        task.setOnSucceeded(e -> {
            boolean success = task.getValue();
            if (success) {
                connectionStatusLabel.setText("Conexión exitosa");
                connectionStatusLabel.setStyle("-fx-text-fill: green;");
                log("Conexión a base de datos exitosa");
            } else {
                connectionStatusLabel.setText("Conexión fallida");
                connectionStatusLabel.setStyle("-fx-text-fill: red;");
                log("ERROR: No se pudo conectar a la base de datos");
            }
        });
        
        task.setOnFailed(e -> {
            connectionStatusLabel.setText("Error");
            connectionStatusLabel.setStyle("-fx-text-fill: red;");
            log("ERROR: " + task.getException().getMessage());
        });
        
        new Thread(task).start();
    }
    
    @FXML
    private void handleImport() {
        // Validaciones
        if (filePathTextField.getText().isEmpty()) {
            showError("Error", "Seleccione un archivo Excel");
            return;
        }
        
        if (columnMappings.isEmpty()) {
            showError("Error", "Infiera el mapeo de columnas primero");
            return;
        }
        
        if (tableNameTextField.getText().isEmpty()) {
            showError("Error", "Ingrese un nombre de tabla");
            return;
        }
        
        List<ExcelSheet> selectedSheets = sheets.stream()
            .filter(ExcelSheet::isSelected)
            .toList();
        
        if (selectedSheets.isEmpty()) {
            showError("Error", "Seleccione al menos una hoja para importar");
            return;
        }
        
        // Confirmar
        boolean confirmed = showConfirmation("Confirmar importación", 
            "¿Importar " + selectedSheets.size() + " hoja(s) a la tabla '" + 
            tableNameTextField.getText() + "'?");
        
        if (!confirmed) return;
        
        // Iniciar importación
        startImport(selectedSheets);
    }
    
    private void startImport(List<ExcelSheet> selectedSheets) {
        DatabaseConfig dbConfig = buildDatabaseConfig();
        ImportOptions options = buildImportOptions();
        String tableName = tableNameTextField.getText();
        
        currentImportTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                updateMessage("Inicializando conexión...");
                dbConnectionService.initializePool(dbConfig);
                
                for (int i = 0; i < selectedSheets.size(); i++) {
                    ExcelSheet sheet = selectedSheets.get(i);
                    updateMessage("Importando hoja: " + sheet.getSheetName());
                    updateProgress(i, selectedSheets.size());
                    
                    ImportResult result = importService.importSheet(
                        filePathTextField.getText(),
                        sheet,
                        columnMappings,
                        tableName,
                        options
                    );
                    
                    Platform.runLater(() -> {
                        log("Hoja '" + sheet.getSheetName() + "': " + result);
                        if (result.isSuccess()) {
                            log(result.getRowsInserted() + " filas insertadas");
                        } else {
                            log("Error en la importación");
                            result.getErrors().forEach(err -> log("    - " + err));
                        }
                    });
                    
                    // Ofrecer guardar reporte
                    if (i == selectedSheets.size() - 1) {
                        Platform.runLater(() -> offerSaveReport(result));
                    }
                }
                
                updateMessage("Importación completada");
                updateProgress(1, 1);
                return null;
            }
        };
        
        currentImportTask.setOnSucceeded(e -> {
            log("IMPORTACIÓN COMPLETADA EXITOSAMENTE");
            showInfo("Éxito", "Importación completada exitosamente");
            importButton.setDisable(false);
            cancelButton.setDisable(true);
        });
        
        currentImportTask.setOnFailed(e -> {
            log("ERROR: " + currentImportTask.getException().getMessage());
            showError("Error en importación", currentImportTask.getException().getMessage());
            importButton.setDisable(false);
            cancelButton.setDisable(true);
        });
        
        currentImportTask.setOnCancelled(e -> {
            log("Importación cancelada por el usuario");
            importButton.setDisable(false);
            cancelButton.setDisable(true);
        });
        
        progressBar.progressProperty().bind(currentImportTask.progressProperty());
        progressLabel.textProperty().bind(currentImportTask.messageProperty());
        
        importButton.setDisable(true);
        cancelButton.setDisable(false);
        
        new Thread(currentImportTask).start();
    }
    
    @FXML
    private void handleCancel() {
        if (currentImportTask != null && currentImportTask.isRunning()) {
            boolean confirmed = showConfirmation("Confirmar cancelación",
                "¿Está seguro de cancelar la importación?");
            
            if (confirmed) {
                importService.cancel();
                currentImportTask.cancel();
                log("Cancelando importación...");
            }
        }
    }
    
    private DatabaseConfig buildDatabaseConfig() {
        DatabaseConfig config = new DatabaseConfig();
        config.setEngine(dbEngineComboBox.getValue());
        config.setHost(dbHostTextField.getText());
        config.setPort(Integer.parseInt(dbPortTextField.getText()));
        config.setDatabase(dbNameTextField.getText());
        config.setUsername(dbUserTextField.getText());
        config.setPassword(dbPasswordField.getText());
        return config;
    }
    
    private ImportOptions buildImportOptions() {
        ImportOptions options = new ImportOptions();
        options.setCreateTable(createTableCheckBox.isSelected());
        options.setOverwrite(overwriteCheckBox.isSelected());
        options.setAppend(appendCheckBox.isSelected());
        options.setDryRun(dryRunCheckBox.isSelected());
        options.setUseTransactions(useTransactionsCheckBox.isSelected());
        options.setBatchSize(batchSizeSpinner.getValue());
        return options;
    }
    
    private void offerSaveReport(ImportResult result) {
        Optional<ButtonType> response = showConfirmationDialog("Guardar reporte",
            "¿Desea guardar el reporte de la importación?");
        
        if (response.isPresent() && response.get() == ButtonType.OK) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar reporte");
            fileChooser.setInitialFileName("reporte_importacion.txt");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("HTML Files", "*.html"),
                new FileChooser.ExtensionFilter("JSON Files", "*.json")
            );
            
            File file = fileChooser.showSaveDialog(getStage());
            if (file != null) {
                try {
                    String path = file.getAbsolutePath();
                    if (path.endsWith(".json")) {
                        reportService.exportToJson(result, path);
                    } else if (path.endsWith(".html")) {
                        reportService.exportToHtml(result, path);
                    } else {
                        reportService.exportToText(result, path);
                    }
                    log("Reporte guardado: " + file.getName());
                } catch (Exception e) {
                    showError("Error al guardar reporte", e.getMessage());
                }
            }
        }
    }
    
    private void showPreviewDialog(List<List<String>> preview, String sheetName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Previsualización");
        alert.setHeaderText("Hoja: " + sheetName);
        
        StringBuilder content = new StringBuilder();
        int rowCount = 0;
        for (List<String> row : preview) {
            content.append("Fila ").append(rowCount++).append(": ");
            content.append(String.join(" | ", row));
            content.append("\n");
            if (rowCount >= 10) break; // Limitar a 10 filas
        }
        
        TextArea textArea = new TextArea(content.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
    
    private void log(String message) {
        Platform.runLater(() -> {
            logTextArea.appendText(message + "\n");
        });
        logger.info(message);
    }
    
    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    private void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    private Optional<ButtonType> showConfirmationDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait();
    }
    
    private Stage getStage() {
        return (Stage) filePathTextField.getScene().getWindow();
    }
}
