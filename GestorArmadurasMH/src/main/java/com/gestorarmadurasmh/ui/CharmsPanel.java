package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.CharmCatalogService;
import com.gestorarmadurasmh.service.ReferenceDataService;
import com.gestorarmadurasmh.service.dto.CharmDetail;
import com.gestorarmadurasmh.service.dto.CharmSummary;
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
 * Panel de búsqueda de amuletos y detalle del amuleto seleccionado.
 */
public final class CharmsPanel extends JPanel implements CharmView, Reloadable {

    private static final NamedOption NO_SKILL = new NamedOption(-1, "Selecciona una habilidad");

    private final JComboBox<NamedOption> skillCombo = new JComboBox<>();
    private final CharmTableModel tableModel = new CharmTableModel();
    private final JTable table = new JTable(tableModel);
    private final CharmDetailPanel detailPanel = new CharmDetailPanel();
    private final CharmPresenter presenter;

    /**
     * @param charmService     servicios de consulta de amuletos
     * @param referenceService servicios de datos de referencia
     * @param status           salida de estado
     */
    public CharmsPanel(CharmCatalogService charmService, ReferenceDataService referenceService,
                       StatusReporter status) {
        this.presenter = new CharmPresenter(this, charmService, referenceService, status);
        setLayout(new BorderLayout(8, 8));

        skillCombo.setRenderer(new NamedOptionRenderer());
        JButton searchButton = new JButton("Buscar");
        searchButton.addActionListener(event -> presenter.search(selectedSkillId()));
        JButton allButton = new JButton("Ver todos");
        allButton.addActionListener(event -> presenter.loadCharms());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Habilidad:"));
        controls.add(skillCombo);
        controls.add(searchButton);
        controls.add(allButton);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(new JLabel("Sin selección se muestra el catálogo completo."));
        add(controls, BorderLayout.NORTH);

        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                presenter.selectCharm(tableModel.getAt(row).id());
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
    public void showCharms(List<CharmSummary> charms) {
        tableModel.setCharms(charms);
    }

    @Override
    public void showDetail(CharmDetail detail) {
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

    private int selectedSkillId() {
        NamedOption selected = (NamedOption) skillCombo.getSelectedItem();
        return selected == null ? -1 : selected.id();
    }
}
