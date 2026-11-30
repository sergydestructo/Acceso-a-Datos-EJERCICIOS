package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.ArmorCatalogService;
import com.gestorarmadurasmh.service.ReferenceDataService;
import com.gestorarmadurasmh.service.dto.ArmorPieceDetail;
import com.gestorarmadurasmh.service.dto.ArmorPieceSummary;
import com.gestorarmadurasmh.service.dto.NamedOption;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;

/**
 * Panel de búsqueda de piezas por habilidad y detalle de la pieza seleccionada.
 */
public final class ArmorPiecesPanel extends JPanel implements ArmorPieceView, Reloadable {

    private static final NamedOption NO_SKILL = new NamedOption(-1, "Selecciona una habilidad");

    private final JComboBox<NamedOption> skillCombo = new JComboBox<>();
    private final ArmorPieceTableModel tableModel = new ArmorPieceTableModel();
    private final JTable table = new JTable(tableModel);
    private final ArmorPieceDetailPanel detailPanel = new ArmorPieceDetailPanel();
    private final ArmorPiecePresenter presenter;

    /**
     * @param armorService    servicios de consulta de armaduras
     * @param referenceService servicios de datos de referencia
     * @param status          salida de estado
     */
    public ArmorPiecesPanel(ArmorCatalogService armorService, ReferenceDataService referenceService,
                            StatusReporter status) {
        this.presenter = new ArmorPiecePresenter(this, armorService, referenceService, status);
        setLayout(new BorderLayout(8, 8));

        skillCombo.setRenderer(new NamedOptionRenderer());
        JButton searchButton = new JButton("Buscar");
        searchButton.addActionListener(event -> presenter.search(selectedSkillId()));
        JButton clearButton = new JButton("Limpiar");
        clearButton.addActionListener(event -> {
            tableModel.setPieces(List.of());
            detailPanel.clear();
            skillCombo.setSelectedIndex(0);
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Habilidad:"));
        controls.add(skillCombo);
        controls.add(searchButton);
        controls.add(clearButton);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(new JLabel("Busca piezas por habilidad o ábrelas desde un conjunto."));
        add(controls, BorderLayout.NORTH);

        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                presenter.showPiece(tableModel.getAt(row).id());
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(table), new JScrollPane(detailPanel));
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void showSkills(List<NamedOption> skills) {
        int previousId = selectedSkillId();
        DefaultComboBoxModel<NamedOption> model = new DefaultComboBoxModel<>();
        model.addElement(NO_SKILL);
        skills.forEach(model::addElement);
        skillCombo.setModel(model);
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i).id() == previousId) {
                skillCombo.setSelectedIndex(i);
                return;
            }
        }
        skillCombo.setSelectedIndex(0);
    }

    @Override
    public void showPieces(List<ArmorPieceSummary> pieces) {
        tableModel.setPieces(pieces);
    }

    @Override
    public void showDetail(ArmorPieceDetail detail) {
        detailPanel.showDetail(detail);
    }

    @Override
    public void clearDetail() {
        detailPanel.clear();
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void reload() {
        presenter.reload();
    }

    /**
     * Muestra una pieza seleccionada desde otra pestaña.
     *
     * @param armorPieceId identificador de la pieza
     */
    public void showPieceDetail(int armorPieceId) {
        presenter.showPiece(armorPieceId);
    }

    private int selectedSkillId() {
        NamedOption selected = (NamedOption) skillCombo.getSelectedItem();
        return selected == null ? -1 : selected.id();
    }
}
