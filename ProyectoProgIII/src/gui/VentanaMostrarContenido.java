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
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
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
	private ReproductorAudio reproductor;
	private JPanel panelContenedorAudio;
	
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
		scrollPane.setPreferredSize(new Dimension(scrollPane.getPreferredSize().width, 185)); //Limita el tamaño vertical del scrollpane (190 para que quepan las 10 filas)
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
		// Si el contenido es Musica o Audio, añadimos el panel de audio abajo
				if ( cont instanceof Musica || cont instanceof Audio ) {
					panelContenedorAudio = new JPanel(new BorderLayout());
					panelContenedorAudio.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));
					construirZonaAudio();
					panelDetalles.add(panelContenedorAudio, BorderLayout.SOUTH);
				}
		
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
				
				JPanel panelBase = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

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
	private String obtenerRutaAudio() {
		String ruta = null;
		if ( c instanceof Musica ) {
			ruta = ((Musica) c).getRutaAudio();
		} else if ( c instanceof Audio ) {
			ruta = ((Audio) c).getRutaAudio();
		}

		if ( ruta != null && !new File( ruta ).exists() ) {
			String rutaCorregida = limpiarRutaAudio( ruta );
			if ( new File( rutaCorregida ).exists() ) {
				return rutaCorregida;
			}
		}
		return ruta;
	}
	
	private String limpiarRutaAudio( String ruta ) {
		String carpeta = "resources/audio/";
		String nombreArchivo = ruta.substring( carpeta.length() );

		String prohibidos = ":/?*\"<>|\\";
		for ( char simbolo : prohibidos.toCharArray() ) {
			nombreArchivo = nombreArchivo.replace( simbolo, '_' );
		}

		return carpeta + nombreArchivo;
	}

	private void construirZonaAudio() {
		cerrarReproductor();
		panelContenedorAudio.removeAll();

		String ruta = obtenerRutaAudio();
		File archivoAudio = new File( ruta );

		if ( !archivoAudio.exists() ) {
			JPanel panelSinAudio = new JPanel( new FlowLayout( FlowLayout.CENTER, 12, 8 ) );
			panelSinAudio.setBorder( BorderFactory.createLineBorder( Color.GRAY ) );

			JLabel lblAviso = new JLabel( "Este contenido no tiene archivo de audio (.wav)." );
			JButton btnAnyadir = new JButton( "Añadir audio (.wav)" );
			btnAnyadir.setFocusable( false );

			btnAnyadir.addActionListener( new ActionListener() {
				@Override
				public void actionPerformed( ActionEvent e ) {
					seleccionarYGuardarAudio( ruta );
				}
			});

			panelSinAudio.add( lblAviso );
			panelSinAudio.add( btnAnyadir );
			panelContenedorAudio.add( panelSinAudio, BorderLayout.CENTER );
		} else {
			JPanel panelReproductor = new JPanel( new FlowLayout( FlowLayout.CENTER, 12, 8 ) );
			panelReproductor.setBorder( BorderFactory.createLineBorder( Color.GRAY ) );

			JButton btnPlayPause = new JButton( "Reproducir" );
			btnPlayPause.setFocusable( false );

			try {
				Runnable alTerminar = new Runnable() {
					@Override
					public void run() {
						btnPlayPause.setText( "Reproducir" );
					}
				};

				reproductor = new ReproductorAudio( ruta, alTerminar );

				btnPlayPause.addActionListener( new ActionListener() {
					@Override
					public void actionPerformed( ActionEvent e ) {
						if ( reproductor.isReproduciendo() ) {
							reproductor.pause();
							btnPlayPause.setText( "Reproducir" );
						} else {
							reproductor.play();
							btnPlayPause.setText( "Pausar" );
						}
					}
				});

				panelReproductor.add( btnPlayPause );
				panelContenedorAudio.add( panelReproductor, BorderLayout.CENTER );

			} catch ( Exception ex ) {
				JPanel panelError = new JPanel( new FlowLayout( FlowLayout.CENTER, 10, 8 ) );
				panelError.setBorder( BorderFactory.createLineBorder( Color.GRAY ) );
				panelError.add( new JLabel( "No se pudo reproducir el archivo de audio." ) );
				panelContenedorAudio.add( panelError, BorderLayout.CENTER );
			}
		}

		PanelAjustes.aplicarTemaActual( panelContenedorAudio );
		panelContenedorAudio.revalidate();
		panelContenedorAudio.repaint();
	}

	private void seleccionarYGuardarAudio( String rutaDestino ) {
		JFileChooser selector = new JFileChooser();
		selector.setDialogTitle( "Seleccionar archivo de audio (.wav)" );
		selector.setFileFilter( new FileNameExtensionFilter( "Archivos de audio WAV (*.wav)", "wav" ) );

		int opcion = selector.showOpenDialog( this );
		if ( opcion == JFileChooser.APPROVE_OPTION ) {
			File archivoOrigen = selector.getSelectedFile();

			if ( !ReproductorAudio.esArchivoWavValido( archivoOrigen ) ) {
				JOptionPane.showMessageDialog( this,
						"El archivo seleccionado no es un .wav válido.",
						"Formato no válido", JOptionPane.WARNING_MESSAGE );
				return;
			}

			File carpetaAudio = new File( "resources/audio" );
			if ( !carpetaAudio.exists() ) {
				carpetaAudio.mkdirs();
			}

			try {
				File archivoDestino = new File( rutaDestino );
				Files.copy( archivoOrigen.toPath(), archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING );

				JOptionPane.showMessageDialog( this, "Audio añadido correctamente.", "Audio añadido", JOptionPane.INFORMATION_MESSAGE );
				construirZonaAudio();

			} catch ( Exception ex ) {
				reintentarConNombreCorregido( archivoOrigen, rutaDestino );
			}
		}
	}
	
	private void reintentarConNombreCorregido( File archivoOrigen, String rutaDestino ) {
		String rutaCorregida = limpiarRutaAudio( rutaDestino );

		try {
			Files.copy( archivoOrigen.toPath(), new File( rutaCorregida ).toPath(), StandardCopyOption.REPLACE_EXISTING );
			JOptionPane.showMessageDialog( this, "Audio añadido correctamente.", "Audio añadido", JOptionPane.INFORMATION_MESSAGE );
			construirZonaAudio();
		} catch ( Exception ex ) {
			JOptionPane.showMessageDialog( this, "Error al guardar el audio:\n" + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE );
		}
	}

	
	private void cerrarReproductor() {
		if ( reproductor != null ) {
			reproductor.cerrar();
			reproductor = null;
		}
	}

	@Override
	public void dispose() {
		cerrarReproductor();
		super.dispose();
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
