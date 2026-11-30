package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.service.dto.NamedOption;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/**
 * Renderizador de opciones de habilidad para combos Swing.
 */
public final class NamedOptionRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof NamedOption option) {
            setText(option.name());
        }
        return this;
    }
}
