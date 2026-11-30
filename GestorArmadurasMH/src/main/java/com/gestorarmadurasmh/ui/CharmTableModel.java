package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.CharmSummary;

import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo tipado para el listado de amuletos.
 */
public final class CharmTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Nombre", "Rangos", "Rareza máx.", "Aleatorio"};

    private List<CharmSummary> charms = List.of();

    /**
     * Reemplaza los datos mostrados.
     *
     * @param charms resúmenes a mostrar
     */
    public void setCharms(List<CharmSummary> charms) {
        this.charms = List.copyOf(charms);
        fireTableDataChanged();
    }

    /**
     * Obtiene el resumen de una fila.
     *
     * @param row índice de fila
     * @return resumen correspondiente
     */
    public CharmSummary getAt(int row) {
        return charms.get(row);
    }

    @Override
    public int getRowCount() {
        return charms.size();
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
        return columnIndex == 1 || columnIndex == 4 ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        CharmSummary charm = charms.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> charm.id();
            case 1 -> charm.displayName();
            case 2 -> charm.rankCount();
            case 3 -> charm.maxRarity();
            case 4 -> charm.randomized() ? "Sí" : "No";
            default -> throw new IndexOutOfBoundsException("Columna desconocida: " + columnIndex);
        };
    }
}
