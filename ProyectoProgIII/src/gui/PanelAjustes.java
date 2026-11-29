package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

public class PanelAjustes {

    // Guardamos si el modo oscuro esta puesto o no
    public static boolean modoOscuroActivo = false;
    public static float tamanoFuente = 12;

   public static JPanel crearPanelAjustes(JTabbedPane panelPestanas) {
        JPanel panelAjustes = new JPanel(new BorderLayout());

        // Contenedor vertical para las filas de ajustes
        JPanel listaAjustes = new JPanel();
        listaAjustes.setLayout(new BoxLayout(listaAjustes, BoxLayout.Y_AXIS));
        listaAjustes.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // --- FILA 1: MODO OSCURO ---
        JPanel filaModoOscuro = new JPanel(new BorderLayout());
        filaModoOscuro.setMaximumSize(new Dimension(400, 35)); // Limita el ancho para que no quede lejísimos

        JLabel labelModoOscuro = new JLabel("Modo Oscuro");
        JCheckBox modoOscuro = new JCheckBox();
        modoOscuro.setSelected(modoOscuroActivo);

        modoOscuro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modoOscuroActivo = modoOscuro.isSelected();

                if (modoOscuro.isSelected()) {
                    // Modo Oscuro
                    for (int i = 0; i < panelPestanas.getTabCount(); i++) {
                        Component comp = panelPestanas.getComponentAt(i);
                        aplicarColorInterno(comp, Color.DARK_GRAY, Color.WHITE);
                    }

                } else {
                    // Modo Claro
                    for (int i = 0; i < panelPestanas.getTabCount(); i++) {
                        Component comp = panelPestanas.getComponentAt(i);
                        aplicarColorInterno(comp, Color.WHITE, Color.BLACK);
                    }
                }

                panelPestanas.repaint();
            }
        });

        filaModoOscuro.add(labelModoOscuro, BorderLayout.WEST);
        filaModoOscuro.add(modoOscuro, BorderLayout.EAST);

        // --- FILA 2: TAMAÑO DE FUENTE ---
        JPanel filaFuente = new JPanel(new BorderLayout());
        filaFuente.setMaximumSize(new Dimension(400, 35));
        filaFuente.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel labelFuente = new JLabel("Tamaño de fuente");
        JComboBox<String> comboFuente = new JComboBox<>(new String[] { "Pequeña", "Normal", "Grande" });
        comboFuente.setSelectedIndex(1); // "Normal" seleccionada al inicio
        comboFuente.setFocusable(false);

        comboFuente.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int opcion = comboFuente.getSelectedIndex();
                if (opcion == 0) {
                    tamanoFuente = 11;
                } else if (opcion == 1) {
                    tamanoFuente = 12;
                } else {
                    tamanoFuente = 14;
                }

                // Aplicamos el nuevo tamaño de letra a todas las pestañas
                for (int i = 0; i < panelPestanas.getTabCount(); i++) {
                    Component comp = panelPestanas.getComponentAt(i);
                    aplicarFuenteInterna(comp, tamanoFuente);
                }

                panelPestanas.revalidate();
                panelPestanas.repaint();
            }
        });

        filaFuente.add(labelFuente, BorderLayout.WEST);
        filaFuente.add(comboFuente, BorderLayout.EAST);

        // Añadimos las filas al contenedor vertical y este arriba del panel principal
        filaModoOscuro.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaFuente.setAlignmentX(Component.LEFT_ALIGNMENT);

        listaAjustes.add(filaModoOscuro);
        listaAjustes.add(filaFuente);
        panelAjustes.add(listaAjustes, BorderLayout.NORTH);

        return panelAjustes;
    }
    // Mira si el modo oscuro esta activo y pinta el componente que se le pase
    public static void aplicarTemaActual(Component comp) {
        if (modoOscuroActivo) {
            aplicarColorInterno(comp, Color.DARK_GRAY, Color.WHITE);
            aplicarFuenteInterna(comp, tamanoFuente);
        } else {
            aplicarColorInterno(comp, Color.WHITE, Color.BLACK);
            aplicarFuenteInterna(comp, tamanoFuente);
        }
    }

 // Metodo auxiliar recursivo que cambia el color de todos los elementos dentro de la pestaña
    private static void aplicarColorInterno(Component comp, Color fondo, Color texto) {
        // Le cambiamos el fondo a cualquier componente siempre
        comp.setBackground(fondo);

        // Si es un JPanel se recorren los elementos internos
        if (comp instanceof JPanel) {
            JPanel panel = (JPanel) comp;
            for (Component hijo : panel.getComponents()) {
                aplicarColorInterno(hijo, fondo, texto);
            }
        } 
        // Si es un JScrollPane se cambia tambien el fondo de lo que lleva dentro
        else if (comp instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) comp;
            scroll.getViewport().setBackground(fondo);
            if (scroll.getViewport().getView() != null) {
                aplicarColorInterno(scroll.getViewport().getView(), fondo, texto);
            }
        }
        // Si es una JTable se cambia tambien el color de su cabecera
        else if (comp instanceof JTable) {
            JTable tabla = (JTable) comp;
            if (tabla.getTableHeader() != null) {
                tabla.getTableHeader().setBackground(fondo);
                tabla.getTableHeader().setForeground(texto);
            }
            comp.setForeground(texto);
        }
        // 
        else {
            comp.setForeground(texto);
        }
    }
 // Metodo auxiliar recursivo que cambia el tamaño de letra de todos los elementos
    private static void aplicarFuenteInterna(Component comp, float tamano) {
        if (comp.getFont() != null) {
            comp.setFont(comp.getFont().deriveFont(tamano));
        }

        // Si es un JPanel se recorren los elementos internos
        if (comp instanceof JPanel) {
            JPanel panel = (JPanel) comp;
            for (Component hijo : panel.getComponents()) {
                aplicarFuenteInterna(hijo, tamano);
            }
        }
        // Si es un JScrollPane se recorre lo que lleva dentro
        else if (comp instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) comp;
            if (scroll.getViewport().getView() != null) {
                aplicarFuenteInterna(scroll.getViewport().getView(), tamano);
            }
        }
        // Si es una JTable ajustamos tambien la cabecera y la altura de las filas
        else if (comp instanceof JTable) {
            JTable tabla = (JTable) comp;
            tabla.setRowHeight((int) tamano + 6);
            if (tabla.getTableHeader() != null && tabla.getTableHeader().getFont() != null) {
                Font fCabecera = tabla.getTableHeader().getFont();
                tabla.getTableHeader().setFont(fCabecera.deriveFont(tamano));
            }
        }
    }
    
}