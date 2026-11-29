package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

import domain.Audio;
import domain.Contenido;
import domain.Libro;
import domain.Musica;

public class VentanaMostrarContenido extends JFrame {
	private static final long serialVersionUID = 1L;
	public static final int ALTURA = 600;
	public static final int ANCHURA = 800;
	
	private Contenido c;
	
	public VentanaMostrarContenido(Contenido cont) {
		this.c = cont;
		
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(ANCHURA, ALTURA); //TAMAÑO PANTALLA
		setLocationRelativeTo(null);
		
		setTitle(c.getTitulo()); //TITULO VENTANA
		
		//Tabla de detalles que aparece al clickar en la portada de un contenido
		ModeloTabla modelo = new ModeloTabla();
		
		setLayout(new BorderLayout());
		
		JTable tabla = new JTable(modelo);
		JScrollPane scrollPane = new JScrollPane(tabla);
		scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, 190)); //Limita el tamaño vertical del scrollpane (190 para que quepan las 10 filas)
		tabla.setRowHeight(25);
		
		JPanel panelDetalles = new JPanel(new BorderLayout(5, 5));
		panelDetalles.add(scrollPane, BorderLayout.NORTH);
		
		//Imágenes de portada
		ImageIcon img = cont.getImgIcon();
		Image imgEs; 
		if ( cont instanceof Musica || cont instanceof Audio ) {
			imgEs = img.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH); //Escala las portadas
		}
		else {
			imgEs = img.getImage().getScaledInstance(250, 350, Image.SCALE_SMOOTH); //Escala las portadas
		}
		ImageIcon imgDatosEscalada = new ImageIcon(imgEs);
		JLabel portada = new JLabel(imgDatosEscalada);
		
		panelDetalles.add(portada);
		add(panelDetalles, BorderLayout.CENTER); 
		
		//Botón para volver
		JPanel panelBoton = new JPanel();
		JButton botonVolver = new JButton("Volver");
		
		botonVolver.addActionListener(new ActionListener() {   //Cierra la ventana actual
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		
		panelBoton.add(botonVolver);
		add(panelBoton, BorderLayout.SOUTH);
		
		//Aplica Modo Oscuro si esta activo
		PanelAjustes.aplicarTemaActual(this.getContentPane());
		
		setVisible(true); //SIEMPRE TRUE
		
		tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {
			
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				
				JPanel panelBase = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));

					JLabel lb = new JLabel();
					lb.setText(value.toString());

					panelBase.add(lb);
				
				JTableHeader header = table.getTableHeader();
				header.setBackground(Color.GRAY);
				header.setForeground(Color.WHITE);
				header.setFont(header.getFont().deriveFont(Font.BOLD));
				
				if (column == 0) panelBase.setBackground(Color.LIGHT_GRAY);
				
				return panelBase;
				
			}
		
		});
	}
	
	class ModeloTabla extends AbstractTableModel {

		private static final long serialVersionUID = 1L;
		
		@Override
		public int getRowCount() {
			if (c instanceof Libro) {
		        return 9;
		    }
		    return 10;
		}

		@Override
		public int getColumnCount() {
			return 2;
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			
			int row = rowIndex;
		    if (c instanceof Libro && rowIndex >= 6) {
		    	row = rowIndex + 1;
		    }
			
			if (columnIndex == 0) {
	            if (row == 0) 
	            	return "Código Identificativo";
	            else if (row == 1) 
	            	return "Titulo";
	            else if (row == 2)
	            	return "Autor(es)/Director(es)";
	            else if (row == 3) 
	            	return "Género";
	            else if (row == 4) 
	            	return "Idioma";
	            else if (row == 5) 
	            	return "Fecha de Publicación";
	            else if (row == 6) 
	            	return "Duración";
	            else if (row == 7)
	            	return "Fecha de Añadido";
	            else if (row == 8)
	            	return "Calificación media";
	            else return "Nº de usuarios";
			} else {
				if (row == 0) 
	            	return c.getCodIdent();
	            else if (row == 1) 
	            	return c.getTitulo();
	            else if (row == 2)
	            	return c.getAutorDirector();
	            else if (row == 3) {
	            	if (c instanceof Musica) {
	            		Musica m = (Musica) c;
	            		return m.getGenMus();    // HACE QUE EN EL CASO DE QUE SEA MUSICA, DIGA EL GENERO, SI NO SALÍA COMO NULL
	            	} else {
	            		return c.getGenero();
	            	}
	            }
	            else if (row == 4) 
	            	return c.getIdioma();
	            else if (row == 5) 
	            	return c.getFechaPub();
	            else if (row == 6) 
	            	return c.getDuracion();
	            else if (row == 7)
	            	return c.getFechaAnya();
	            else if (row == 8)
	            	return c.getCalif();
	            else return c.getContUser();
			}
		
		}
		
		@Override
			public String getColumnName(int column) {
				if (column == 0) return "DETALLES";
				else return "";
			}
	}
}
