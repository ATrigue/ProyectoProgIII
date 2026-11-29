package gui;

import java.util.TreeMap;

import domain.Contenido;
import domain.Usuario;

public class PanelPelicula extends PanelContenido {

	private static final long serialVersionUID = 1L;

	public PanelPelicula(TreeMap<Long, Contenido> mapa, Usuario usuarioIniciado ) {
		super(mapa, "Películas", usuarioIniciado);
	}
}
