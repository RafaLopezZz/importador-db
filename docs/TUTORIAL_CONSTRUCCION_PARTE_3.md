# 🎓 Tutorial: Construye ImportadorDB - Parte 3 (Final)

**Continuación de TUTORIAL_CONSTRUCCION_PARTE_2.md**

---

## 🎨 Parte 4: Interfaz Gráfica (Continuación)

### Paso 4.2: Estilos CSS

**Propósito:** Dar estilo moderno y profesional a la aplicación.

**Crear `src/main/resources/styles/application.css`:**
```css
/*
 * ImportadorDB - Estilos CSS
 * Tema: Dark Mode Moderno
 */

/* ==================== Variables de Color ==================== */
.root {
    /* Colores base */
    -fx-base: #2b2b2b;
    -fx-background: #1e1e1e;
    -fx-control-inner-background: #3c3c3c;
    
    /* Colores de acento */
    -fx-accent: #0d84ff;
    -fx-focus-color: #0d84ff;
    -fx-faint-focus-color: #0d84ff22;
    
    /* Colores de texto */
    -fx-text-base-color: #e0e0e0;
    -fx-text-fill: #e0e0e0;
}

/* ==================== Header ==================== */
.header {
    -fx-background-color: linear-gradient(to bottom, #2b2b2b, #1e1e1e);
    -fx-border-color: #3c3c3c;
    -fx-border-width: 0 0 1 0;
}

.title {
    -fx-text-fill: #0d84ff;
}

.subtitle {
    -fx-text-fill: #999999;
}

.section-label {
    -fx-font-size: 14px;
    -fx-font-weight: bold;
    -fx-text-fill: #0d84ff;
}

/* ==================== Botones ==================== */
.button {
    -fx-background-color: linear-gradient(to bottom, #0d84ff, #0761c7);
    -fx-text-fill: white;
    -fx-font-weight: bold;
    -fx-padding: 8px 16px;
    -fx-background-radius: 4px;
    -fx-cursor: hand;
}

.button:hover {
    -fx-background-color: linear-gradient(to bottom, #1a91ff, #0d84ff);
    -fx-scale-x: 1.02;
    -fx-scale-y: 1.02;
}

.button:pressed {
    -fx-background-color: linear-gradient(to bottom, #0761c7, #054a9e);
}

.button:disabled {
    -fx-opacity: 0.5;
    -fx-cursor: default;
}

.primary-button {
    -fx-background-color: linear-gradient(to bottom, #28a745, #218838);
    -fx-font-size: 16px;
    -fx-padding: 12px 24px;
}

.primary-button:hover {
    -fx-background-color: linear-gradient(to bottom, #34ce57, #28a745);
}

.success-button {
    -fx-background-color: linear-gradient(to bottom, #28a745, #218838);
}

.danger-button {
    -fx-background-color: linear-gradient(to bottom, #dc3545, #c82333);
}

/* ==================== Tablas ==================== */
.table-view {
    -fx-background-color: #2b2b2b;
    -fx-table-cell-border-color: #3c3c3c;
}

.table-view .column-header {
    -fx-background-color: #1e1e1e;
    -fx-text-fill: #0d84ff;
    -fx-font-weight: bold;
}

.table-view .column-header-background {
    -fx-background-color: #1e1e1e;
}

.table-row-cell {
    -fx-background-color: #2b2b2b;
    -fx-text-fill: #e0e0e0;
}

.table-row-cell:odd {
    -fx-background-color: #252525;
}

.table-row-cell:selected {
    -fx-background-color: #0d84ff;
    -fx-text-fill: white;
}

.table-row-cell:hover {
    -fx-background-color: #3c3c3c;
}

.table-cell {
    -fx-padding: 8px;
}

/* ==================== Campos de Texto ==================== */
.text-field, .text-area, .password-field {
    -fx-background-color: #3c3c3c;
    -fx-text-fill: #e0e0e0;
    -fx-prompt-text-fill: #808080;
    -fx-border-color: #4a4a4a;
    -fx-border-radius: 4px;
    -fx-background-radius: 4px;
}

.text-field:focused, .text-area:focused, .password-field:focused {
    -fx-border-color: #0d84ff;
    -fx-border-width: 2px;
}

.text-area {
    -fx-font-family: "Consolas", "Monaco", monospace;
    -fx-font-size: 12px;
}

/* ==================== ComboBox ==================== */
.combo-box {
    -fx-background-color: #3c3c3c;
}

.combo-box .list-cell {
    -fx-background-color: #3c3c3c;
    -fx-text-fill: #e0e0e0;
}

.combo-box-popup .list-view {
    -fx-background-color: #2b2b2b;
}

.combo-box-popup .list-view .list-cell:hover {
    -fx-background-color: #0d84ff;
}

/* ==================== CheckBox ==================== */
.check-box {
    -fx-text-fill: #e0e0e0;
}

.check-box .box {
    -fx-background-color: #3c3c3c;
    -fx-border-color: #4a4a4a;
}

.check-box:selected .mark {
    -fx-background-color: #0d84ff;
}

.check-box:hover .box {
    -fx-border-color: #0d84ff;
}

/* ==================== Spinner ==================== */
.spinner {
    -fx-background-color: #3c3c3c;
}

.spinner .text-field {
    -fx-background-color: #3c3c3c;
}

.spinner .increment-arrow-button,
.spinner .decrement-arrow-button {
    -fx-background-color: #4a4a4a;
}

.spinner .increment-arrow-button:hover,
.spinner .decrement-arrow-button:hover {
    -fx-background-color: #0d84ff;
}

/* ==================== Progress Bar ==================== */
.progress-bar {
    -fx-background-color: #3c3c3c;
    -fx-padding: 4px;
}

.progress-bar .bar {
    -fx-background-color: linear-gradient(to right, #0d84ff, #00d4ff);
    -fx-background-radius: 2px;
    -fx-padding: 4px;
}

.progress-bar:indeterminate .bar {
    -fx-background-color: linear-gradient(to right, 
        #0d84ff, 
        #00d4ff, 
        #0d84ff, 
        #00d4ff
    );
}

/* ==================== Tabs ==================== */
.tab-pane {
    -fx-tab-min-width: 150px;
}

.tab {
    -fx-background-color: #2b2b2b;
    -fx-text-fill: #808080;
    -fx-font-weight: bold;
    -fx-padding: 12px 20px;
}

.tab:selected {
    -fx-background-color: #1e1e1e;
    -fx-text-fill: #0d84ff;
    -fx-border-color: #0d84ff;
    -fx-border-width: 0 0 3px 0;
}

.tab:hover {
    -fx-background-color: #3c3c3c;
}

.tab-pane .tab-content-area {
    -fx-background-color: #1e1e1e;
}

/* ==================== Labels ==================== */
.label {
    -fx-text-fill: #e0e0e0;
}

.label:disabled {
    -fx-opacity: 0.5;
}

/* ==================== ScrollBar ==================== */
.scroll-bar {
    -fx-background-color: #2b2b2b;
}

.scroll-bar .thumb {
    -fx-background-color: #4a4a4a;
    -fx-background-radius: 5px;
}

.scroll-bar .thumb:hover {
    -fx-background-color: #5a5a5a;
}

.scroll-bar .thumb:pressed {
    -fx-background-color: #0d84ff;
}

/* ==================== TitledPane ==================== */
.titled-pane {
    -fx-background-color: #2b2b2b;
}

.titled-pane > .title {
    -fx-background-color: #1e1e1e;
    -fx-text-fill: #0d84ff;
    -fx-font-weight: bold;
}

.titled-pane > .content {
    -fx-background-color: #2b2b2b;
    -fx-border-color: #3c3c3c;
}

/* ==================== Tooltip ==================== */
.tooltip {
    -fx-background-color: #1e1e1e;
    -fx-text-fill: #e0e0e0;
    -fx-border-color: #0d84ff;
    -fx-border-width: 1px;
    -fx-font-size: 12px;
}

/* ==================== Alerts ==================== */
.alert {
    -fx-background-color: #2b2b2b;
}

.alert .header-panel {
    -fx-background-color: #1e1e1e;
}

.alert .content {
    -fx-background-color: #2b2b2b;
}
```

**🎓 Conceptos clave:**
- **CSS Variables**: `-fx-base`, `-fx-accent` se heredan
- **Selectors**: `.class-name`, `.parent .child`
- **Pseudo-classes**: `:hover`, `:focused`, `:selected`, `:disabled`
- **Gradients**: `linear-gradient(to bottom, color1, color2)`
- **Dark theme**: Colores oscuros para reducir fatiga visual

---

## 🎮 Parte 5: Controlador JavaFX

**Objetivo:** Conectar la UI con la lógica de negocio.

### Paso 5.1: Clase MainController

**Crear `src/main/java/com/lc/importador/controller/MainController.java`:**

Este es el archivo más importante. Por su extensión, lo dividiré en secciones:

```java
package com.lc.importador.controller;

import com.lc.importador.model.*;
import com.lc.importador.service.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controlador principal de la interfaz
 */
public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    
    // Servicios
    private final ExcelReaderService excelService = new ExcelReaderService();
    private final DatabaseConnectionService dbService = new DatabaseConnectionService();
    private final ImportService importService = new ImportService(dbService);
    private final ReportService reportService = new ReportService();
    
    // UI Components - Tab 1
    @FXML private TextField filePathTextField;
    @FXML private Button browseButton;
    @FXML private Button loadSheetsButton;
    @FXML private TableView<ExcelSheet> sheetsTableView;
    @FXML private TableColumn<ExcelSheet, Boolean> sheetSelectColumn;
    @FXML private TableColumn<ExcelSheet, String> sheetNameColumn;
    @FXML private TableColumn<ExcelSheet, Number> sheetRowsColumn;
    @FXML private TableColumn<ExcelSheet, Number> sheetColumnsColumn;
    @FXML private TableColumn<ExcelSheet, Boolean> sheetHasHeaderColumn;
    @FXML private Button previewButton;
    
    // UI Components - Tab 2
    @FXML private Button inferMappingButton;
    @FXML private TableView<ColumnMapping> mappingTableView;
    @FXML private TableColumn<ColumnMapping, Boolean> mappingIncludedColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingExcelColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingSqlColumn;
    @FXML private TableColumn<ColumnMapping, SqlDataType> mappingTypeColumn;
    @FXML private TableColumn<ColumnMapping, String> mappingSampleColumn;
    
    // UI Components - Tab 3
    @FXML private ComboBox<DatabaseEngine> dbEngineComboBox;
    @FXML private TextField dbHostTextField;
    @FXML private TextField dbPortTextField;
    @FXML private TextField dbNameTextField;
    @FXML private TextField dbUserTextField;
    @FXML private PasswordField dbPasswordField;
    @FXML private Button testConnectionButton;
    @FXML private Label connectionStatusLabel;
    
    // UI Components - Tab 4
    @FXML private TextField tableNameTextField;
    @FXML private CheckBox createTableCheckBox;
    @FXML private CheckBox overwriteCheckBox;
    @FXML private CheckBox appendCheckBox;
    @FXML private CheckBox dryRunCheckBox;
    @FXML private CheckBox useTransactionsCheckBox;
    @FXML private Spinner<Integer> batchSizeSpinner;
    @FXML private Button importButton;
    @FXML private Button cancelButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label progressLabel;
    @FXML private TextArea logTextArea;
    
    // Estado
    private ObservableList<ExcelSheet> sheets = FXCollections.observableArrayList();
    private ObservableList<ColumnMapping> mappings = FXCollections.observableArrayList();
    private ImportResult lastResult;
    private Task<Void> currentTask;
    
    /**
     * Inicialización del controlador
     */
    @FXML
    public void initialize() {
        logger.info("Inicializando controlador");
        
        setupSheetsTable();
        setupMappingTable();
        setupDatabaseConfig();
        setupImportOptions();
        setupEventHandlers();
        
        log("✓ ImportadorDB iniciado");
        log("→ Seleccione un archivo Excel para comenzar");
    }
    
    /**
     * Configura la tabla de hojas
     */
    private void setupSheetsTable() {
        sheetSelectColumn.setCellValueFactory(data -> data.getValue().selectedProperty());
        sheetSelectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(sheetSelectColumn));
        
        sheetNameColumn.setCellValueFactory(data -> data.getValue().sheetNameProperty());
        sheetRowsColumn.setCellValueFactory(data -> data.getValue().rowCountProperty());
        sheetColumnsColumn.setCellValueFactory(data -> data.getValue().columnCountProperty());
        
        sheetHasHeaderColumn.setCellValueFactory(data -> data.getValue().hasHeaderProperty());
        sheetHasHeaderColumn.setCellFactory(CheckBoxTableCell.forTableColumn(sheetHasHeaderColumn));
        
        sheetsTableView.setItems(sheets);
        sheetsTableView.setEditable(true);
    }
    
    /**
     * Configura la tabla de mapeo
     */
    private void setupMappingTable() {
        mappingIncludedColumn.setCellValueFactory(data -> data.getValue().includedProperty());
        mappingIncludedColumn.setCellFactory(CheckBoxTableCell.forTableColumn(mappingIncludedColumn));
        
        mappingExcelColumn.setCellValueFactory(data -> data.getValue().excelColumnNameProperty());
        
        mappingSqlColumn.setCellValueFactory(data -> data.getValue().sqlColumnNameProperty());
        mappingSqlColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        mappingSqlColumn.setOnEditCommit(event -> {
            event.getRowValue().setSqlColumnName(event.getNewValue());
        });
        
        mappingTypeColumn.setCellValueFactory(data -> data.getValue().sqlDataTypeProperty());
        mappingTypeColumn.setCellFactory(ComboBoxTableCell.forTableColumn(SqlDataType.values()));
        mappingTypeColumn.setOnEditCommit(event -> {
            event.getRowValue().setSqlDataType(event.getNewValue());
        });
        
        mappingSampleColumn.setCellValueFactory(data -> data.getValue().sampleDataProperty());
        
        mappingTableView.setItems(mappings);
        mappingTableView.setEditable(true);
    }
    
    /**
     * Configura opciones de base de datos
     */
    private void setupDatabaseConfig() {
        // ComboBox de motores
        dbEngineComboBox.setItems(FXCollections.observableArrayList(DatabaseEngine.values()));
        dbEngineComboBox.setValue(DatabaseEngine.MYSQL);
        
        // Listener para actualizar puerto por defecto
        dbEngineComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                dbPortTextField.setText(String.valueOf(newVal.getDefaultPort()));
            }
        });
        
        // Valores por defecto
        dbHostTextField.setText("localhost");
        dbPortTextField.setText("3306");
        dbNameTextField.setText("importador_db");
        dbUserTextField.setText("root");
    }
    
    /**
     * Configura opciones de importación
     */
    private void setupImportOptions() {
        // Spinner de batch size
        SpinnerValueFactory<Integer> valueFactory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10000, 1000, 100);
        batchSizeSpinner.setValueFactory(valueFactory);
        
        // Listeners para opciones mutuamente exclusivas
        overwriteCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                appendCheckBox.setSelected(false);
            }
        });
        
        appendCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                overwriteCheckBox.setSelected(false);
                createTableCheckBox.setSelected(false);
            }
        });
    }
    
    /**
     * Configura event handlers
     */
    private void setupEventHandlers() {
        filePathTextField.textProperty().addListener((obs, oldVal, newVal) -> {
            loadSheetsButton.setDisable(newVal == null || newVal.trim().isEmpty());
        });
        
        sheetsTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            previewButton.setDisable(newVal == null);
        });
    }
    
    // ==================== MANEJADORES DE EVENTOS ====================
    
    /**
     * Examinar archivo
     */
    @FXML
    private void handleBrowse() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo Excel");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Archivos Excel", "*.xlsx", "*.xls"),
            new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(filePathTextField.getScene().getWindow());
        if (file != null) {
            filePathTextField.setText(file.getAbsolutePath());
            log("→ Archivo seleccionado: " + file.getName());
        }
    }
    
    /**
     * Cargar hojas del Excel
     */
    @FXML
    private void handleLoadSheets() {
        String filePath = filePathTextField.getText();
        log("→ Cargando hojas de: " + filePath);
        
        Task<List<ExcelSheet>> task = new Task<>() {
            @Override
            protected List<ExcelSheet> call() throws Exception {
                return excelService.readSheets(filePath);
            }
        };
        
        task.setOnSucceeded(e -> {
            sheets.clear();
            sheets.addAll(task.getValue());
            log("✓ " + sheets.size() + " hojas cargadas");
            showInfo("Hojas cargadas", sheets.size() + " hojas encontradas");
        });
        
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            logger.error("Error al cargar hojas", ex);
            log("✗ Error: " + ex.getMessage());
            showError("Error", "No se pudieron cargar las hojas: " + ex.getMessage());
        });
        
        new Thread(task).start();
    }
    
    /**
     * Vista previa de hoja
     */
    @FXML
    private void handlePreview() {
        ExcelSheet selected = sheetsTableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        String filePath = filePathTextField.getText();
        
        Task<List<List<String>>> task = new Task<>() {
            @Override
            protected List<List<String>> call() throws Exception {
                return excelService.readPreview(filePath, selected.getSheetIndex(), 10);
            }
        };
        
        task.setOnSucceeded(e -> {
            List<List<String>> preview = task.getValue();
            StringBuilder sb = new StringBuilder();
            sb.append("Vista previa - ").append(selected.getSheetName()).append("\n");
            sb.append("=".repeat(60)).append("\n\n");
            
            for (List<String> row : preview) {
                sb.append(String.join(" | ", row)).append("\n");
            }
            
            TextArea textArea = new TextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setWrapText(false);
            textArea.setPrefSize(800, 400);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Vista Previa");
            alert.setHeaderText(null);
            alert.getDialogPane().setContent(textArea);
            alert.showAndWait();
        });
        
        task.setOnFailed(e -> {
            showError("Error", "No se pudo leer la vista previa");
        });
        
        new Thread(task).start();
    }
    
    /**
     * Inferir mapeo automático
     */
    @FXML
    private void handleInferMapping() {
        List<ExcelSheet> selectedSheets = sheets.stream()
            .filter(ExcelSheet::isSelected)
            .collect(Collectors.toList());
        
        if (selectedSheets.isEmpty()) {
            showWarning("Advertencia", "Seleccione al menos una hoja");
            return;
        }
        
        String filePath = filePathTextField.getText();
        ExcelSheet firstSheet = selectedSheets.get(0);
        
        log("→ Infiriendo mapeo para: " + firstSheet.getSheetName());
        
        Task<List<ColumnMapping>> task = new Task<>() {
            @Override
            protected List<ColumnMapping> call() throws Exception {
                return excelService.inferColumnMappings(filePath, firstSheet, firstSheet.isHasHeader());
            }
        };
        
        task.setOnSucceeded(e -> {
            mappings.clear();
            mappings.addAll(task.getValue());
            log("✓ " + mappings.size() + " columnas inferidas");
            showInfo("Mapeo Inferido", mappings.size() + " columnas detectadas y mapeadas");
        });
        
        task.setOnFailed(e -> {
            showError("Error", "No se pudo inferir el mapeo: " + e.getSource().getException().getMessage());
        });
        
        new Thread(task).start();
    }
    
    /**
     * Probar conexión a BD
     */
    @FXML
    private void handleTestConnection() {
        DatabaseConfig config = buildDatabaseConfig();
        
        log("→ Probando conexión a " + config.getEngine().getDisplayName() + "...");
        
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return dbService.testConnection(config);
            }
        };
        
        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                connectionStatusLabel.setText("✓ Conexión exitosa");
                connectionStatusLabel.setStyle("-fx-text-fill: #28a745;");
                log("✓ Conexión exitosa");
                showInfo("Conexión Exitosa", "Se pudo conectar a la base de datos");
            } else {
                connectionStatusLabel.setText("✗ Conexión fallida");
                connectionStatusLabel.setStyle("-fx-text-fill: #dc3545;");
                log("✗ Conexión fallida");
                showError("Conexión Fallida", "No se pudo conectar a la base de datos");
            }
        });
        
        task.setOnFailed(e -> {
            connectionStatusLabel.setText("✗ Error");
            connectionStatusLabel.setStyle("-fx-text-fill: #dc3545;");
            log("✗ Error: " + e.getSource().getException().getMessage());
            showError("Error", "Error al probar conexión");
        });
        
        new Thread(task).start();
    }
    
    /**
     * Iniciar importación
     */
    @FXML
    private void handleImport() {
        // Validaciones
        if (sheets.stream().noneMatch(ExcelSheet::isSelected)) {
            showWarning("Advertencia", "Seleccione al menos una hoja");
            return;
        }
        
        if (mappings.stream().noneMatch(ColumnMapping::isIncluded)) {
            showWarning("Advertencia", "Seleccione al menos una columna");
            return;
        }
        
        if (tableNameTextField.getText().trim().isEmpty()) {
            showWarning("Advertencia", "Ingrese un nombre de tabla");
            return;
        }
        
        // Preparar datos
        String filePath = filePathTextField.getText();
        List<ExcelSheet> selectedSheets = sheets.stream()
            .filter(ExcelSheet::isSelected)
            .collect(Collectors.toList());
        String tableName = tableNameTextField.getText().trim();
        DatabaseConfig dbConfig = buildDatabaseConfig();
        ImportOptions options = buildImportOptions();
        
        log("→ Iniciando importación...");
        progressBar.setProgress(0);
        importButton.setDisable(true);
        cancelButton.setDisable(false);
        
        // Crear tarea de importación
        currentTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                for (ExcelSheet sheet : selectedSheets) {
                    if (isCancelled()) break;
                    
                    updateMessage("Importando: " + sheet.getSheetName());
                    
                    lastResult = importService.importSheet(
                        filePath,
                        sheet,
                        mappings.stream().filter(ColumnMapping::isIncluded).collect(Collectors.toList()),
                        tableName,
                        options,
                        msg -> Platform.runLater(() -> log(msg))
                    );
                    
                    updateProgress(1, 1);
                }
                return null;
            }
        };
        
        currentTask.messageProperty().addListener((obs, oldVal, newVal) -> {
            progressLabel.setText(newVal);
        });
        
        currentTask.progressProperty().addListener((obs, oldVal, newVal) -> {
            progressBar.setProgress(newVal.doubleValue());
        });
        
        currentTask.setOnSucceeded(e -> {
            log("✓ Importación completada");
            log("→ " + lastResult.getRowsInserted() + " filas insertadas en " + lastResult.getDurationSummary());
            progressBar.setProgress(1.0);
            importButton.setDisable(false);
            cancelButton.setDisable(true);
            
            showInfo("Importación Completada", 
                String.format("%d filas insertadas en %s", 
                    lastResult.getRowsInserted(), 
                    lastResult.getDurationSummary()));
        });
        
        currentTask.setOnFailed(e -> {
            log("✗ Error durante importación");
            progressBar.setProgress(0);
            importButton.setDisable(false);
            cancelButton.setDisable(true);
            showError("Error", "Ocurrió un error durante la importación");
        });
        
        currentTask.setOnCancelled(e -> {
            log("⏸ Importación cancelada");
            progressBar.setProgress(0);
            importButton.setDisable(false);
            cancelButton.setDisable(true);
        });
        
        new Thread(currentTask).start();
    }
    
    /**
     * Cancelar importación
     */
    @FXML
    private void handleCancel() {
        if (currentTask != null && currentTask.isRunning()) {
            currentTask.cancel();
            importService.cancel();
        }
    }
    
    /**
     * Exportar reporte
     */
    @FXML
    private void handleExportReport() {
        if (lastResult == null) {
            showWarning("Advertencia", "No hay resultados para exportar");
            return;
        }
        
        // Diálogo para elegir formato
        ChoiceDialog<String> dialog = new ChoiceDialog<>("HTML", "Texto", "JSON", "HTML");
        dialog.setTitle("Exportar Reporte");
        dialog.setHeaderText("Seleccione el formato de exportación");
        dialog.setContentText("Formato:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte");
        
        String format = result.get();
        switch (format) {
            case "Texto" -> fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo de texto", "*.txt"));
            case "JSON" -> fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo JSON", "*.json"));
            case "HTML" -> fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo HTML", "*.html"));
        }
        
        File file = fileChooser.showSaveDialog(importButton.getScene().getWindow());
        if (file == null) return;
        
        try {
            switch (format) {
                case "Texto" -> reportService.generateTextReport(lastResult, file.getAbsolutePath());
                case "JSON" -> reportService.generateJsonReport(lastResult, file.getAbsolutePath());
                case "HTML" -> reportService.generateHtmlReport(lastResult, file.getAbsolutePath());
            }
            log("✓ Reporte exportado: " + file.getName());
            showInfo("Reporte Exportado", "Reporte guardado en: " + file.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Error al exportar reporte", e);
            showError("Error", "No se pudo exportar el reporte");
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    /**
     * Construye DatabaseConfig desde campos UI
     */
    private DatabaseConfig buildDatabaseConfig() {
        return new DatabaseConfig(
            dbEngineComboBox.getValue(),
            dbHostTextField.getText(),
            Integer.parseInt(dbPortTextField.getText()),
            dbNameTextField.getText(),
            dbUserTextField.getText(),
            dbPasswordField.getText(),
            false
        );
    }
    
    /**
     * Construye ImportOptions desde campos UI
     */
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
    
    /**
     * Agrega mensaje al log
     */
    private void log(String message) {
        Platform.runLater(() -> {
            logTextArea.appendText(message + "\n");
        });
    }
    
    /**
     * Muestra diálogo de información
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Muestra diálogo de advertencia
     */
    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Muestra diálogo de error
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
```

**🎓 Conceptos clave:**
- **@FXML**: Inyección de componentes UI definidos en FXML
- **JavaFX Task**: Threading para operaciones largas (no bloquea UI)
- **Platform.runLater()**: Actualiza UI desde thread background
- **ObservableList**: Lista reactiva que actualiza UI automáticamente
- **Event handlers**: Métodos anotados con `@FXML` enlazados en FXML

### Paso 5.2: Clases Main

**Crear `src/main/java/com/lc/importador/MainApp.java`:**
```java
package com.lc.importador;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Aplicación principal JavaFX
 */
public class MainApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Iniciando ImportadorDB");
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            
            scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
            
            primaryStage.setTitle("ImportadorDB - Excel to Database Importer");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            primaryStage.show();
            
            logger.info("Aplicación iniciada");
            
        } catch (Exception e) {
            logger.error("Error al iniciar aplicación", e);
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
```

**Crear `src/main/java/com/lc/importador/Main.java`:**
```java
package com.lc.importador;

/**
 * Punto de entrada principal (wrapper)
 */
public class Main {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
```

---

## ✅ Parte 6: Pruebas Unitarias

**Objetivo:** Crear tests para garantizar calidad del código.

**Debido a limitaciones de espacio, te proporcionaré un test completo como ejemplo:**

**Crear `src/test/java/com/lc/importador/service/EncryptionServiceTest.java`:**
```java
package com.lc.importador.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {
    
    private EncryptionService service;
    
    @BeforeEach
    void setUp() {
        service = new EncryptionService();
    }
    
    @Test
    void testEncryptAndDecrypt() {
        String plaintext = "MiContraseñaSecreta123!";
        
        String encrypted = service.encrypt(plaintext);
        assertNotNull(encrypted);
        assertNotEquals(plaintext, encrypted);
        
        String decrypted = service.decrypt(encrypted);
        assertEquals(plaintext, decrypted);
    }
    
    @Test
    void testEncryptProducesDifferentOutputEachTime() {
        String plaintext = "password";
        
        String encrypted1 = service.encrypt(plaintext);
        String encrypted2 = service.encrypt(plaintext);
        
        // Aunque el texto es el mismo, el IV aleatorio hace que sean diferentes
        assertNotEquals(encrypted1, encrypted2);
        
        // Pero ambos descifran al mismo texto
        assertEquals(plaintext, service.decrypt(encrypted1));
        assertEquals(plaintext, service.decrypt(encrypted2));
    }
    
    @Test
    void testEncryptNullReturnsNull() {
        assertNull(service.encrypt(null));
    }
    
    @Test
    void testDecryptNullReturnsNull() {
        assertNull(service.decrypt(null));
    }
    
    @Test
    void testEncryptEmptyString() {
        String encrypted = service.encrypt("");
        assertEquals("", encrypted);
    }
    
    @Test
    void testEncryptLongText() {
        String longText = "A".repeat(10000);
        
        String encrypted = service.encrypt(longText);
        String decrypted = service.decrypt(encrypted);
        
        assertEquals(longText, decrypted);
    }
    
    @Test
    void testEncryptSpecialCharacters() {
        String special = "¡Hola! @#$%^&*() 你好 🚀";
        
        String encrypted = service.encrypt(special);
        String decrypted = service.decrypt(encrypted);
        
        assertEquals(special, decrypted);
    }
}
```

**Ejecutar tests:**
```powershell
mvn test
```

---

## 📦 Parte 7: Compilación y Ejecución

### Paso 7.1: Compilar el Proyecto

```powershell
# Limpiar y compilar
mvn clean compile

# Compilar y empaquetar
mvn clean package

# El JAR se genera en: target/importador-db-1.0.0.jar
```

### Paso 7.2: Ejecutar la Aplicación

**Opción 1: Con Maven**
```powershell
mvn javafx:run
```

**Opción 2: JAR Ejecutable**
```powershell
java -jar target/importador-db-1.0.0.jar
```

**Opción 3: Scripts (Windows)**

**Crear `build.bat`:**
```batch
@echo off
echo ========================================
echo   Compilando ImportadorDB
echo ========================================
call mvn clean package
if %ERRORLEVEL% EQU 0 (
    echo ✓ Compilación exitosa
) else (
    echo ✗ Error en compilación
)
pause
```

**Crear `run.bat`:**
```batch
@echo off
echo ========================================
echo   Iniciando ImportadorDB
echo ========================================
call mvn javafx:run
pause
```

### Paso 7.3: Crear Archivo Ejecutable Standalone

**Para Windows (usando jpackage - JDK 14+):**
```powershell
jpackage `
    --input target `
    --name ImportadorDB `
    --main-jar importador-db-1.0.0.jar `
    --main-class com.lc.importador.Main `
    --type exe `
    --icon icon.ico `
    --win-shortcut `
    --win-menu
```

---

## 🎉 ¡Felicidades!

Has completado el tutorial de ImportadorDB. Ahora tienes:

✅ Una aplicación JavaFX completa y profesional  
✅ Arquitectura MVC limpia y mantenible  
✅ Manejo de Excel con Apache POI  
✅ Conexiones a múltiples bases de datos  
✅ UI moderna con dark theme  
✅ Sistema de logging robusto  
✅ Tests unitarios  
✅ Empaquetado y distribución  

## 📚 Próximos Pasos

1. **Agregar más features:**
   - Soporte para CSV
   - Export de BD a Excel
   - Validación avanzada de datos
   - Transformaciones de datos

2. **Mejorar UI:**
   - Drag & drop de archivos
   - Tema claro/oscuro switcheable
   - Gráficos de progreso

3. **Optimizaciones:**
   - Lectura streaming de Excel grandes
   - Paralelización de importación
   - Cache de metadatos

4. **Deployment:**
   - Docker container
   - Instalador profesional
   - Auto-update

## 📖 Recursos Adicionales

- **JavaFX**: https://openjfx.io/
- **Apache POI**: https://poi.apache.org/
- **HikariCP**: https://github.com/brettwooldridge/HikariCP
- **JUnit 5**: https://junit.org/junit5/

---

**¡Gracias por seguir este tutorial! 🚀**