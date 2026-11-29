package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.concurrent.Flow;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import db.GestorBD;
import domain.Audio;
import domain.Catalogo;
import domain.Contenido;
import domain.Libro;
import domain.Musica;
import domain.Pelicula;
import domain.Serie;
import domain.Usuario;

public class VentanaEditarPerfil extends JDialog{
	
	private static final long serialVersionUID = 1L;
	public static final int ALTURA = 600;
	public static final int ANCHURA = 800;
	
	private PanelPerfil perfil;
	private Usuario usuario;
	private JTextField nomUsuario;
	private JTextArea descUsuario;
	private ImageIcon imgUsuario;
	
	private JButton modNombre;
	private JButton modDescYNom;
	private JButton modImg;
	
	private JButton botonContenidoFav;
	
	private JButton guardaryCerrar;
	private JButton cancelar;
	private boolean guardado = false;  //inicializo el guardado de los datos a falso
	
	private JPanel panelImagen;
	private JLabel labelImagen;
	
	private JLabel[] imagenes;
	private Contenido[] favoritoCategoria;
	
	
	public VentanaEditarPerfil(Frame parent, boolean modal) {
		//No puedo poner PanelPerfil porque es una clase con componente estatico-> tengo que poner un comp. de swing
		
		//----INVOCO AL CONSTRUCTOR PADRE
		super(parent, modal);
		this.usuario = PanelPerfil.UsuarioActual();
		
		//----EDITO EL TAMAÑO
		setSize(ANCHURA, ALTURA);
		setLocationRelativeTo(null);
		
		
		//----CREO EL PANEL PRINCIPAL---------------------------------------------------------------------------------
		JPanel panelEditar = new JPanel(new BorderLayout(0, 0));
		JPanel panelCentro = new JPanel(new BorderLayout(0, 30));
		
		JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
		
		
		//----CREO EL LABEL DE LA PARTE DE ARRIBA
		JLabel labelEditar = new JLabel("Editar perfil", SwingUtilities.CENTER);
		
		
		//----CAMBIO LA IMAGEN
		imgUsuario = new ImageIcon(perfil.getImgPerfil().getImage());
		labelImagen = new JLabel(imgUsuario);
		
		panelImagen = new JPanel(new BorderLayout(0, 0));
		panelImagen.setPreferredSize(new Dimension(150, 170));
		panelImagen.setBorder(BorderFactory.createLineBorder(Color.gray));
		
		//Le pongo un borde para que no se pegue a la izquierda
		panelImagen.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 15));
		panelImagen.add(labelImagen);
		
		panelNorte.add(panelImagen, BorderLayout.WEST);
		
		panelImagen.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );  // MANITO AL PASAR EL RATON POR ENCIMA
		
		
		//----CAMBIO EL NOMBRE Y LA DESCRIPCION
		JPanel panelDatos = new JPanel(new BorderLayout(10,  10));
		JPanel panelDatoUsuario = new JPanel(new BorderLayout(10,  10));
		JPanel panelBotones = new JPanel(new BorderLayout(10,  10));
		
		//Le pongo un borde para que no se pegue a la derecha
		panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 15));
		
		nomUsuario = new JTextField(perfil.getNomUsuario().getText());
		nomUsuario.setEditable(false);
		nomUsuario.setBorder(null);
		
		descUsuario = new JTextArea(perfil.getDescripcionUsuario().getText());
		descUsuario.setEditable(false);
		
		ImageIcon imgEditar = new ImageIcon("resources/images/lapiz_editar_perfil.png");
		Image imgesc = imgEditar.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		
		modNombre = new JButton(new ImageIcon(imgesc));
		modDescYNom = new JButton(new ImageIcon(imgesc));
		modDescYNom.setPreferredSize(new Dimension(20, 20));
		modDescYNom.setPreferredSize(new Dimension(105, 45));
		
		panelDatoUsuario.add(nomUsuario, BorderLayout.NORTH);
//		panelBotones.add(modNombre, BorderLayout.NORTH);
		panelDatoUsuario.add(descUsuario, BorderLayout.CENTER);
		panelBotones.add(modDescYNom, BorderLayout.CENTER);
		
		panelDatos.add(panelDatoUsuario, BorderLayout.CENTER);
		panelDatos.add(panelBotones, BorderLayout.EAST);
		
		
		//----CAMBIO LOS CONTENIDOS FAVORITOS
		JPanel panelSur = new JPanel(new BorderLayout(0,  10));
		
		JLabel labelContenido = new JLabel("-Contenido favorito-", SwingUtilities.CENTER);
		
		
		JPanel subpanelContenido = new JPanel(new GridLayout(1, 5, 10, 0));
		
		String [] categorias = {
				"Película", "Serie", "Libro", "Música", "Audio"
		};
		
		favoritoCategoria = new Contenido[5];
		
		for (Contenido favorito: usuario.getListaFavoritos()) {
			if (favorito instanceof Pelicula) {
				favoritoCategoria[0] = favorito;
			}
			if (favorito instanceof Serie) {
				favoritoCategoria[1] = favorito;
			}
			if (favorito instanceof Libro) {
				favoritoCategoria[2] = favorito;
			}
			if (favorito instanceof Musica) {
				favoritoCategoria[3] = favorito;
			}
			if (favorito instanceof Audio) {
				favoritoCategoria[4] = favorito;
			}
		}
		
		//Ahora visualizo estos contenidos favoritos
		imagenes = new JLabel[5];
		for (int i = 0; i < categorias.length; i++) {
			final int indiceColumna = i;
			JPanel columna = new JPanel(new BorderLayout(10, 0));
			
			columna.add(new JLabel(categorias[i], SwingUtilities.CENTER), BorderLayout.NORTH);
			
			//Si tiene algo como favorito
			ImageIcon img;
			if (favoritoCategoria[i] != null) {
				img = favoritoCategoria[i].getImgIcon();
			} else {
				img = new ImageIcon("resources/images/question-mark-transparent-grey-5.png");
			}
			
			Image imgEs = img.getImage().getScaledInstance(170, 200, Image.SCALE_SMOOTH);
			//Creo labels para poder añadirles un action listener
			imagenes[i] = new JLabel(new ImageIcon(imgEs));
			imagenes[i].setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
			
			//Action listener para las imagenes
			//Para no implementar todos los metodos con mouse listener, utilizo mouse adapter
			imagenes[i].addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					cambiarContenidoFav(indiceColumna);
				}
			});
			
			columna.add(imagenes[i], BorderLayout.CENTER);
			subpanelContenido.add(columna);
		}
		
		
		panelSur.add(labelContenido, BorderLayout.NORTH);
		panelSur.add(subpanelContenido, BorderLayout.CENTER);
		
		
		
		//----CREO EL BOTON DE GUARDAR LOS DATOS Y CERRAR LA PESTAÑA-----------------------------------------------------------------------
		JPanel panelGuardarCancelar = new JPanel(new FlowLayout(FlowLayout.CENTER));
		guardaryCerrar = new JButton("Guardar");
		guardaryCerrar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				guardado = true;
				dispose();
			}
		});
		panelGuardarCancelar.add(guardaryCerrar);
		
		
		//----BOTON CANCELAR
		cancelar = new JButton("Cancelar");
		cancelar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
				
			}
		});
		panelGuardarCancelar.add(cancelar);
		
		
		//----AÑADO TODO EN LA VENTANA--------------------------------------------------------------------------------
		panelNorte.add(panelDatos, BorderLayout.CENTER);
		
		panelCentro.add(panelNorte, BorderLayout.NORTH);
		panelCentro.add(panelSur, BorderLayout.CENTER);
		
		panelEditar.add(labelEditar, BorderLayout.NORTH);
		panelEditar.add(panelCentro, BorderLayout.CENTER);
		
		panelEditar.add(panelGuardarCancelar, BorderLayout.SOUTH);
		
		add(panelEditar);
		
		
		//----ACTION LISTENERS---------------------------------------------------------------------------------------
		modDescYNom.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				descUsuario.setEditable(true);
				nomUsuario.setText("");
				nomUsuario.setEditable(true);
				nomUsuario.setBackground(null);
				
			}
		});
		
		panelImagen.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				abrirExplorador();
			}
		});
		
		//Aplica Modo Oscuro si este esta activado
		PanelAjustes.aplicarTemaActual(this.getContentPane());
		
	}
	//----GETTERS Y SETTERS

	public boolean isGuardado() {
		return guardado;
	}

	public void setGuardado(boolean guardado) {
		this.guardado = guardado;
	}

	public JTextField getNomUsuario() {
		return nomUsuario;
	}

	public void setNomUsuario(JTextField nomUsuario) {
		this.nomUsuario = nomUsuario;
	}
	
	public JButton getModImg() {
		return modImg;
	}

	public void setModImg(JButton modImg) {
		this.modImg = modImg;
	}

	public ImageIcon getImgUsuario() {
		return imgUsuario;
	}

	public void setImgUsuario(ImageIcon imgUsuario) {
		this.imgUsuario = imgUsuario;
	}
	
	public JTextArea getDescUsuario() {
		return descUsuario;
	}

	public void setDescUsuario(JTextArea descUsuario) {
		this.descUsuario = descUsuario;
	}

	
	
	//----ABRIR EXPLORADOR ARCHIVOS
	private void abrirExplorador() {
		JFileChooser selector = new JFileChooser();
		
		//Abro la ventana de archivos para ver las imagenes
		int result = selector.showOpenDialog(this);  //this toma el valor de filechooser para abrir archivos
		
		if (result == JFileChooser.APPROVE_OPTION) {
			File archivoSeleccionadoUsu = selector.getSelectedFile();
			ImageIcon imgNueva = new ImageIcon(archivoSeleccionadoUsu.getAbsolutePath());
			
			//Redimensiono la imagen para que tome el mismo tamaño que el boton
			Image imgEscalada = imgNueva.getImage().getScaledInstance(150, 170, Image.SCALE_SMOOTH);
			ImageIcon imgFinal = new ImageIcon(imgEscalada);
			
			imgUsuario.setImage(imgFinal.getImage());;
			labelImagen.setIcon(imgUsuario);
			labelImagen.repaint();
		}
	}
	
	
	
	
	//----- CAMBIAR LOS CONTENIDOS FAVORITOS
	public void cambiarContenidoFav(int columna) {
		Catalogo catalogo = GestorBD.cargarCatalogo();
		
		TreeMap<Long, Contenido> mapaContenido = null;
		if (columna == 0) {
			mapaContenido = catalogo.getPeliculas();
		} else if (columna == 1) {
			mapaContenido = catalogo.getSeries();
		} else if (columna == 2) {
			mapaContenido = catalogo.getLibros();
		} else if (columna == 3) {
			mapaContenido = catalogo.getMusica();
		} else if (columna == 4) {
			mapaContenido = catalogo.getAudios();
		}
		
		//Quiero sacar los contenidos de cada categoria en uns lista
		//Solo los titulos
		ArrayList<String> listaContenidos = new ArrayList<String>();
		for (Contenido c: mapaContenido.values()) {
			listaContenidos.add(c.getTitulo());
		}
		
		//Creo una lista que tenga un scrollpane
		JList<String> visualizarContenidos = new JList<String>();
		visualizarContenidos.setListData(listaContenidos.toArray(new String[0])); //0 para que me genere un array de string automaticamente
		
		JScrollPane scroll = new JScrollPane(visualizarContenidos);
		
		//Visualizo la ventana
		int opcion = JOptionPane.showConfirmDialog(this, scroll, "Selecciona tu favorito/a", 
				JOptionPane.OK_CANCEL_OPTION);
		
		//Selecciono el contenido
		String contenidoSeleccionado = visualizarContenidos.getSelectedValue();
		if (opcion == JOptionPane.OK_OPTION & contenidoSeleccionado != null) {
			
			//busco el contenido a partir del nombre
			Contenido contElegido = null;
			for (Contenido cont: mapaContenido.values()) {
				if (cont.getTitulo().equals(contenidoSeleccionado)) {
					contElegido = cont;
				}
			}
			
			if (contElegido != null) {
				//Actualizo el contenido nuevo
				favoritoCategoria[columna] = contElegido;
				
				//Actualizo la imagen
				Image img = contElegido.getImgIcon().getImage().getScaledInstance(170, 200, 
						Image.SCALE_SMOOTH);
				imagenes[columna].setIcon(new ImageIcon(img));
				imagenes[columna].revalidate();
				imagenes[columna].repaint();
			}
		}
	}
	
	//Me devuelve el contenido favorito de el usuario por cada categoria
	public Contenido[] favoritoPorCategoria() {
		return favoritoCategoria;
	}
	
}
