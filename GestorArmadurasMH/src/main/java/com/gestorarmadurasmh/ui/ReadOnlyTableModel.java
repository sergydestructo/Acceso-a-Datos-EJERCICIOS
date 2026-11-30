package com.gestorarmadurasmh.ui;

import javax.swing.table.DefaultTableModel;

/**
 * Modelo de tabla Swing cuyas celdas no pueden editarse.
 */
public class ReadOnlyTableModel extends DefaultTableModel {

    /**
     * @param columnNames nombres de las columnas
     * @param rowCount    número inicial de filas
     */
    public ReadOnlyTableModel(String[] columnNames, int rowCount) {
        super(columnNames, rowCount);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
