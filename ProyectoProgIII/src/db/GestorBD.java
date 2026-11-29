package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.TreeMap;

import javax.swing.ImageIcon;

import domain.Audio;
import domain.Catalogo;
import domain.Contenido;
import domain.Genero;
import domain.GeneroMusical;
import domain.Idioma;
import domain.Libro;
import domain.Musica;
import domain.Pelicula;
import domain.Serie;
import domain.Usuario;

public class GestorBD {

	//  ~~~~~~ CONSTANTES ~~~~~~

	private static final String URL_BD = "jdbc:sqlite:resources/db/berenjenas.db";
	private static final String IMG_DEFECTO = "resources/images/question-mark-transparent-grey-5.png";
	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern( "dd-MM-yyyy" );

	// ~~~~~~ CONEXIÓN ~~~~~~

	// ABRE CONEXIÓN CON BBDD
	
	public static Connection conectar() throws SQLException {
		Connection con = DriverManager.getConnection( URL_BD );
		Statement st = con.createStatement();
		st.execute( "PRAGMA foreign_keys = ON" ); //Hace que funcionen la FK
		st.close();
		return con;
	}
	

	// ~~~~~~ CARGA DE LOS CONTENIDOS ~~~~~~

	// CARGA CADA CATEGORIA EN SU CATALOGO
	
	public static Catalogo cargarCatalogo() {
		Catalogo catalogo = new Catalogo();

		try ( Connection con = conectar() ) {
			cargarLibros( con, catalogo.getLibros() );
			cargarPeliculas( con, catalogo.getPeliculas() );
			cargarSeries( con, catalogo.getSeries() );
			cargarMusica( con, catalogo.getMusica() );
			cargarAudios( con, catalogo.getAudios() );
		}
		catch ( SQLException e ) {
			System.err.println( "Error al cargar la base de datos: " + e.getMessage() );
			e.printStackTrace();
		}

		return catalogo;
	}


	public static void cargarLibros( Connection con, TreeMap<Long, Contenido> mapa ) throws SQLException {
		String sql = "SELECT l.cod_li, l.titulo, l.autor, l.fecha_pub, g.nom_gen, i.nom_id, "
				+ "l.editorial, l.num_pag, l.ruta_img, l.cont_user, l.calif "
				+ "FROM libro l "
				+ "LEFT JOIN genero g ON l.cod_gen = g.cod_gen "
				+ "LEFT JOIN idioma i ON l.cod_id = i.cod_id";

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( sql ) ) {
			while ( rs.next() ) {
				Libro l = new Libro( rs.getLong( "cod_li" ), rs.getString( "titulo" ), rs.getString( "autor" ),
						leerGenero( rs.getString( "nom_gen" ) ), leerIdioma( rs.getString( "nom_id" ) ),
						leerFecha( rs.getString( "fecha_pub" ) ), rs.getString( "editorial" ), rs.getInt( "num_pag" ) );
				completar( l, rs );
				mapa.put( l.getCodIdent(), l );
			}
		}
	}


	public static void cargarPeliculas( Connection con, TreeMap<Long, Contenido> mapa ) throws SQLException {
		String sql = "SELECT p.cod_pe, p.titulo, p.autor, p.fecha_pub, p.duracion, g.nom_gen, i.nom_id, "
				+ "p.distribuidor, p.ruta_img, p.cont_user, p.calif "
				+ "FROM pelicula p "
				+ "LEFT JOIN genero g ON p.cod_gen = g.cod_gen "
				+ "LEFT JOIN idioma i ON p.cod_id = i.cod_id";

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( sql ) ) {
			while ( rs.next() ) {
				Pelicula p = new Pelicula( rs.getLong( "cod_pe" ), rs.getString( "titulo" ), rs.getString( "autor" ),
						leerGenero( rs.getString( "nom_gen" ) ), leerIdioma( rs.getString( "nom_id" ) ),
						leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ), rs.getString( "distribuidor" ) );
				completar( p, rs );
				mapa.put( p.getCodIdent(), p );
			}
		}
	}


	public static void cargarSeries( Connection con, TreeMap<Long, Contenido> mapa ) throws SQLException {
		String sql = "SELECT s.cod_se, s.titulo, s.autor, s.fecha_pub, s.duracion, g.nom_gen, i.nom_id, "
				+ "s.distribuidor, s.ruta_img, s.cont_user, s.calif "
				+ "FROM serie s "
				+ "LEFT JOIN genero g ON s.cod_gen = g.cod_gen "
				+ "LEFT JOIN idioma i ON s.cod_id = i.cod_id";

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( sql ) ) {
			while ( rs.next() ) {
				Serie s = new Serie( rs.getLong( "cod_se" ), rs.getString( "titulo" ), rs.getString( "autor" ),
						leerGenero( rs.getString( "nom_gen" ) ), leerIdioma( rs.getString( "nom_id" ) ),
						leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ), rs.getString( "distribuidor" ) );
				completar( s, rs );
				mapa.put( s.getCodIdent(), s );
			}
		}
	}


	public static void cargarMusica( Connection con, TreeMap<Long, Contenido> mapa ) throws SQLException {
		String sql = "SELECT m.cod_mu, m.titulo, m.autor, m.fecha_pub, m.duracion, gm.nom_gen_mus, i.nom_id, "
				+ "m.ruta_img, m.cont_user, m.calif "
				+ "FROM musica m "
				+ "LEFT JOIN genero_musical gm ON m.cod_gen_mus = gm.cod_gen_mus "
				+ "LEFT JOIN idioma i ON m.cod_id = i.cod_id";

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( sql ) ) {
			while ( rs.next() ) {
				Musica m = new Musica( rs.getLong( "cod_mu" ), rs.getString( "titulo" ), rs.getString( "autor" ),
						leerGeneroMusical( rs.getString( "nom_gen_mus" ) ), leerIdioma( rs.getString( "nom_id" ) ),
						leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ) );
				completar( m, rs );
				mapa.put( m.getCodIdent(), m );
			}
		}
	}


	public static void cargarAudios( Connection con, TreeMap<Long, Contenido> mapa ) throws SQLException {
		String sql = "SELECT a.cod_au, a.titulo, a.autor, a.fecha_pub, a.duracion, g.nom_gen, i.nom_id, "
				+ "a.ruta_img, a.cont_user, a.calif "
				+ "FROM audio a "
				+ "LEFT JOIN genero g ON a.cod_gen = g.cod_gen "
				+ "LEFT JOIN idioma i ON a.cod_id = i.cod_id";

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( sql ) ) {
			while ( rs.next() ) {
				Audio a = new Audio( rs.getLong( "cod_au" ), rs.getString( "titulo" ), rs.getString( "autor" ),
						leerGenero( rs.getString( "nom_gen" ) ), leerIdioma( rs.getString( "nom_id" ) ),
						leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ) );
				completar( a, rs );
				mapa.put( a.getCodIdent(), a );
			}
		}
	}



	//Rellena lo que es común a las 5 categorías y no va en el constructor:
	//imagen de portada, número de usuarios y calificación media.

	private static void completar( Contenido c, ResultSet rs ) throws SQLException {
		c.setImgIcon( leerImagen( rs.getString( "ruta_img" ) ) );
		c.setContUser( rs.getInt( "cont_user" ) );
		c.setCalif( rs.getFloat( "calif" ) );
	}




	// ~~~~~~ CONVERSIONES DE TEXTO DE LA BD A OBJETOS DE JAVA ~~~~~~

	//La BBDD guarda los géneros en minúsculas ("terror") y el enum está en mayúsculas (TERROR).

	private static Genero leerGenero( String nombre ) {
		if ( nombre == null ) {
			return null;
		}
		try {
			return Genero.valueOf( nombre.trim().toUpperCase( Locale.ROOT ) );
		}
		catch ( IllegalArgumentException e ) {
			System.err.println( "Género desconocido en la BD: " + nombre );
			return null;
		}
	}

	private static GeneroMusical leerGeneroMusical( String nombre ) {
		if ( nombre == null ) {
			return null;
		}
		try {
			return GeneroMusical.valueOf( nombre.trim().toUpperCase( Locale.ROOT ) );
		}
		catch ( IllegalArgumentException e ) {
			System.err.println( "Género musical desconocido en la BD: " + nombre );
			return null;
		}
	}

	private static Idioma leerIdioma( String nombre ) {
		if ( nombre == null ) {
			return null;
		}
		try {
			return Idioma.valueOf( nombre.trim().toUpperCase( Locale.ROOT ) );
		}
		catch ( IllegalArgumentException e ) {
			System.err.println( "Idioma desconocido en la BD: " + nombre );
			return null;
		}
	}

		
	// Las fechas están guardadas como texto con formato dd-MM-yyyy.
	// Si una fecha está vacía o mal escrita se devuelve null en lugar de romper la carga.
	
	private static LocalDate leerFecha( String texto ) {
		if ( texto == null || texto.trim().isEmpty() ) {
			return null;
		}
		try {
			return LocalDate.parse( texto.trim(), FORMATO_FECHA );
		}
		catch ( DateTimeParseException e ) {
			System.err.println( "Fecha incorrecta en la BD: " + texto.trim() );
			return null;
		}
	}

	// Carga la portada. Si la ruta es null o el fichero no existe usa la imagen por defecto.

	private static ImageIcon leerImagen( String ruta ) {
		if ( ruta != null && !ruta.trim().isEmpty() ) {
			ImageIcon icono = new ImageIcon( ruta.trim() );
			if ( icono.getIconWidth() > 0 ) {
				return icono;
			}
			System.err.println( "No se encuentra la imagen: " + ruta.trim() );
		}
		return new ImageIcon( IMG_DEFECTO );
	}
	
	
	

	
	// ~~~~~~ Carga de los Usuarios ~~~~~
	
	public static TreeMap<Integer, Usuario> cargarUsuarios() {

		TreeMap<Integer, Usuario> usuarios = new TreeMap<Integer, Usuario>();

			try ( Connection con = conectar() ) {

				usuarios = cargarUsuariosSinContenido( con );

				for ( Usuario u : usuarios.values() ) {
					cargarContenidosUsuario( con, u );
					cargarFavoritosUsuario( con, u );
				}

				cargarAmistades( con, usuarios );

			} catch ( SQLException e ) {
				System.err.println( "Error al cargar los usuarios de la base de datos: " + e.getMessage() );
				e.printStackTrace();
			}

		return usuarios;

	}


	// Carga solo los datos básicos de cada usuario (código, nombre, imagen y descripción),
	// sin sus contenidos, favoritos ni amigos. Se usa en la pantalla de carga para poder ir
	// cargando los contenidos usuario a usuario y avanzar la barra de progreso.

	public static TreeMap<Integer, Usuario> cargarUsuariosSinContenido( Connection con ) throws SQLException {

		TreeMap<Integer, Usuario> usuarios = new TreeMap<Integer, Usuario>();

		try ( Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery( "SELECT * FROM usuario" ) ) {

			while ( rs.next() ) {

				int codigo = rs.getInt( "cod_usu" );
				String nomUsuario = rs.getString( "nom_usu" );
				ImageIcon img = leerImagen( rs.getString( "ruta_img" ) );
				String desc = rs.getString( "descripcion" );

				Usuario u = new Usuario( codigo, nomUsuario, img, desc );
				usuarios.put( codigo, u );
			}
		}

		return usuarios;
	}


	// Carga las amistades de la tabla amistad en el mapAmigos de cada usuario.
	// Se tiene que llamar cuando ya están cargados todos los usuarios, porque cada
	// amigo es un objeto Usuario del mapa. La amistad se guarda una sola vez en la BD
	// (ej: 4-1), así que se añade en los dos sentidos: 1 es amigo de 4 y 4 es amigo de 1.

	public static void cargarAmistades( Connection con, TreeMap<Integer, Usuario> usuarios ) throws SQLException {

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( "SELECT cod_usu_uno, cod_usu_dos FROM amistad" ) ) {

			while ( rs.next() ) {

				Usuario uno = usuarios.get( rs.getInt( "cod_usu_uno" ) );
				Usuario dos = usuarios.get( rs.getInt( "cod_usu_dos" ) );

				if ( uno != null && dos != null ) {
					uno.getMapAmigos().put( (long) dos.getCodigo(), dos );
					dos.getMapAmigos().put( (long) uno.getCodigo(), uno );
				}
			}
		}
	}


	// Devuelve cuántas filas tiene una tabla. Sirve para saber de antemano
	// cuánto hay que cargar y así calcular el máximo de la barra de progreso.

	public static int contarFilas( Connection con, String tabla ) throws SQLException {

		int filas = 0;

		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( "SELECT COUNT(*) FROM " + tabla ) ) {
			if ( rs.next() ) {
				filas = rs.getInt( 1 );
			}
		}

		return filas;
	}
	
	
	public static void cargarContenidosUsuario( Connection con, Usuario u ) throws SQLException {
		
		int codUsu = u.getCodigo();
		
		// Cargar Libros
		String queryLibros = """ 
				SELECT *
				FROM libro l LEFT JOIN genero g ON l.cod_gen = g.cod_gen LEFT JOIN idioma i ON l.cod_id = i.cod_id
				WHERE cod_li in( SELECT cod_li FROM tiene_libro WHERE cod_usu = 
				""" + codUsu + ");";
					
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryLibros ) ) {
			while ( rs.next() ) {
				Libro l = new Libro( rs.getLong( "cod_li" ), rs.getString( "titulo" ), rs.getString( "autor" ), leerGenero( rs.getString( "nom_gen" ) ), 
						leerIdioma( rs.getString( "nom_id" ) ), leerFecha( rs.getString( "fecha_pub" ) ), rs.getString( "editorial" ), rs.getInt( "num_pag" ) );
				completar( l, rs );
				u.getCatalogoUsuario().getLibros().put( l.getCodIdent() , l);
			}
		}
		
		
		// Cargar Audios
		String queryAudios = """ 
				SELECT *
				FROM audio a LEFT JOIN genero g ON a.cod_gen = g.cod_gen LEFT JOIN idioma i ON a.cod_id = i.cod_id
				WHERE cod_au in( SELECT cod_au FROM tiene_audio WHERE cod_usu =
				""" + codUsu + ");";
							
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryAudios ) ) {
			while ( rs.next() ) {
				Audio a = new Audio( rs.getLong( "cod_au" ), rs.getString( "titulo" ), rs.getString( "autor" ), leerGenero( rs.getString( "nom_gen" ) ), 
						leerIdioma( rs.getString( "nom_id" ) ), leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ) );
				completar( a, rs );
				u.getCatalogoUsuario().getAudios().put( a.getCodIdent() , a );
			}
		}
		
		
		// Cargar Películas
		String queryPelis = """ 
				SELECT *
				FROM pelicula p LEFT JOIN genero g ON p.cod_gen = g.cod_gen LEFT JOIN idioma i ON p.cod_id = i.cod_id
				where cod_pe in( SELECT cod_pe FROM tiene_peli WHERE cod_usu = 
				""" + codUsu + ");";			
				
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryPelis ) ) {
			while ( rs.next() ) {
				Pelicula p = new Pelicula( rs.getLong( "cod_pe" ), rs.getString( "titulo" ), rs.getString( "autor" ), leerGenero( rs.getString( "nom_gen" ) ), 
						leerIdioma( rs.getString( "nom_id" ) ), leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ), rs.getString( "distribuidor" ) );
				completar( p, rs );
				u.getCatalogoUsuario().getPeliculas().put( p.getCodIdent() , p );
			}
		}
		
		
		// Cargar Series
		String querySeries = """ 
				SELECT *
				FROM serie s LEFT JOIN genero g ON s.cod_gen = g.cod_gen LEFT JOIN idioma i ON s.cod_id = i.cod_id
				where cod_se in( SELECT cod_se FROM tiene_serie WHERE cod_usu = 
				""" + codUsu + ");";			
				
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( querySeries ) ) {
			while ( rs.next() ) {
				Serie s = new Serie( rs.getLong( "cod_se" ), rs.getString( "titulo" ), rs.getString( "autor" ), leerGenero( rs.getString( "nom_gen" ) ), 
						leerIdioma( rs.getString( "nom_id" ) ), leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ), rs.getString( "distribuidor" ) );
				completar( s, rs );
				u.getCatalogoUsuario().getSeries().put( s.getCodIdent() , s );
			}
		}
		
		
		// Cargar Musica
		String queryMusica = """ 
				SELECT *
				FROM musica m LEFT JOIN genero_musical g ON m.cod_gen_mus = g.cod_gen_mus LEFT JOIN idioma i ON m.cod_id = i.cod_id
				where cod_mu in( SELECT cod_mu FROM tiene_musica WHERE cod_usu = 
				""" + codUsu + ");";			
				
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryMusica ) ) {
			while ( rs.next() ) {
				Musica m = new Musica( rs.getLong( "cod_mu" ), rs.getString( "titulo" ), rs.getString( "autor" ), leerGeneroMusical( rs.getString( "nom_gen_mus" ) ), 
						leerIdioma( rs.getString( "nom_id" ) ), leerFecha( rs.getString( "fecha_pub" ) ), rs.getInt( "duracion" ) );
				completar( m, rs );
				u.getCatalogoUsuario().getMusica().put( m.getCodIdent() , m );
			}
		}
		
		
	}
	
	
	public static void cargarFavoritosUsuario( Connection con, Usuario u ) throws SQLException {
		
		int codUsu = u.getCodigo();
		
		// Libros
		String queryLibros = "SELECT cod_li FROM tiene_libro WHERE cod_usu =" + codUsu + " AND favorito = 'true'";
					
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryLibros ) ) {
			while ( rs.next() ) {
				u.getListaFavoritos().add( u.getCatalogoUsuario().getLibros().get( rs.getLong( "cod_li") ) );
			}
		}
		
		
		// Audios
		String queryAudios = "SELECT cod_au FROM tiene_audio WHERE cod_usu =" + codUsu + " AND favorito = 'true'";
		
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryAudios ) ) {
			while ( rs.next() ) {
				u.getListaFavoritos().add( u.getCatalogoUsuario().getAudios().get( rs.getLong( "cod_au") ) );
			}
		}
		
		
		// Peliculas
		String queryPelis = "SELECT cod_pe FROM tiene_peli WHERE cod_usu =" + codUsu + " AND favorito = 'true'";
		
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryPelis ) ) {
			while ( rs.next() ) {
				u.getListaFavoritos().add( u.getCatalogoUsuario().getPeliculas().get( rs.getLong( "cod_pe") ) );
			}
		}
		
		
		// Series
		String querySeries = "SELECT cod_se FROM tiene_serie WHERE cod_usu =" + codUsu + " AND favorito = 'true'";
		
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( querySeries ) ) {
			while ( rs.next() ) {
				u.getListaFavoritos().add( u.getCatalogoUsuario().getSeries().get( rs.getLong( "cod_se") ) );
			}
		}
		
		
		// Musica
		String queryMusica = "SELECT cod_mu FROM tiene_musica WHERE cod_usu =" + codUsu + " AND favorito = 'true'";
		
		try ( Statement st = con.createStatement(); ResultSet rs = st.executeQuery( queryMusica ) ) {
			while ( rs.next() ) {
				u.getListaFavoritos().add( u.getCatalogoUsuario().getMusica().get( rs.getLong( "cod_mu") ) );
			}
		}
		
		
	}
	
	
	// ~~~~~~ GUARDAR CONTENIDOS EN LA COLECCIÓN DE UN USUARIO ~~~~~~
	
	// Guarda en la BD que el usuario tiene el contenido en su colección (tabla tiene_libro,
	// tiene_peli...) con la fecha de hoy, y suma 1 al número de usuarios que tienen ese
	// contenido (columna cont_user). Se hace en una transacción: o se guardan las dos
	// cosas, o no se guarda ninguna.
	
	public static void anyadirContenidoUsuario( Usuario u, Contenido c ) throws SQLException {
		
		String tablaTiene;
		String tablaContenido;
		String columnaCodigo;
		
		if ( c instanceof Libro ) {
			tablaTiene = "tiene_libro";
			tablaContenido = "libro";
			columnaCodigo = "cod_li";
		}
		else if ( c instanceof Pelicula ) {
			tablaTiene = "tiene_peli";
			tablaContenido = "pelicula";
			columnaCodigo = "cod_pe";
		}
		else if ( c instanceof Serie ) {
			tablaTiene = "tiene_serie";
			tablaContenido = "serie";
			columnaCodigo = "cod_se";
		}
		else if ( c instanceof Musica ) {
			tablaTiene = "tiene_musica";
			tablaContenido = "musica";
			columnaCodigo = "cod_mu";
		}
		else if ( c instanceof Audio ) {
			tablaTiene = "tiene_audio";
			tablaContenido = "audio";
			columnaCodigo = "cod_au";
		}
		else {
			throw new SQLException( "Tipo de contenido desconocido: " + c.getClass().getSimpleName() );
		}
		
		String sqlInsert = "INSERT INTO " + tablaTiene + " (cod_usu, " + columnaCodigo + ", fecha_anya, favorito) VALUES (?, ?, ?, 'false')";
		String sqlUpdate = "UPDATE " + tablaContenido + " SET cont_user = cont_user + 1 WHERE " + columnaCodigo + " = ?";
		
		try ( Connection con = conectar() ) {
			
			con.setAutoCommit( false );		// Empieza la transacción
			
			try ( PreparedStatement psInsert = con.prepareStatement( sqlInsert );
				  PreparedStatement psUpdate = con.prepareStatement( sqlUpdate ) ) {
				
				psInsert.setInt( 1, u.getCodigo() );
				psInsert.setLong( 2, c.getCodIdent() );
				psInsert.setString( 3, LocalDate.now().format( FORMATO_FECHA ) );
				psInsert.executeUpdate();
				
				psUpdate.setLong( 1, c.getCodIdent() );
				psUpdate.executeUpdate();
				
				con.commit();		// Se guardan los dos cambios
				
			} catch ( SQLException e ) {
				con.rollback();		// Si algo falla se deshace todo
				throw e;
			}
		}
	}
	
	public static String dosLetrasCos(String str) { //Coje las primeras dos letras del String
	    return str.length() < 2 ? str : str.substring(0, 2);
	}
	
	
	// ~~~~~~ ELIMINAR CONTENIDOS EN LA COLECCIÓN DE UN USUARIO ~~~~~~
	public static void eliminarContenidoUsuario( Usuario u, Contenido c ) throws SQLException {
		
		String nombreClase = c.getClass().getSimpleName().toLowerCase(); //Adquiere el nombre de la clase como String

		String tablaTiene = "tiene_" + nombreClase;
		if ( c instanceof Pelicula ) {
			tablaTiene = "tiene_peli";	// La tabla de películas se llama tiene_peli, no tiene_pelicula
		}
		String columnaCodigo = "cod_" + dosLetrasCos(nombreClase);
		
		String tablaContenido = nombreClase;
		
		String sqlDelete = "DELETE FROM " + tablaTiene + " WHERE cod_usu = ? AND " + columnaCodigo + " = ?";
		String sqlUpdate = "UPDATE " + tablaContenido + " SET cont_user = cont_user - 1 WHERE " + columnaCodigo + " = ? AND cont_user > 0";
		
		try ( Connection con = conectar() ) {
			
			con.setAutoCommit( false );		// Empieza la transacción
			
			try ( PreparedStatement psDelete = con.prepareStatement( sqlDelete );
				  PreparedStatement psUpdate = con.prepareStatement( sqlUpdate ) ) {
				
				psDelete.setInt( 1, u.getCodigo() );
				psDelete.setLong( 2, c.getCodIdent() );
				psDelete.executeUpdate();
				
				psUpdate.setLong( 1, c.getCodIdent() );
				psUpdate.executeUpdate();
				
				con.commit();		// Se guardan los dos cambios
				
			} catch ( SQLException e ) {
				con.rollback();		// Si algo falla se deshace todo
				throw e;
			}
		}
		
	}
	// ~~~~~~ ELIMINAR USUARIO DE LA BD ~~~~~~

		public static void eliminarUsuario( Usuario u ) throws SQLException {
			int codUsu = u.getCodigo();

			String[] restarContadores = {
				"UPDATE libro SET cont_user = cont_user - 1 WHERE cont_user > 0 AND cod_li IN (SELECT cod_li FROM tiene_libro WHERE cod_usu = ?)",
				"UPDATE pelicula SET cont_user = cont_user - 1 WHERE cont_user > 0 AND cod_pe IN (SELECT cod_pe FROM tiene_peli WHERE cod_usu = ?)",
				"UPDATE serie SET cont_user = cont_user - 1 WHERE cont_user > 0 AND cod_se IN (SELECT cod_se FROM tiene_serie WHERE cod_usu = ?)",
				"UPDATE musica SET cont_user = cont_user - 1 WHERE cont_user > 0 AND cod_mu IN (SELECT cod_mu FROM tiene_musica WHERE cod_usu = ?)",
				"UPDATE audio SET cont_user = cont_user - 1 WHERE cont_user > 0 AND cod_au IN (SELECT cod_au FROM tiene_audio WHERE cod_usu = ?)"
			};

			String[] borrarRelaciones = {
				"DELETE FROM tiene_libro WHERE cod_usu = ?",
				"DELETE FROM tiene_peli WHERE cod_usu = ?",
				"DELETE FROM tiene_serie WHERE cod_usu = ?",
				"DELETE FROM tiene_musica WHERE cod_usu = ?",
				"DELETE FROM tiene_audio WHERE cod_usu = ?"
			};

			String sqlAmistad = "DELETE FROM amistad WHERE cod_usu_uno = ? OR cod_usu_dos = ?";
			String sqlUsuario = "DELETE FROM usuario WHERE cod_usu = ?";

			try ( Connection con = conectar() ) {
				con.setAutoCommit( false );

				try {
					for ( String sql : restarContadores ) {
						try ( PreparedStatement ps = con.prepareStatement( sql ) ) {
							ps.setInt( 1, codUsu );
							ps.executeUpdate();
						}
					}

					for ( String sql : borrarRelaciones ) {
						try ( PreparedStatement ps = con.prepareStatement( sql ) ) {
							ps.setInt( 1, codUsu );
							ps.executeUpdate();
						}
					}

					try ( PreparedStatement ps = con.prepareStatement( sqlAmistad ) ) {
						ps.setInt( 1, codUsu );
						ps.setInt( 2, codUsu );
						ps.executeUpdate();
					}

					try ( PreparedStatement ps = con.prepareStatement( sqlUsuario ) ) {
						ps.setInt( 1, codUsu );
						ps.executeUpdate();
					}

					con.commit();

				} catch ( SQLException e ) {
					con.rollback();
					throw e;
				}
			}
		}

}