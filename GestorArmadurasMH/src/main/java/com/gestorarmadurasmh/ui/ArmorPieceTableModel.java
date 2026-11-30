package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorPieceSummary;

import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo tipado para el listado de piezas de armadura.
 */
public final class ArmorPieceTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Nombre", "Tipo", "Rango", "Rareza"};

    private List<ArmorPieceSummary> pieces = List.of();

    /**
     * Reemplaza los datos mostrados.
     *
     * @param pieces resúmenes a mostrar
     */
    public void setPieces(List<ArmorPieceSummary> pieces) {
        this.pieces = List.copyOf(pieces);
        fireTableDataChanged();
    }

    /**
     * Obtiene el resumen de una fila.
     *
     * @param row índice de fila
     * @return resumen correspondiente
     */
    public ArmorPieceSummary getAt(int row) {
        return pieces.get(row);
    }

    @Override
    public int getRowCount() {
        return pieces.size();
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
        return columnIndex == 1 || columnIndex == 2 || columnIndex == 3 ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ArmorPieceSummary piece = pieces.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> piece.id();
            case 1 -> piece.name();
            case 2 -> Labels.kind(piece.kind());
            case 3 -> Labels.rank(piece.rank());
            case 4 -> piece.rarity();
            default -> throw new IndexOutOfBoundsException("Columna desconocida: " + columnIndex);
        };
    }
}
