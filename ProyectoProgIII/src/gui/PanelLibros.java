package gui;

import java.util.TreeMap;

import domain.Contenido;
import domain.Usuario;

public class PanelLibros extends PanelContenido {

	private static final long serialVersionUID = 1L;

	public PanelLibros( TreeMap<Long, Contenido> mapa, Usuario usuarioIniciado ) {
		super(mapa, "Libros", usuarioIniciado );
	}
}
