package main;

import gui.HiloCarga;
import gui.VentanaCarga;


public class MainProyecto {

	public static void main(String[] args) {

		// Primero se abre la pantalla de carga y después se lanza el hilo que lee
		// los contenidos y usuarios de la base de datos (resources/db/berenjenas.db).
		// Cuando el hilo termina, él mismo cierra la pantalla de carga y abre la Ventana principal.
		VentanaCarga ventanaCarga = new VentanaCarga();

		HiloCarga hiloCarga = new HiloCarga( ventanaCarga );
		hiloCarga.start();
	}

}