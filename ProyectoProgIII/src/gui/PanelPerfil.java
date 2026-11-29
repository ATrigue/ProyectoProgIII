package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Label;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import db.GestorBD;
import domain.Audio;
import domain.Contenido;
import domain.Libro;
import domain.Musica;
import domain.Pelicula;
import domain.Serie;
import domain.Usuario;

public class PanelPerfil {
	
	private static JButton editarPerfil;
	
	private static JTextField nomUsuario;
	private static JTextArea descripcionUsuario;
	
	private static ImageIcon imgPerfil;
	private static JLabel fotoPerfil;
	
	private static JButton b;
	
	private static Usuario usuario;
	
	private static JLabel labelAmigosX;
	private static JPanel panelListaAmigos;
	
	private static JTextField cajaBuscar;
	private static JList<String> listaAnadirAmigos;
	private static TreeMap<Integer, Usuario> listaCompletaUsuarios;
	
	private static JLabel[] imgFavs = new JLabel[5];
	

	static JPanel crearPanelPerfil() {
		JPanel panelPerfil = new JPanel(new BorderLayout(0, 30));
		usuario = GestorBD.cargarUsuarios().get(4);
		
		
		//----CREO EL PANEL CON FOTO, DATOS USUARIO Y AMIGOS---------------------------------------------------------
		JPanel panelNorte = new JPanel(new BorderLayout(15, 0));
		
		
		///CREO SUBPANEL FOTO
		JPanel panelFotoPerfil = new JPanel(new BorderLayout(0, 0));
		
		//(me falta meter la imagen y calcular bien las proporciones que quiero que tenga)
		ImageIcon imgP = new ImageIcon(usuario.getFotoPerfil().getImage());
		Image imgPerfilEscalada = imgP.getImage().getScaledInstance(150, 170, Image.SCALE_SMOOTH);
		imgPerfil = new ImageIcon(imgPerfilEscalada);
		fotoPerfil = new JLabel(imgPerfil);
		fotoPerfil.setOpaque(true);
		
		editarPerfil = new JButton("Editar Perfil");
		editarPerfil.setBorderPainted(false);
		
		panelFotoPerfil.add(fotoPerfil, BorderLayout.CENTER);
		panelFotoPerfil.add(editarPerfil, BorderLayout.SOUTH);
		
		
		
		panelNorte.add(panelFotoPerfil, BorderLayout.WEST);
		
		//Le pongo un borde para que no se pegue a la izquierda
		panelNorte.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 15));
		
		
		/// CREO SUBPANEL NOMBRE Y DESCRIPCION
		JPanel panelDatos = new JPanel(new BorderLayout(0, 10));
		
		nomUsuario = new JTextField(usuario.getNomUsuario());
		nomUsuario.setEditable(false);
		nomUsuario.setBorder(null);
		
		descripcionUsuario = new JTextArea(10, 10);
		descripcionUsuario.setText(usuario.getDescripcion());
		descripcionUsuario.setEditable(false);
		descripcionUsuario.setLineWrap(true);
		descripcionUsuario.setWrapStyleWord(true);
		
		panelDatos.add(nomUsuario, BorderLayout.NORTH);
		panelDatos.add(descripcionUsuario, BorderLayout.CENTER);
		
		panelNorte.add(panelDatos, BorderLayout.CENTER);
		
		
		/// CREO SUBPANEL AMIGOS
		JPanel panelAmigos = new JPanel(new BorderLayout());
		panelAmigos.setBorder(BorderFactory.createBevelBorder(1));
		
		JPanel panelCabeceraAmigos = new JPanel(new BorderLayout(10, 0));
		
		labelAmigosX = new JLabel("Amigos (" + usuario.getMapAmigos().size() + ")");
		JButton botonAmigo = new JButton("Añadir");
		
		panelCabeceraAmigos.add(labelAmigosX, BorderLayout.WEST);
		panelCabeceraAmigos.add(botonAmigo, BorderLayout.EAST);
		
		
		panelListaAmigos = new JPanel(new GridLayout(0, 1));
		
		for (Map.Entry<Long, Usuario> entry : usuario.getMapAmigos().entrySet()) {
			Long codigo = entry.getKey();
			Usuario amigo = entry.getValue();
			
			panelListaAmigos.add(new JLabel(amigo.getNomUsuario()));
		}

		
		panelAmigos.add(panelCabeceraAmigos, BorderLayout.NORTH);
		panelAmigos.add(panelListaAmigos, BorderLayout.CENTER);
		panelNorte.add(panelAmigos, BorderLayout.EAST);
		
		
		
		//----CREO EL PANEL DE FAVORITOS------------------------------------------------------------------------------
		JPanel panelFav = new JPanel(new BorderLayout(0, 10));
		
		JLabel labelContenido = new JLabel("-Contenido favorito-", SwingUtilities.CENTER);
		
		
		JPanel subpanelContenido = new JPanel(new GridLayout(1, 5, 10, 0));
		subpanelContenido.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
		
		String [] categorias = {
				"Película", "Serie", "Libro", "Música", "Audio"
		};
		
		//Busco el contenido favorito del usuario para las 5 categorias
		Contenido[] favoritoCategoria = new Contenido[5];
		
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
		for (int i = 0; i < categorias.length; i++) {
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
			ImageIcon imgDatoEscalada = new ImageIcon(imgEs);
			imgFavs[i] = new JLabel(imgDatoEscalada);
			columna.add(imgFavs[i], BorderLayout.CENTER);
			
			subpanelContenido.add(columna);
		}
		
		
		panelFav.add(labelContenido, BorderLayout.NORTH);
		panelFav.add(subpanelContenido, BorderLayout.CENTER);
		
		
		//----AÑADO TODO AL PANEL PRINCIPAL----------------------------------------------------------------------------
		panelPerfil.add(panelNorte, BorderLayout.NORTH);
		panelPerfil.add(panelFav, BorderLayout.CENTER);
		
		
		
		//----AÑADIR AMIGOS-------------------------------------------------------------------------------------------
		botonAmigo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				//Creo el panel de busqueda implementado abajo al pulsar el boton
				JPanel panelBusqueda = crearPanelBusqueda();
				PanelAjustes.aplicarTemaActual(panelBusqueda);
				// Confirm dialog con botones de ok y cancelar
				int opcion = JOptionPane.showConfirmDialog(panelPerfil, panelBusqueda, "Añadir amigo", 
						JOptionPane.OK_CANCEL_OPTION);
				
				//Selecciono al usuario
				String nombreSeleccionado = listaAnadirAmigos.getSelectedValue();
				if (opcion == JOptionPane.OK_OPTION & nombreSeleccionado != null) {
					
					//busco el usuario a partir del nombre
					Usuario amigoElegido = null;
					for (Usuario usuarioElegido: listaCompletaUsuarios.values()) {
						if (usuarioElegido.getNomUsuario().equals(nombreSeleccionado)) {
							amigoElegido = usuarioElegido;
						}
					}
					
					if (amigoElegido != null) {
						//Añado el usuario al treemap de berenjena
						usuario.getMapAmigos().put((long) amigoElegido.getCodigo(), amigoElegido);
						
						//Actualizo el panel de amigos
						labelAmigosX.setText("Amigos (" + usuario.getMapAmigos().size() + ")");
						panelListaAmigos.add(new JLabel("- " + amigoElegido.getNomUsuario()));

						//Recalculo la disposicion del panel
						panelListaAmigos.revalidate();
						panelListaAmigos.repaint();
					}
				}
			}
		});		
	
	
		
		
		//----ACCION DE EDITAR PERFIL---------------------------------------------------------------------------------
		editarPerfil.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				//Necesito saber cual es el frame que le voy a pasar a la ventana de editar perfil
				Frame ventanaPrincipal = (Frame) SwingUtilities.getWindowAncestor(editarPerfil);
				
				VentanaEditarPerfil ventanaEP = new VentanaEditarPerfil(ventanaPrincipal, true);
				
				//Inicializo la pantalla desde aqui, sino lo hago no la visualizo
				ventanaEP.setVisible(true);
				
				
				if (ventanaEP.isGuardado()) {
					nomUsuario.setText(ventanaEP.getNomUsuario().getText());
					descripcionUsuario.setText(ventanaEP.getDescUsuario().getText());
					
					imgPerfil.setImage(ventanaEP.getImgUsuario().getImage());
					fotoPerfil.setIcon(imgPerfil);
					fotoPerfil.repaint();
					
					//Actualizo el usuario para que las fotos que haya cambiado en la ventana aparezcan en el panel
					usuario.setNomUsuario(ventanaEP.getNomUsuario().getText());
					usuario.setDescripcion(ventanaEP.getDescUsuario().getText());
					usuario.setFotoPerfil(imgPerfil);
					
					//Actualizo las imagenes de los contenidos que se hayan actualizado
					Contenido[] nuevosFavs = ventanaEP.favoritoPorCategoria();
					usuario.getListaFavoritos().clear();
					for (int i = 0; i < 5; i++) {
						if (nuevosFavs[i] != null) {
							usuario.getListaFavoritos().add(nuevosFavs[i]);
							Image img = nuevosFavs[i].getImgIcon().getImage().getScaledInstance(170, 200, 
									Image.SCALE_SMOOTH);
							imgFavs[i].setIcon(new ImageIcon(img));
							imgFavs[i].repaint();
						}
					}					
					panelPerfil.revalidate();
					panelPerfil.repaint();
				}
			}
		});
		
		return panelPerfil;
	}

	//-----------AMIGOS--------------------------
	private static void actualizarListaBusquedaUsuarios() {
		ArrayList<String> nombresUsuarios = new ArrayList<String>();
		
		for (Usuario u: listaCompletaUsuarios.values()) {
			if(cumpleFiltros(u)) {
				//Lo añado a la lista
				nombresUsuarios.add(u.getNomUsuario());
			}
		}
		//Actualizo la lista de amigos con el setlistdata, me va a actualizar la lista rápidamente, segun vaya escribiendo el nombre de usuario
		//MEto un array normal en el setlistdata
		listaAnadirAmigos.setListData(nombresUsuarios.toArray(new String[0])); //0 para que me genere un array de string automaticamente
	}
	
	//PANEL DE BUSQUEDA
	private static JPanel crearPanelBusqueda() {
		JPanel panelBusqueda = new JPanel(new BorderLayout(0, 10));
		JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.CENTER));

		JLabel etiqueta = new JLabel("Buscar 🔍");
		cajaBuscar = new JTextField(20);
		
		panelNorte.add(etiqueta);
		panelNorte.add(cajaBuscar);
		
		//Creo un scrollpane para poder visualizar todos los usuarios de la lista
		listaAnadirAmigos = new JList<String>();
		JScrollPane scroll = new JScrollPane(listaAnadirAmigos);
		
		//Inicializo la lista completa con los datos que tiene el gestor
		listaCompletaUsuarios = GestorBD.cargarUsuarios();
		actualizarListaBusquedaUsuarios();
		
		// CADA VEZ QUE SE SUELTA UNA TECLA SE VUELVEN A CARGAR LAS TARJETAS CON EL TEXTO ESCRITO
		cajaBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				actualizarListaBusquedaUsuarios();
			}
		});
		
		//Añado todo al panel de busqueda
		panelBusqueda.add(panelNorte, BorderLayout.NORTH);
		panelBusqueda.add(scroll, BorderLayout.CENTER);

		return panelBusqueda;
	};
	
	// DEVUELVE true SI EL CONTENIDO PASA EL BUSCADOR Y TODOS LOS FILTROS. EN CUANTO FALLA UNO, DEVUELVE false
	private static boolean cumpleFiltros(Usuario u) {

		// BUSCADOR: TITULO O AUTOR
		String t = cajaBuscar.getText().toLowerCase();
		boolean coincideNombre = u.getNomUsuario().toLowerCase().contains(t);
		if (!coincideNombre) {
			return false;
		}
		//No me busco ni a mi ni a los amigos que ya tenga añadidos
		if (u.getCodigo() == usuario.getCodigo()) return false;
		
		if (usuario.getMapAmigos().containsKey((long)u.getCodigo())) return false;

		return true;
	}
	
	
	//Metodo que devuelve el usuario berenjena
	public static Usuario UsuarioActual() {
		return usuario;
	}
	
	//--GETTERS Y SETTERS
	public static JButton getEditarPerfil() {
		return editarPerfil;
	}


	public static void setEditarPerfil(JButton editarPerfil) {
		PanelPerfil.editarPerfil = editarPerfil;
	}


	public static JTextField getNomUsuario() {
		return nomUsuario;
	}


	public static void setNomUsuario(JTextField nomUsuario) {
		PanelPerfil.nomUsuario = nomUsuario;
	}


	public static JTextArea getDescripcionUsuario() {
		return descripcionUsuario;
	}


	public static void setDescripcionUsuario(JTextArea descripcionUsuario) {
		PanelPerfil.descripcionUsuario = descripcionUsuario;
	}


	public static ImageIcon getImgPerfil() {
		return imgPerfil;
	}


	public static void setImgPerfil(ImageIcon imgPerfil) {
		PanelPerfil.imgPerfil = imgPerfil;
	}

	
}
