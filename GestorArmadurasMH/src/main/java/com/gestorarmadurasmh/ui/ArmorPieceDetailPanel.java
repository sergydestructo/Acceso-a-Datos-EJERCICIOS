package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.ArmorPieceDetail;
import com.gestorarmadurasmh.service.dto.MaterialView;
import com.gestorarmadurasmh.service.dto.SkillRankView;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.stream.Collectors;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de detalle de una pieza de armadura.
 */
public final class ArmorPieceDetailPanel extends JPanel {

    private final JLabel nameLabel = new JLabel("Sin selección");
    private final JLabel metaLabel = new JLabel(" ");
    private final JLabel defenseLabel = new JLabel(" ");
    private final JLabel resistancesLabel = new JLabel(" ");
    private final JLabel slotsLabel = new JLabel(" ");
    private final JLabel costLabel = new JLabel(" ");
    private final JTextArea descriptionArea = new JTextArea(3, 20);
    private final DefaultTableModel skillsModel = new DefaultTableModel(
            new String[]{"Habilidad", "Nivel", "Descripción", "Piezas req."}, 0);
    private final DefaultTableModel materialsModel = new DefaultTableModel(
            new String[]{"Material", "Cantidad", "Rareza"}, 0);

    /**
     * Crea el panel con los datos generales y las pestañas de habilidades y materiales.
     */
    public ArmorPieceDetailPanel() {
        setLayout(new BorderLayout(8, 8));
        add(buildHeader(), BorderLayout.NORTH);

        JTable skillsTable = new JTable(skillsModel);
        skillsTable.setAutoCreateRowSorter(true);
        JTable materialsTable = new JTable(materialsModel);
        materialsTable.setAutoCreateRowSorter(true);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Habilidades", new JScrollPane(skillsTable));
        tabs.addTab("Materiales", new JScrollPane(materialsTable));
        add(tabs, BorderLayout.CENTER);
    }

    /**
     * Muestra el detalle de la pieza.
     *
     * @param detail detalle a mostrar
     */
    public void showDetail(ArmorPieceDetail detail) {
        clear();
        nameLabel.setText(detail.name());
        String setName = detail.armorSetName() == null ? "Sin conjunto" : detail.armorSetName();
        metaLabel.setText(Labels.kind(detail.kind()) + " · " + Labels.rank(detail.rank())
                + " · Rareza " + detail.rarity() + " · " + setName);
        defenseLabel.setText("Defensa: " + detail.defenseBase() + " / " + detail.defenseMax());
        String resistances = detail.resistances().entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining(", "));
        resistancesLabel.setText("Resistencias: " + (resistances.isBlank() ? "—" : resistances));
        String slots = detail.slots().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        slotsLabel.setText("Ranuras: " + (slots.isBlank() ? "—" : slots));
        costLabel.setText("Coste: " + (detail.craftingZenny() == null ? "—" : detail.craftingZenny() + " zenny"));
        descriptionArea.setText(detail.description() == null ? "" : detail.description());
        descriptionArea.setCaretPosition(0);

        for (SkillRankView skill : detail.skills()) {
            skillsModel.addRow(new Object[]{
                    skill.skillName(),
                    skill.level(),
                    skill.description(),
                    skill.setPiecesRequired() == null ? "—" : skill.setPiecesRequired()
            });
        }
        for (MaterialView material : detail.materials()) {
            materialsModel.addRow(new Object[]{
                    material.itemName(),
                    material.quantity(),
                    material.rarity()
            });
        }
    }

    /**
     * Vacía el panel.
     */
    public void clear() {
        nameLabel.setText("Sin selección");
        metaLabel.setText(" ");
        defenseLabel.setText(" ");
        resistancesLabel.setText(" ");
        slotsLabel.setText(" ");
        costLabel.setText(" ");
        descriptionArea.setText("");
        skillsModel.setRowCount(0);
        materialsModel.setRowCount(0);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(2, 4, 2, 4);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addRow(header, constraints, 0, "Nombre", nameLabel);
        addRow(header, constraints, 1, "Datos", metaLabel);
        addRow(header, constraints, 2, "Defensa", defenseLabel);
        addRow(header, constraints, 3, "Resistencias", resistancesLabel);
        addRow(header, constraints, 4, "Ranuras", slotsLabel);
        addRow(header, constraints, 5, "Fabricación", costLabel);

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        addRow(header, constraints, 6, "Descripción", new JScrollPane(descriptionArea));
        return header;
    }

    private void addRow(JPanel panel, GridBagConstraints constraints, int row, String label, JComponent field) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        panel.add(field, constraints);
    }
}
