package com.lc.importador.model;

/**
 * Opciones de importación
 */
public class ImportOptions {

    private boolean createTable;
    private boolean overwrite;
    private boolean append;
    private boolean dryRun;
    private boolean useTransactions;
    private int batchSize;
    private int sampleRowsForTypeInference;

    public ImportOptions() {
        this.createTable = true;
        this.overwrite = false;
        this.append = false;
        this.dryRun = false;
        this.useTransactions = true;
        this.batchSize = 1000;
        this.sampleRowsForTypeInference = 200;
    }

    // Getters y Setters
    public boolean isCreateTable() {
        return createTable;
    }

    public void setCreateTable(boolean createTable) {
        this.createTable = createTable;
    }

    public boolean isOverwrite() {
        return overwrite;
    }

    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
        if (overwrite) {
            this.append = false;
        }
    }

    public boolean isAppend() {
        return append;
    }

    public void setAppend(boolean append) {
        this.append = append;
        if (append) {
            this.overwrite = false;
        }
    }

    public boolean isDryRun() {
        return dryRun;
    }

    public void setDryRun(boolean dryRun) {
        this.dryRun = dryRun;
    }

    public boolean isUseTransactions() {
        return useTransactions;
    }

    public void setUseTransactions(boolean useTransactions) {
        this.useTransactions = useTransactions;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = Math.max(1, batchSize);
    }

    public int getSampleRowsForTypeInference() {
        return sampleRowsForTypeInference;
    }

    public void setSampleRowsForTypeInference(int sampleRowsForTypeInference) {
        this.sampleRowsForTypeInference = Math.max(10, sampleRowsForTypeInference);
    }

    @Override
    public String toString() {
        return "ImportOptions{"
                + "createTable=" + createTable
                + ", overwrite=" + overwrite
                + ", append=" + append
                + ", dryRun=" + dryRun
                + ", useTransactions=" + useTransactions
                + ", batchSize=" + batchSize
                + '}';
    }
}
