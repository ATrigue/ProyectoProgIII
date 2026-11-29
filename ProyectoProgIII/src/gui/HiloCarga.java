package gui;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.TreeMap;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import db.GestorBD;
import domain.Catalogo;
import domain.Usuario;

// Hilo que carga los contenidos y los usuarios de la base de datos mientras
// se muestra la VentanaCarga. Así la ventana no se queda congelada y la barra
// de progreso puede ir avanzando. Cuando termina, cierra la pantalla de carga
// y abre la ventana principal del programa.

public class HiloCarga extends Thread {

	// Usuario con el que se inicia el programa (de momento siempre el 4)
	private static final int COD_USUARIO_INICIADO = 4;

	// Pausa entre cada paso de la carga, en milisegundos. Como la base de datos
	// todavía es pequeña, sin esta pausa la barra se llenaría casi al instante
	// y no se vería el progreso. Si se pone a 0 la carga va a velocidad real.
	private static final int PAUSA_MS = 300;

	private VentanaCarga ventanaCarga;
	private int progreso;

	public HiloCarga( VentanaCarga ventanaCarga ) {
		this.ventanaCarga = ventanaCarga;
		this.progreso = 0;
	}


	@Override
	public void run() {

		Catalogo catalogo = new Catalogo();
		TreeMap<Integer, Usuario> usuarios = new TreeMap<Integer, Usuario>();

		try ( Connection con = GestorBD.conectar() ) {

			// 1. Contamos cuántas filas hay que cargar para saber el máximo de la barra.
			//    Cada contenido, cada usuario y cada amistad cuentan como 1.
			ventanaCarga.actualizarProgreso( 0, "Conectando con la base de datos..." );

			int total = 0;
			String[] tablas = { "libro", "pelicula", "serie", "musica", "audio", "usuario", "amistad" };
			for ( int i = 0; i < tablas.length; i++ ) {
				total = total + GestorBD.contarFilas( con, tablas[i] );
			}
			if ( total == 0 ) {
				total = 1; // Para que la barra no tenga máximo 0 si la BD está vacía
			}
			ventanaCarga.setMaximo( total );
			pausa();

			// 2. Cargamos los contenidos, categoría a categoría
			ventanaCarga.actualizarProgreso( progreso, "Cargando libros..." );
			GestorBD.cargarLibros( con, catalogo.getLibros() );
			avanzar( catalogo.getLibros().size(), "Libros cargados" );

			ventanaCarga.actualizarProgreso( progreso, "Cargando películas..." );
			GestorBD.cargarPeliculas( con, catalogo.getPeliculas() );
			avanzar( catalogo.getPeliculas().size(), "Películas cargadas" );

			ventanaCarga.actualizarProgreso( progreso, "Cargando series..." );
			GestorBD.cargarSeries( con, catalogo.getSeries() );
			avanzar( catalogo.getSeries().size(), "Series cargadas" );

			ventanaCarga.actualizarProgreso( progreso, "Cargando música..." );
			GestorBD.cargarMusica( con, catalogo.getMusica() );
			avanzar( catalogo.getMusica().size(), "Música cargada" );

			ventanaCarga.actualizarProgreso( progreso, "Cargando audios..." );
			GestorBD.cargarAudios( con, catalogo.getAudios() );
			avanzar( catalogo.getAudios().size(), "Audios cargados" );

			// 3. Cargamos los usuarios, y después los contenidos y favoritos de cada uno
			ventanaCarga.actualizarProgreso( progreso, "Cargando usuarios..." );
			usuarios = GestorBD.cargarUsuariosSinContenido( con );

			// No se muestra el nombre de cada usuario en la pantalla de carga por privacidad,
			// solo un mensaje general. La barra sí avanza con cada usuario cargado.
			for ( Usuario u : usuarios.values() ) {
				GestorBD.cargarContenidosUsuario( con, u );
				GestorBD.cargarFavoritosUsuario( con, u );
				avanzar( 1, "Cargando usuarios..." );
			}

			// 4. Cargamos las amistades. Tiene que ser lo último porque necesita
			//    que todos los usuarios estén ya cargados.
			ventanaCarga.actualizarProgreso( progreso, "Cargando amistades..." );
			GestorBD.cargarAmistades( con, usuarios );
			avanzar( GestorBD.contarFilas( con, "amistad" ), "Amistades cargadas" );

			ventanaCarga.actualizarProgreso( total, "¡Carga completada!" );
			pausa();

		} catch ( SQLException e ) {
			System.err.println( "Error al cargar la base de datos: " + e.getMessage() );
			e.printStackTrace();
			mostrarErrorYSalir( e.getMessage() );
			return;
		}

		abrirVentanaPrincipal( catalogo, usuarios );
	}


	// Suma "cantidad" al progreso, actualiza la barra y hace una pequeña pausa
	private void avanzar( int cantidad, String mensaje ) {
		progreso = progreso + cantidad;
		ventanaCarga.actualizarProgreso( progreso, mensaje );
		pausa();
	}


	private void pausa() {
		try {
			Thread.sleep( PAUSA_MS );
		} catch ( InterruptedException e ) {
			// Si se interrumpe el hilo simplemente seguimos con la carga
		}
	}


	// La ventana principal se crea en el hilo de eventos de Swing (EDT)
	private void abrirVentanaPrincipal( Catalogo catalogo, TreeMap<Integer, Usuario> usuarios ) {
		SwingUtilities.invokeLater( new Runnable() {
			public void run() {
				Usuario usuarioIniciado = usuarios.get( COD_USUARIO_INICIADO );
				ventanaCarga.dispose();
				new Ventana( catalogo, usuarios, usuarioIniciado );
			}
		});
	}


	private void mostrarErrorYSalir( String mensajeError ) {
		SwingUtilities.invokeLater( new Runnable() {
			public void run() {
				JOptionPane.showMessageDialog( ventanaCarga,
						"No se ha podido cargar la base de datos:\n" + mensajeError,
						"Error de carga", JOptionPane.ERROR_MESSAGE );
				System.exit( 1 );
			}
		});
	}

}