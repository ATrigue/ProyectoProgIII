package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import db.GestorBD;
import domain.Audio;
import domain.Contenido;
import domain.Musica;
import domain.Usuario;

//Ventana que se abre con el botón "Eliminar de Mi Colección" de cada sección.
//Muestra los contenidos de esa sección que el usuario ya tiene, deja elegir
//uno o varios y los elimina de la base de datos y de la colección del usuario.

public class VentanaEliminarColeccion extends JDialog {

	private static final long serialVersionUID = 1L;

	private Usuario usuario;
	private TreeMap<Long, Contenido> coleccion;	// Colección del usuario SOLO de esta sección
	private JList<Contenido> lista;
	
	public VentanaEliminarColeccion( Usuario usuario, TreeMap<Long, Contenido> todos, TreeMap<Long, Contenido> coleccion, String nombreSeccion ) {
		
		this.usuario = usuario;
		this.coleccion = coleccion;
		
		setTitle( "Eliminar de mi colección - " + nombreSeccion );
		setModal( true );	// Mientras esté abierta no se puede usar la ventana principal
		setSize( 450, 500 );
		setLocationRelativeTo( null );
		setDefaultCloseOperation( DISPOSE_ON_CLOSE );

		JPanel panelPrincipal = new JPanel( new BorderLayout( 0, 10 ) );
		panelPrincipal.setBorder( BorderFactory.createEmptyBorder( 10, 15, 10, 15 ) );
		add( panelPrincipal );
		
		// ----LISTA CON LOS CONTENIDOS QUE EL USUARIO YA TIENE
		DefaultListModel<Contenido> modelo = new DefaultListModel<Contenido>();
		TreeMap<Long, ImageIcon> iconos = new TreeMap<Long, ImageIcon>();	// Portadas ya escaladas, para no escalarlas cada vez que se pinta la lista

		for ( Contenido c : todos.values() ) {
			if ( coleccion.containsKey( c.getCodIdent() ) ) {
				modelo.addElement( c );
				iconos.put( c.getCodIdent(), escalarPortada( c ) );
			}
		}
		
		lista = new JList<Contenido>( modelo );
		lista.setSelectionMode( ListSelectionModel.MULTIPLE_INTERVAL_SELECTION );	// Se pueden elegir varios con Ctrl o Shift

		// Renderer para que cada fila muestre la portada, el título y el autor
		lista.setCellRenderer( new DefaultListCellRenderer() {

			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent( JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus ) {

				JLabel label = (JLabel) super.getListCellRendererComponent( list, value, index, isSelected, cellHasFocus );
				Contenido c = (Contenido) value;

				label.setText( c.getTitulo() + "  -  " + c.getAutorDirector() );
				label.setIcon( iconos.get( c.getCodIdent() ) );
				label.setIconTextGap( 10 );
				label.setBorder( BorderFactory.createEmptyBorder( 4, 4, 4, 4 ) );

				return label;
			}
		});

		panelPrincipal.add( new JScrollPane( lista ), BorderLayout.CENTER );
		
		// ----TEXTO DE ARRIBA
		JLabel labelInfo;
		if ( modelo.isEmpty() ) {
			labelInfo = new JLabel( "No tienes ningún contenido de " + nombreSeccion + " en tu colección." );
		}
		else {
			labelInfo = new JLabel( "Elige lo que quieras eliminar (Ctrl + clic para elegir varios):" );
		}
		panelPrincipal.add( labelInfo, BorderLayout.NORTH );
		
		// ----BOTONES
		JPanel panelBotones = new JPanel( new FlowLayout( FlowLayout.RIGHT ) );

		JButton botonCancelar = new JButton( "Cancelar" );
		JButton botonEliminar = new JButton( "Eliminar" );
		botonEliminar.setEnabled( !modelo.isEmpty() );

		botonCancelar.addActionListener( new ActionListener() {
			@Override
			public void actionPerformed( ActionEvent e ) {
				dispose();
			}
		});

		botonEliminar.addActionListener( new ActionListener() {
			@Override
			public void actionPerformed( ActionEvent e ) {
				eliminarSeleccionados();
			}
		});

		panelBotones.add( botonCancelar );
		panelBotones.add( botonEliminar );
		panelPrincipal.add( panelBotones, BorderLayout.SOUTH );

		
		setVisible( true );
	}
	
	// Elimina de la BD cada contenido seleccionado y lo quita de la colección del usuario
	private void eliminarSeleccionados() {
		
		List<Contenido> seleccionados = lista.getSelectedValuesList();
		
		if ( seleccionados.isEmpty() ) {
			JOptionPane.showMessageDialog( this, "No has seleccionado ningún contenido.", "Eliminar de mi colección", JOptionPane.WARNING_MESSAGE );
			return;
		}
		
		int eliminados = 0;
		
		try {
			for ( Contenido c : seleccionados ) {
				GestorBD.eliminarContenidoUsuario( usuario, c );		
				coleccion.remove( c.getCodIdent() );			
				c.decrementaContUser();								
				eliminados++;
			}

			JOptionPane.showMessageDialog( this, "Se han eliminado " + eliminados + " contenido(s) de tu colección.", "Eliminar de mi colección", JOptionPane.INFORMATION_MESSAGE );
			dispose();

		} catch ( SQLException ex ) {
			System.err.println( "Error al eliminar de la colección: " + ex.getMessage() );
			ex.printStackTrace();
			JOptionPane.showMessageDialog( this, "No se ha podido eliminar de la base de datos:\n" + ex.getMessage()
					+ "\n\nSe han eliminado " + eliminados + " contenido(s) antes del error.", "Error", JOptionPane.ERROR_MESSAGE );
			dispose();
		}
		
	}
	
	
	// Portada pequeña para la lista (música y audio son cuadradas, el resto rectangulares)
		private ImageIcon escalarPortada( Contenido c ) {

			ImageIcon img = c.getImgIcon();
			if ( img == null || img.getIconWidth() <= 0 ) {
				return null;
			}

			Image imgEscalada;
			if ( c instanceof Musica || c instanceof Audio ) {
				imgEscalada = img.getImage().getScaledInstance( 45, 45, Image.SCALE_SMOOTH );
			}
			else {
				imgEscalada = img.getImage().getScaledInstance( 40, 55, Image.SCALE_SMOOTH );
			}
			return new ImageIcon( imgEscalada );
		}

}
