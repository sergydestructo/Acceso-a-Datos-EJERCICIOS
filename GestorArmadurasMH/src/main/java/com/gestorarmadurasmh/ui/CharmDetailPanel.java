package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.CharmDetail;
import com.gestorarmadurasmh.service.dto.CharmRankView;
import com.gestorarmadurasmh.service.dto.MaterialView;
import com.gestorarmadurasmh.service.dto.SkillRankView;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de detalle de un amuleto y sus rangos.
 */
public final class CharmDetailPanel extends JPanel {

    private final JLabel nameLabel = new JLabel("Sin selección");
    private final JLabel infoLabel = new JLabel(" ");
    private final JTable ranksTable;
    private final DefaultTableModel ranksModel = new DefaultTableModel(
            new String[]{"Nivel", "Nombre", "Rareza", "Fabricable", "Coste"}, 0);
    private final DefaultTableModel skillsModel = new DefaultTableModel(
            new String[]{"Habilidad", "Nivel", "Descripción"}, 0);
    private final DefaultTableModel materialsModel = new DefaultTableModel(
            new String[]{"Material", "Cantidad", "Rareza"}, 0);
    private List<CharmRankView> ranks = List.of();

    /**
     * Crea el panel con la tabla de rangos y el detalle del rango seleccionado.
     */
    public CharmDetailPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel header = new JPanel(new BorderLayout());
        header.add(nameLabel, BorderLayout.NORTH);
        header.add(infoLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        ranksTable = new JTable(ranksModel);
        ranksTable.setAutoCreateRowSorter(true);
        ranksTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && ranksTable.getSelectedRow() >= 0) {
                showRank(ranksTable.convertRowIndexToModel(ranksTable.getSelectedRow()));
            }
        });

        JTable skillsTable = new JTable(skillsModel);
        JTable materialsTable = new JTable(materialsModel);
        JTabbedPane rankTabs = new JTabbedPane();
        rankTabs.addTab("Habilidades", new JScrollPane(skillsTable));
        rankTabs.addTab("Materiales", new JScrollPane(materialsTable));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(ranksTable), rankTabs);
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);
    }

    /**
     * Muestra el detalle del amuleto.
     *
     * @param detail detalle a mostrar
     */
    public void showDetail(CharmDetail detail) {
        clear();
        nameLabel.setText("Amuleto #" + detail.id());
        infoLabel.setText("ID de juego: " + (detail.gameId() == null ? "—" : detail.gameId())
                + " · Aleatorio: " + (detail.randomized() ? "Sí" : "No"));
        ranks = detail.ranks();
        for (CharmRankView rank : ranks) {
            ranksModel.addRow(new Object[]{
                    rank.level(),
                    rank.name(),
                    rank.rarity(),
                    rank.craftable() ? "Sí" : "No",
                    rank.craftingZenny() == null ? "—" : rank.craftingZenny()
            });
        }
        if (!ranks.isEmpty()) {
            ranksTable.setRowSelectionInterval(0, 0);
        }
    }

    /**
     * Vacía el panel.
     */
    public void clear() {
        nameLabel.setText("Sin selección");
        infoLabel.setText(" ");
        ranks = List.of();
        ranksModel.setRowCount(0);
        skillsModel.setRowCount(0);
        materialsModel.setRowCount(0);
    }

    private void showRank(int row) {
        if (row >= ranks.size()) {
            return;
        }
        CharmRankView rank = ranks.get(row);
        skillsModel.setRowCount(0);
        materialsModel.setRowCount(0);
        for (SkillRankView skill : rank.skills()) {
            skillsModel.addRow(new Object[]{skill.skillName(), skill.level(), skill.description()});
        }
        for (MaterialView material : rank.materials()) {
            materialsModel.addRow(new Object[]{material.itemName(), material.quantity(), material.rarity()});
        }
    }
}
