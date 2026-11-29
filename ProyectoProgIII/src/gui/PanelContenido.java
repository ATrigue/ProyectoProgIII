package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import domain.Audio;
import domain.Contenido;
import domain.Genero;
import domain.Musica;
import domain.Usuario;

public abstract class PanelContenido extends JPanel {

	private static final long serialVersionUID = 1L;

	private TreeMap<Long, Contenido> mapaContenidos;   // SOLO los contenidos de esta categoría, ordenados por código
	private String tituloSeccion;
	private JPanel panelTarjetas;
	private JScrollPane scrollTarjetas;
	private JLabel etiquetaResultados;
	private static final int COLUMNAS = 6;   // TARJETAS POR FILA (CABEN EN LA VENTANA DE 800 DE ANCHO)

	// COMPONENTES DE BUSQUEDA Y FILTROS (ATRIBUTOS PARA PODER LEERLOS DESDE cargarTarjetas)
	private JTextField cajaBuscar;
	private JComboBox<String> comboGenero;
	private JComboBox<String> comboAnyo;
	private JComboBox<String> comboCalif;
	private JComboBox<String> comboOrden;
	private Object[] generos;   // GENEROS DE ESTA CATEGORIA, EN EL MISMO ORDEN QUE EN comboGenero (SIN CONTAR "Todos")


	// ~~~~~~ CONSTRUCTOR ~~~~~~

	protected PanelContenido(TreeMap<Long, Contenido> mapa, String nombreSeccion, Usuario usuarioIniciado) {
		super(new BorderLayout(0, 15));
		this.mapaContenidos = mapa;
		this.tituloSeccion = nombreSeccion + " populares esta semana";
		if ( nombreSeccion.equals( "Música" ) ) {
			this.tituloSeccion = nombreSeccion + " popular esta semana";
		}

		setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

		add(crearPanelNorte(), BorderLayout.NORTH);
		add(crearPanelSur(), BorderLayout.CENTER);
		JButton botonVerColeccion = new JButton("Ver Mi Colección");
		
		botonVerColeccion.addActionListener(new ActionListener() {  
			@Override
			public void actionPerformed(ActionEvent e) {
				
				if ( nombreSeccion.equals( "Libros" ) ) {
					new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.LIBROS );
				}
				else if ( nombreSeccion.equals( "Audios" ) ) {
					new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.AUDIOS );
				}
				else if ( nombreSeccion.equals( "Películas" ) ) {
					new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.PELICULAS );
				}
				else if ( nombreSeccion.equals( "Series" ) ) {
					new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.SERIES );
				}
				else if ( nombreSeccion.equals( "Música" ) ) {
					new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.MUSICA );
				}

			}
		});
		
//		JLabel lbVerColeccion = new JLabel( "Ver mi Colección", JLabel.CENTER );
//		lbVerColeccion.setFont( new Font( lbVerColeccion.getFont().getName(), lbVerColeccion.getFont().getStyle(), lbVerColeccion.getFont().getSize() + 6) );
//		lbVerColeccion.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );	
//		lbVerColeccion.addMouseListener(new MouseAdapter() {
//			// Para crear una ventana que muestre más contenidos añadidos recientemente.
//			public void mouseClicked(MouseEvent e) {
//				new VentanaVerMas( usuarioIniciado.getCatalogoUsuario(), VentanaVerMas.LIBROS );
//				}
//			});
//		
//		add( lbVerColeccion, BorderLayout.SOUTH );
		
		// BOTON PARA AÑADIR CONTENIDOS DE ESTA SECCION A LA COLECCION DEL USUARIO (SE GUARDA EN LA BD)
		JButton botonAnyadirColeccion = new JButton("Añadir a Mi Colección");
		
		botonAnyadirColeccion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				TreeMap<Long, Contenido> coleccion = obtenerColeccionUsuario( usuarioIniciado, nombreSeccion );
				if ( coleccion != null ) {
					// LA VENTANA ES MODAL: EL PROGRAMA ESPERA AQUI HASTA QUE SE CIERRA
					new VentanaAnyadirColeccion( usuarioIniciado, mapaContenidos, coleccion, nombreSeccion );
					cargarTarjetas();   // SE RECARGAN LAS TARJETAS POR SI HA CAMBIADO LA POPULARIDAD
				}
			}
		});
		
		// BOTON PARA ELIMINAR CONTENIDOS DE ESTA SECCION A LA COLECCION DEL USUARIO (SE GUARDA EN LA BD)
		JButton botonEliminarColeccion = new JButton("Eliminar de Mi Colección");
		
		botonEliminarColeccion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				TreeMap<Long, Contenido> coleccion = obtenerColeccionUsuario( usuarioIniciado, nombreSeccion );
				if ( coleccion != null ) {
					// LA VENTANA ES MODAL: EL PROGRAMA ESPERA AQUI HASTA QUE SE CIERRA
					new VentanaEliminarColeccion( usuarioIniciado, mapaContenidos, coleccion, nombreSeccion );
					cargarTarjetas();   // SE RECARGAN LAS TARJETAS POR SI HA CAMBIADO LA POPULARIDAD
				}
			}
		});
		
		// LOS DOS BOTONES UNO AL LADO DEL OTRO
		JPanel panelBotonesColeccion = new JPanel(new GridLayout(1, 2, 10, 0));
		panelBotonesColeccion.add( botonVerColeccion );
		panelBotonesColeccion.add( botonAnyadirColeccion );
		panelBotonesColeccion.add( botonEliminarColeccion );
		add( panelBotonesColeccion, BorderLayout.SOUTH );
	}
	
	
	// DEVUELVE EL MAPA DE LA COLECCION DEL USUARIO QUE CORRESPONDE A ESTA SECCION
	private TreeMap<Long, Contenido> obtenerColeccionUsuario( Usuario usuario, String nombreSeccion ) {
		
		if ( nombreSeccion.equals( "Libros" ) ) {
			return usuario.getCatalogoUsuario().getLibros();
		}
		else if ( nombreSeccion.equals( "Audios" ) ) {
			return usuario.getCatalogoUsuario().getAudios();
		}
		else if ( nombreSeccion.equals( "Películas" ) ) {
			return usuario.getCatalogoUsuario().getPeliculas();
		}
		else if ( nombreSeccion.equals( "Series" ) ) {
			return usuario.getCatalogoUsuario().getSeries();
		}
		else if ( nombreSeccion.equals( "Música" ) ) {
			return usuario.getCatalogoUsuario().getMusica();
		}
		return null;
	}


	// ~~~~~~ PANEL ZONA DE BUSQUEDA (ARRIBA) + FILTROS (DEBAJO) ~~~~~~

	private JPanel crearPanelNorte() {

		JPanel panelNorte = new JPanel(new BorderLayout());

		panelNorte.add(crearPanelBusqueda(), BorderLayout.NORTH);
		panelNorte.add(crearPanelFiltros(), BorderLayout.CENTER);

		return panelNorte;
	}

	private JPanel crearPanelBusqueda() {

		JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER));

		JLabel etiqueta = new JLabel("Buscar 🔍");
		cajaBuscar = new JTextField(20);

		// CADA VEZ QUE SE SUELTA UNA TECLA SE VUELVEN A CARGAR LAS TARJETAS CON EL TEXTO ESCRITO
		cajaBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				cargarTarjetas();
			}
		});

		panelBusqueda.add(etiqueta);
		panelBusqueda.add(cajaBuscar);

		return panelBusqueda;
	}

	private JPanel crearPanelFiltros() {

		JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));

		// CADA VEZ QUE SE CAMBIA UN DESPLEGABLE SE VUELVEN A CARGAR LAS TARJETAS
		ActionListener alCambiar = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				cargarTarjetas();
			}
		};

		// GENERO: LAS OPCIONES LAS DA getGeneros() (MUSICA LO SOBRESCRIBE CON SUS GENEROS MUSICALES)
		generos = getGeneros();
		comboGenero = new JComboBox<>();
		comboGenero.addItem("Todos");
		for (Object g : generos) {
			comboGenero.addItem(formatear(g.toString()));
		}

		// AÑO: SOLO LOS AÑOS QUE APARECEN EN ESTA CATEGORIA, DEL MAS RECIENTE AL MAS ANTIGUO
		TreeSet<Integer> anyos = new TreeSet<>();
		for (Contenido c : mapaContenidos.values()) {
			if (c.getFechaPub() != null) {
				anyos.add(c.getFechaPub().getYear());
			}
		}
		comboAnyo = new JComboBox<>();
		comboAnyo.addItem("Todos");
		for (Integer anyo : anyos.descendingSet()) {
			comboAnyo.addItem(String.valueOf(anyo));
		}

		// CALIFICACION MINIMA: LA POSICION EN EL DESPLEGABLE ES EL NUMERO DE ESTRELLAS MINIMO
		comboCalif = new JComboBox<>(new String[] { "Cualquiera", "1★ o más", "2★ o más", "3★ o más", "4★ o más", "5★" });

		// ORDEN (AQUI ENTRA LA POPULARIDAD)
		comboOrden = new JComboBox<>(new String[] { "Por defecto", "Más populares", "Mejor valorados", "Más recientes", "Título (A-Z)" });

		comboGenero.addActionListener(alCambiar);
		comboAnyo.addActionListener(alCambiar);
		comboCalif.addActionListener(alCambiar);
		comboOrden.addActionListener(alCambiar);

		// BOTON PARA QUITAR TODOS LOS FILTROS DE GOLPE
		JButton botonLimpiar = new JButton("Limpiar filtros");
		botonLimpiar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				limpiarFiltros();
			}
		});

		panelFiltros.add(new JLabel("Género:"));
		panelFiltros.add(comboGenero);
		panelFiltros.add(new JLabel("Año:"));
		panelFiltros.add(comboAnyo);
		panelFiltros.add(new JLabel("Calificación:"));
		panelFiltros.add(comboCalif);
		panelFiltros.add(new JLabel("Ordenar:"));
		panelFiltros.add(comboOrden);
		panelFiltros.add(botonLimpiar);

		return panelFiltros;
	}

	private void limpiarFiltros() {
		cajaBuscar.setText("");
		comboGenero.setSelectedIndex(0);
		comboAnyo.setSelectedIndex(0);
		comboCalif.setSelectedIndex(0);
		comboOrden.setSelectedIndex(0);
		cargarTarjetas();
	}


	// ~~~~~~ GENEROS (SE PUEDEN SOBRESCRIBIR EN LAS SUBCLASES) ~~~~~~

	// POR DEFECTO LOS CONTENIDOS USAN Genero. MUSICA USA GeneroMusical Y SOBRESCRIBE ESTOS DOS METODOS
	protected Object[] getGeneros() {
		return Genero.values();
	}

	protected Object getGeneroDe(Contenido c) {
		return c.getGenero();
	}

	// "HISTORICA" -> "Historica"
	private String formatear(String texto) {
		return texto.substring(0, 1).toUpperCase() + texto.substring(1).toLowerCase();
	}


	// ~~~~~~ PANEL CONTENIDO RECOMENDADO ~~~~~~

	private JPanel crearPanelSur() {

		JPanel panelSur = new JPanel(new BorderLayout(0, 15));

		JPanel panelCabecera = new JPanel(new BorderLayout());
		panelCabecera.add(new JLabel(tituloSeccion), BorderLayout.WEST);
		etiquetaResultados = new JLabel();
		panelCabecera.add(etiquetaResultados, BorderLayout.EAST);
		panelSur.add(panelCabecera, BorderLayout.NORTH);

		// LAS TARJETAS VAN EN UNA REJILLA DE COLUMNAS FIJAS (LAS FILAS SE AÑADEN SOLAS SEGUN HAGAN FALTA)
		panelTarjetas = new JPanel(new GridLayout(0, COLUMNAS, 10, 10));

		// LA REJILLA SE METE EN UN PANEL CON FlowLayout PARA QUE LAS TARJETAS NO SE ESTIREN
		// Y SE QUEDEN CENTRADAS ARRIBA AUNQUE HAYA POCOS RESULTADOS
		JPanel panelContenedor = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		panelContenedor.add(panelTarjetas);

		// SCROLL PARA PODER VER TODOS LOS CONTENIDOS AUNQUE NO QUEPAN EN LA VENTANA
		scrollTarjetas = new JScrollPane(panelContenedor);
		scrollTarjetas.setBorder(BorderFactory.createEmptyBorder());
		scrollTarjetas.getVerticalScrollBar().setUnitIncrement(20);   // SUBE LA VELOCIDAD DEL SCROLL
		panelSur.add(scrollTarjetas, BorderLayout.CENTER);

		cargarTarjetas();   // AL INICIO SE CARGAN TODOS (NO HAY NINGUN FILTRO PUESTO)

		return panelSur;
	}

	private void cargarTarjetas() {

		panelTarjetas.removeAll();

		// 1. RECORRE EL MAPA DE ESTA CATEGORIA Y SE QUEDA CON LOS QUE CUMPLEN LA BUSQUEDA Y TODOS LOS FILTROS
		//    (EL TREEMAP YA DEVUELVE LOS VALORES ORDENADOS POR CODIGO IDENTIFICATIVO)
		List<Contenido> lista = new ArrayList<>();
		for (Contenido c : mapaContenidos.values()) {
			if (cumpleFiltros(c)) {
				lista.add(c);
			}
		}

		// 2. LOS ORDENA SEGUN LO ELEGIDO EN "Ordenar"
		ordenar(lista);

		// 3. CREA UNA TARJETA POR CADA UNO (O UN MENSAJE SI NO HAY NINGUNO)
		//    SI HAY MENOS RESULTADOS QUE COLUMNAS, SE PONEN SOLO LAS COLUMNAS NECESARIAS PARA QUE QUEDEN CENTRADOS
		if (lista.isEmpty()) {
			panelTarjetas.setLayout(new GridLayout(1, 1));
			panelTarjetas.add(new JLabel("No se han encontrado resultados"));
		} else if (lista.size() < COLUMNAS) {
			panelTarjetas.setLayout(new GridLayout(0, lista.size(), 10, 10));
		} else {
			panelTarjetas.setLayout(new GridLayout(0, COLUMNAS, 10, 10));
		}
		for (Contenido c : lista) {
			panelTarjetas.add(crearTarjeta(c));
		}
		etiquetaResultados.setText(lista.size() + " resultado(s)");
		
		//Aplica El Modo oscuro si este etuviera activado
		PanelAjustes.aplicarTemaActual(panelTarjetas);

		panelTarjetas.revalidate();
		panelTarjetas.repaint();

		// AL CAMBIAR LA BUSQUEDA O LOS FILTROS SE VUELVE ARRIBA DEL TODO
		scrollTarjetas.getVerticalScrollBar().setValue(0);
	}

	// DEVUELVE true SI EL CONTENIDO PASA EL BUSCADOR Y TODOS LOS FILTROS. EN CUANTO FALLA UNO, DEVUELVE false
	private boolean cumpleFiltros(Contenido c) {

		// BUSCADOR: TITULO O AUTOR
		String t = cajaBuscar.getText().toLowerCase();
		boolean coincideTitulo = c.getTitulo().toLowerCase().contains(t);
		boolean coincideAutor = c.getAutorDirector().toLowerCase().contains(t);
		if (!coincideTitulo && !coincideAutor) {
			return false;
		}

		// GENERO (POSICION 0 = "Todos")
		int posGenero = comboGenero.getSelectedIndex();
		if (posGenero > 0) {
			Object generoElegido = generos[posGenero - 1];
			if (getGeneroDe(c) != generoElegido) {   // SON ENUMS, SE PUEDEN COMPARAR CON ==
				return false;
			}
		}

		// AÑO (POSICION 0 = "Todos")
		if (comboAnyo.getSelectedIndex() > 0) {
			int anyoElegido = Integer.parseInt((String) comboAnyo.getSelectedItem());
			if (c.getFechaPub() == null || c.getFechaPub().getYear() != anyoElegido) {
				return false;
			}
		}

		// CALIFICACION MINIMA (LA POSICION ES EL NUMERO DE ESTRELLAS; 0 = "Cualquiera")
		int estrellasMin = comboCalif.getSelectedIndex();
		if (estrellasMin > 0 && c.getCalif() < estrellasMin) {
			return false;
		}

		return true;
	}

	private void ordenar(List<Contenido> lista) {

		final int criterio = comboOrden.getSelectedIndex();
		if (criterio == 0) {
			return;   // "Por defecto": SE QUEDAN ORDENADOS POR CODIGO, COMO VIENEN DEL TREEMAP
		}

		Collections.sort(lista, new Comparator<Contenido>() {
			@Override
			public int compare(Contenido c1, Contenido c2) {
				switch (criterio) {
				case 1:   // MAS POPULARES PRIMERO (MAS USUARIOS LO TIENEN EN SU BIBLIOTECA)
					return Integer.compare(c2.getContUser(), c1.getContUser());
				case 2:   // MEJOR CALIFICACION PRIMERO
					return Float.compare(c2.getCalif(), c1.getCalif());
				case 3:   // MAS RECIENTES PRIMERO (LOS QUE NO TIENEN FECHA VAN AL FINAL)
					if (c1.getFechaPub() == null && c2.getFechaPub() == null) {
						return 0;
					} else if (c1.getFechaPub() == null) {
						return 1;
					} else if (c2.getFechaPub() == null) {
						return -1;
					}
					return c2.getFechaPub().compareTo(c1.getFechaPub());
				case 4:   // TITULO ALFABETICO
					return c1.getTitulo().compareToIgnoreCase(c2.getTitulo());
				default:
					return 0;
				}
			}
		});
	}

	// protected PARA QUE UNA SUBCLASE PUEDA SOBRESCRIBIRLA SI NECESITA UNA TARJETA DISTINTA
	protected JPanel crearTarjeta(Contenido c) {

		JPanel tarjeta = new JPanel(new BorderLayout(0, 5));
		tarjeta.setPreferredSize(new Dimension(105, 165));
		tarjeta.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));   // MANITO AL PASAR EL RATON

		// PORTADA
		JLabel portada; 
		if ( c instanceof Musica || c instanceof Audio ) {
			portada = new JLabel(escalar(c.getImgIcon(), 80, 80), SwingConstants.CENTER);
		}
		else {
			portada = new JLabel(escalar(c.getImgIcon(), 80, 110), SwingConstants.CENTER);
		}
		tarjeta.add(portada, BorderLayout.CENTER);

		// TITULO Y AUTOR
		JPanel panelTexto = new JPanel(new GridLayout(2, 1));
		panelTexto.setOpaque(false);
		panelTexto.add(new JLabel(c.getTitulo(), SwingConstants.CENTER));
		panelTexto.add(new JLabel(c.getAutorDirector(), SwingConstants.CENTER));
		tarjeta.add(panelTexto, BorderLayout.SOUTH);

		tarjeta.setToolTipText(c.getTitulo() + " - " + c.getAutorDirector());   // NOMBRE COMPLETO AL PASAR EL RATON

		// AL HACER CLICK EN LA TARJETA SE ABRE LA VENTANA CON LOS DATOS DEL CONTENIDO
		tarjeta.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				new VentanaMostrarContenido(c);
			}
		});

		return tarjeta;
	}

	private ImageIcon escalar(ImageIcon icono, int ancho, int alto) {
		if (icono == null || icono.getIconWidth() <= 0) {
			return null;   // SI LA IMAGEN QUE SE BUSCA NO EXISTE
		}
		return new ImageIcon(icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
	}
}
