package com.lc.importador.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Modelo de hoja de Excel
 */
public class ExcelSheet {

    private final StringProperty sheetName;
    private final IntegerProperty sheetIndex;
    private final IntegerProperty rowCount;
    private final IntegerProperty columnCount;
    private final BooleanProperty selected;
    private final BooleanProperty hasHeader;

    public ExcelSheet(String sheetName, int sheetIndex, int rowCount, int columnCount) {
        this.sheetName = new SimpleStringProperty(sheetName);
        this.sheetIndex = new SimpleIntegerProperty(sheetIndex);
        this.rowCount = new SimpleIntegerProperty(rowCount);
        this.columnCount = new SimpleIntegerProperty(columnCount);
        this.selected = new SimpleBooleanProperty(true);
        this.hasHeader = new SimpleBooleanProperty(true);
    }

    // Property getters
    public StringProperty sheetNameProperty() {
        return sheetName;
    }

    public IntegerProperty sheetIndexProperty() {
        return sheetIndex;
    }

    public IntegerProperty rowCountProperty() {
        return rowCount;
    }

    public IntegerProperty columnCountProperty() {
        return columnCount;
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }

    public BooleanProperty hasHeaderProperty() {
        return hasHeader;
    }

    // Value getters
    public String getSheetName() {
        return sheetName.get();
    }

    public int getSheetIndex() {
        return sheetIndex.get();
    }

    public int getRowCount() {
        return rowCount.get();
    }

    public int getColumnCount() {
        return columnCount.get();
    }

    public boolean isSelected() {
        return selected.get();
    }

    public boolean isHasHeader() {
        return hasHeader.get();
    }

    // Value setters
    public void setSheetName(String value) {
        sheetName.set(value);
    }

    public void setSheetIndex(int value) {
        sheetIndex.set(value);
    }

    public void setRowCount(int value) {
        rowCount.set(value);
    }

    public void setColumnCount(int value) {
        columnCount.set(value);
    }

    public void setSelected(boolean value) {
        selected.set(value);
    }

    public void setHasHeader(boolean value) {
        hasHeader.set(value);
    }

    @Override
    public String toString() {
        return String.format("%s (%d filas, %d columnas)", sheetName.get(), rowCount.get(), columnCount.get());
    }
}
