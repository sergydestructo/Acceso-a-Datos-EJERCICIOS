package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.ArmorCatalogService;
import com.gestorarmadurasmh.service.dto.ArmorSetDetail;
import com.gestorarmadurasmh.service.dto.ArmorSetSummary;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.TableRowSorter;

/**
 * Panel con el listado de conjuntos de armadura y su detalle.
 */
public final class ArmorSetsPanel extends JPanel implements ArmorSetView, Reloadable {

    private final ArmorSetTableModel tableModel = new ArmorSetTableModel();
    private final JTable table = new JTable(tableModel);
    private final ArmorSetDetailPanel detailPanel = new ArmorSetDetailPanel();
    private final ArmorSetPresenter presenter;

    /**
     * @param service servicios de consulta de armaduras
     * @param status  salida de estado
     */
    public ArmorSetsPanel(ArmorCatalogService service, StatusReporter status) {
        this.presenter = new ArmorSetPresenter(this, service, status);
        setLayout(new BorderLayout(8, 8));
        add(new JLabel("Selecciona un conjunto para ver sus bonificaciones y piezas."), BorderLayout.NORTH);

        table.setRowSorter(new TableRowSorter<>(tableModel));
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                presenter.selectSet(tableModel.getAt(row).id());
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(table), new JScrollPane(detailPanel));
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void showSets(List<ArmorSetSummary> sets) {
        tableModel.setSets(sets);
    }

    @Override
    public void showDetail(ArmorSetDetail detail) {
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
     * @return panel de detalle, para conectar la selección de piezas con otras pestañas
     */
    public ArmorSetDetailPanel getDetailPanel() {
        return detailPanel;
    }
}
