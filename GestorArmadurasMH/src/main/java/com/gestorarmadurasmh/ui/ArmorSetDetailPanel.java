package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorSetDetail;
import com.gestorarmadurasmh.service.dto.ArmorSetBonusView;

import java.awt.BorderLayout;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de detalle de un conjunto de armadura.
 */
public final class ArmorSetDetailPanel extends JPanel {

    private final JLabel nameLabel = new JLabel("Sin selección");
    private final DefaultTableModel bonusesModel = new DefaultTableModel(
            new String[]{"Tipo", "Piezas", "Habilidad", "Nivel"}, 0);
    private final DefaultTableModel piecesModel = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Tipo", "Rango", "Rareza"}, 0);
    private Consumer<Integer> pieceSelectionListener = id -> { };

    /**
     * Crea el panel con sus tablas de bonificaciones y piezas.
     */
    public ArmorSetDetailPanel() {
        setLayout(new BorderLayout(8, 8));
        add(nameLabel, BorderLayout.NORTH);

        JTable bonusesTable = new JTable(bonusesModel);
        bonusesTable.setAutoCreateRowSorter(true);
        JTable piecesTable = new JTable(piecesModel);
        piecesTable.setAutoCreateRowSorter(true);
        piecesTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && piecesTable.getSelectedRow() >= 0) {
                int row = piecesTable.convertRowIndexToModel(piecesTable.getSelectedRow());
                pieceSelectionListener.accept((int) piecesModel.getValueAt(row, 0));
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Bonificaciones", new JScrollPane(bonusesTable));
        tabs.addTab("Piezas", new JScrollPane(piecesTable));
        add(tabs, BorderLayout.CENTER);
    }

    /**
     * Registra la acción a realizar al seleccionar una pieza del conjunto.
     *
     * @param listener consumidor del identificador de pieza
     */
    public void onPieceSelected(Consumer<Integer> listener) {
        this.pieceSelectionListener = Objects.requireNonNull(listener, "listener");
    }

    /**
     * Muestra el detalle del conjunto.
     *
     * @param detail detalle a mostrar
     */
    public void showDetail(ArmorSetDetail detail) {
        clear();
        nameLabel.setText(detail.name());
        for (ArmorSetBonusView bonus : detail.bonuses()) {
            bonusesModel.addRow(new Object[]{
                    Labels.bonus(bonus.bonusKind()),
                    bonus.requiredPieces(),
                    bonus.skillName(),
                    bonus.skillLevel()
            });
        }
        detail.pieces().forEach(piece -> piecesModel.addRow(new Object[]{
                piece.id(),
                piece.name(),
                Labels.kind(piece.kind()),
                Labels.rank(piece.rank()),
                piece.rarity()
        }));
    }

    /**
     * Vacía el panel.
     */
    public void clear() {
        nameLabel.setText("Sin selección");
        bonusesModel.setRowCount(0);
        piecesModel.setRowCount(0);
    }
}
