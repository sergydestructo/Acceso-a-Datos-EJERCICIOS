package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorSetSummary;

import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo tipado para el listado de conjuntos de armadura.
 */
public final class ArmorSetTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Nombre", "Piezas"};

    private List<ArmorSetSummary> sets = List.of();

    /**
     * Reemplaza los datos mostrados.
     *
     * @param sets resúmenes a mostrar
     */
    public void setSets(List<ArmorSetSummary> sets) {
        this.sets = List.copyOf(sets);
        fireTableDataChanged();
    }

    /**
     * Obtiene el resumen de una fila.
     *
     * @param row índice de fila
     * @return resumen correspondiente
     */
    public ArmorSetSummary getAt(int row) {
        return sets.get(row);
    }

    @Override
    public int getRowCount() {
        return sets.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 1 ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ArmorSetSummary set = sets.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> set.id();
            case 1 -> set.name();
            case 2 -> set.pieceCount();
            default -> throw new IndexOutOfBoundsException("Columna desconocida: " + columnIndex);
        };
    }
}
