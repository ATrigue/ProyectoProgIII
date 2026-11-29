package gui;

import java.util.TreeMap;

import domain.Contenido;
import domain.Usuario;

public class PanelSeries extends PanelContenido {

	private static final long serialVersionUID = 1L;

	public PanelSeries(TreeMap<Long, Contenido> mapa,  Usuario usuarioIniciado ) {
		super(mapa, "Series", usuarioIniciado);
	}
}
