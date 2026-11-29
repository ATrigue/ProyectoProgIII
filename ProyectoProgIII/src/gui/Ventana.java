package gui;

import java.util.TreeMap;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import db.GestorBD;
import domain.Catalogo;
import domain.Usuario;

public class Ventana extends JFrame{

	private static final long serialVersionUID = 1L;
	public static final int ALTURA = 600;
	public static final int ANCHURA = 800;

	public Ventana( Catalogo catalogo, TreeMap<Integer, Usuario> usuarios, Usuario usuarioIniciado ) {
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(ANCHURA, ALTURA); //TAMAÑO PANTALLA
		setLocationRelativeTo(null);

		setTitle("Mediateca"); //TITULO VENTANA

        //PESTAÑAS
        JTabbedPane panelPestanas = new JTabbedPane();


        panelPestanas.addTab("Inicio", PanelInicio.crearPanelInicio( catalogo ));
        panelPestanas.addTab("Peliculas", new PanelPelicula( catalogo.getPeliculas(), usuarioIniciado ));
        panelPestanas.addTab("Series", new PanelSeries( catalogo.getSeries(), usuarioIniciado ));
        panelPestanas.addTab("Libros", new PanelLibros( catalogo.getLibros(), usuarioIniciado ));
        panelPestanas.addTab("Música", new PanelMusica( catalogo.getMusica(), usuarioIniciado ));
        panelPestanas.addTab("Audio", new PanelAudio( catalogo.getAudios(), usuarioIniciado ));
        panelPestanas.addTab("Perfil", PanelPerfil.crearPanelPerfil());
        panelPestanas.addTab("Ajustes", PanelAjustes.crearPanelAjustes(panelPestanas));

        add(panelPestanas);

		setVisible(true); //SIEMPRE TRUE
	}



}
