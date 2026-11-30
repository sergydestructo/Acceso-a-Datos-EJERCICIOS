package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.domain.enums.Language;
import com.gestorarmadurasmh.service.LanguageContext;
import com.gestorarmadurasmh.service.ReferenceDataService;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Ventana principal con navegación por pestañas y selector de idioma.
 */
public final class MainFrame extends JFrame {

    private final LanguageContext languageContext;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusLabel = new JLabel("Listo");
    private final List<Reloadable> catalogPanels = new ArrayList<>();

    /**
     * Crea la ventana principal con todas sus secciones.
     *
     * @param bootstrap proveedor de servicios y contexto
     */
    public MainFrame(AppBootstrap bootstrap) {
        super("Gestor de Armaduras - Monster Hunter Wilds");
        this.languageContext = bootstrap.getLanguageContext();
        StatusReporter status = statusLabel::setText;

        ArmorSetsPanel setsPanel = new ArmorSetsPanel(bootstrap.getArmorCatalogService(), status);
        ArmorPiecesPanel piecesPanel = new ArmorPiecesPanel(bootstrap.getArmorCatalogService(),
                bootstrap.getReferenceDataService(), status);
        CharmsPanel charmsPanel = new CharmsPanel(bootstrap.getCharmCatalogService(),
                bootstrap.getReferenceDataService(), status);
        SyncPanel syncPanel = new SyncPanel(bootstrap.getSyncService(), status, this::reloadCatalogs);

        setsPanel.getDetailPanel().onPieceSelected(armorPieceId -> {
            tabs.setSelectedComponent(piecesPanel);
            piecesPanel.showPieceDetail(armorPieceId);
        });

        tabs.addTab("Conjuntos", setsPanel);
        tabs.addTab("Piezas", piecesPanel);
        tabs.addTab("Amuletos", charmsPanel);
        tabs.addTab("Sincronización", syncPanel);
        catalogPanels.add(setsPanel);
        catalogPanels.add(piecesPanel);
        catalogPanels.add(charmsPanel);

        JComboBox<Language> languageCombo = new JComboBox<>(Language.values());
        languageCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Language language) {
                    setText(language == Language.ES ? "Español" : "English");
                }
                return this;
            }
        });
        languageCombo.addActionListener(event -> {
            Language selected = (Language) languageCombo.getSelectedItem();
            if (selected != null) {
                languageContext.setLanguage(selected);
                reloadCatalogs();
                status.report("Idioma activo: " + selected.getCode());
            }
        });

        JPanel languagePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        languagePanel.add(new JLabel("Idioma:"));
        languagePanel.add(languageCombo);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.WEST);

        setLayout(new BorderLayout(8, 8));
        add(languagePanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        reloadCatalogs();
        SwingUtilities.invokeLater(() -> offerInitialSync(bootstrap.getReferenceDataService(), syncPanel));
    }

    private void reloadCatalogs() {
        catalogPanels.forEach(Reloadable::reload);
    }

    private void offerInitialSync(ReferenceDataService referenceService, SyncPanel syncPanel) {
        boolean empty;
        try {
            empty = referenceService.listSkills().isEmpty();
        } catch (RuntimeException e) {
            UiErrors.log(e);
            statusLabel.setText("No se pudo comprobar si hay datos locales");
            return;
        }
        if (!empty) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "No hay datos locales. ¿Sincronizar ahora desde la API?",
                "Sincronización inicial",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            tabs.setSelectedComponent(syncPanel);
            syncPanel.startSync(false);
        } else {
            statusLabel.setText("Sin datos: sincroniza desde la pestaña Sincronización");
        }
    }
}
