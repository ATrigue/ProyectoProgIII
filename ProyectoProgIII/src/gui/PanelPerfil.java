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
import java.util.Map;
import java.util.TreeMap;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
	

	static JPanel crearPanelPerfil() {
		JPanel panelPerfil = new JPanel(new BorderLayout(0, 30));
		Usuario usuario = GestorBD.cargarUsuarios().get(4);
		
		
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
		
		JLabel labelAmigosX = new JLabel("Amigos (" + usuario.getMapAmigos().size() + ")");
		JButton botonAmigo = new JButton("Añadir");
		
		panelCabeceraAmigos.add(labelAmigosX, BorderLayout.WEST);
		panelCabeceraAmigos.add(botonAmigo, BorderLayout.EAST);
		
		
		JPanel panelListaAmigos = new JPanel(new GridLayout(0, 1));
		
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
				"Películas", "Series", "Libros", "Música", "Audio"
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
			columna.add(new JLabel(imgDatoEscalada), BorderLayout.CENTER);
			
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
				JPanel panelBusqueda = new JPanel(new BorderLayout(0, 10));
				
				//Boton añadir
				JPanel panelB = new JPanel(new FlowLayout(FlowLayout.CENTER));
				
				b = new JButton("Añadir");
				panelB.add(b);
				
				//Añadir el amigo a la BD
				
				//Añadir todo al panel
				panelBusqueda.add(crearPanelBusqueda(), BorderLayout.NORTH);
				panelBusqueda.add(panelB, BorderLayout.SOUTH);
				
				//Sacarlo por pantalla
				JOptionPane.showMessageDialog(crearPanelPerfil(), panelBusqueda);
			}
		});
		
//		b.addActionListener(new ActionListener() {
//			@Override
//			public void actionPerformed(ActionEvent e) {
//				// Este boton añade el usuario seleccionado a la lista de amigos del usuario
//			}
//		});
		
	
		
		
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
				}
			}
		});
		
		return panelPerfil;
	}

	//PANEL DE BUSQUEDA
	private static JPanel crearPanelBusqueda() {

		JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER));

		JLabel etiqueta = new JLabel("Buscar 🔍");
		JTextField cajaBuscar = new JTextField(20);

		// CADA VEZ QUE SE SUELTA UNA TECLA SE VUELVEN A CARGAR LAS TARJETAS CON EL TEXTO ESCRITO
		cajaBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
//				cargarTarjetas(cajaBuscar.getText());
			}
		});

		panelBusqueda.add(etiqueta);
		panelBusqueda.add(cajaBuscar);

		return panelBusqueda;
	};
	
	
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
