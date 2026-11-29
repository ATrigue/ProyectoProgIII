package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

// Pantalla de carga que se muestra al iniciar el programa mientras
// el HiloCarga lee los contenidos y los usuarios de la base de datos.

public class VentanaCarga extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final int ANCHURA = 450;
	private static final int ALTURA = 280;
	private static final String RUTA_LOGO = "resources/images/berenjena.jpeg";

	private JProgressBar barraProgreso;
	private JLabel labelMensaje;

	public VentanaCarga() {
		setDefaultCloseOperation( EXIT_ON_CLOSE );
		setSize( ANCHURA, ALTURA );
		setLocationRelativeTo( null );
		setUndecorated( true ); // Sin barra de título, como una pantalla de carga normal
		setTitle( "Mediateca - Cargando" );

		JPanel panelPrincipal = new JPanel( new BorderLayout( 0, 15 ) );
		panelPrincipal.setBorder( BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder( Color.GRAY, 1 ),
				BorderFactory.createEmptyBorder( 20, 30, 20, 30 ) ) );
		add( panelPrincipal );

		// Parte de arriba: logo y título
		JPanel panelCabecera = new JPanel( new BorderLayout( 0, 10 ) );
		panelPrincipal.add( panelCabecera, BorderLayout.CENTER );

		ImageIcon logo = new ImageIcon( RUTA_LOGO );
		if ( logo.getIconWidth() > 0 ) {
			Image logoEscalado = logo.getImage().getScaledInstance( 100, 100, Image.SCALE_SMOOTH );
			JLabel labelLogo = new JLabel( new ImageIcon( logoEscalado ), SwingConstants.CENTER );
			panelCabecera.add( labelLogo, BorderLayout.CENTER );
		}

		JLabel labelTitulo = new JLabel( "Mediateca", SwingConstants.CENTER );
		labelTitulo.setFont( new Font( "SansSerif", Font.BOLD, 26 ) );
		panelCabecera.add( labelTitulo, BorderLayout.SOUTH );

		// Parte de abajo: mensaje de lo que se está cargando y la barra
		JPanel panelProgreso = new JPanel( new GridLayout( 2, 1, 0, 5 ) );
		panelPrincipal.add( panelProgreso, BorderLayout.SOUTH );

		labelMensaje = new JLabel( "Iniciando...", SwingConstants.CENTER );
		panelProgreso.add( labelMensaje );

		barraProgreso = new JProgressBar( 0, 100 );
		barraProgreso.setStringPainted( true ); // Muestra el porcentaje dentro de la barra
		panelProgreso.add( barraProgreso );

		setVisible( true );
	}


	// Los componentes de Swing solo se deben modificar desde el hilo de eventos de Swing (EDT).
	// Como estos métodos los llama el HiloCarga, usamos SwingUtilities.invokeLater para
	// que el cambio se haga en el EDT y no desde nuestro hilo.

	public void setMaximo( int maximo ) {
		SwingUtilities.invokeLater( new Runnable() {
			public void run() {
				barraProgreso.setMaximum( maximo );
			}
		});
	}

	public void actualizarProgreso( int valor, String mensaje ) {
		SwingUtilities.invokeLater( new Runnable() {
			public void run() {
				barraProgreso.setValue( valor );
				labelMensaje.setText( mensaje );
			}
		});
	}

}