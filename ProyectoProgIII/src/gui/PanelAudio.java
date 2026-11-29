package gui;

import java.util.TreeMap;

import domain.Contenido;
import domain.Usuario;

public class PanelAudio extends PanelContenido {

	private static final long serialVersionUID = 1L;

	public PanelAudio(TreeMap<Long, Contenido> mapa, Usuario usuarioIniciado ) {
		super(mapa, "Audios", usuarioIniciado);
	}
}
