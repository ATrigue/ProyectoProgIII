package gui;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.swing.SwingUtilities;

public class ReproductorAudio {

	private Clip clip;
	private boolean reproduciendo;

	public ReproductorAudio( String rutaArchivo, Runnable alTerminar ) throws Exception {
		this.reproduciendo = false;

		File archivo = new File( rutaArchivo );
		if ( !archivo.exists() ) {
			throw new IOException( "No se encuentra el archivo de audio: " + rutaArchivo );
		}

		// Cargamos el .wav en el Clip y cerramos el flujo para no dejar el archivo bloqueado
		AudioInputStream audioStream = AudioSystem.getAudioInputStream( archivo );
		clip = AudioSystem.getClip();
		clip.open( audioStream );
		audioStream.close();

		// Cuando la pista termina sola, ejecutamos el Runnable en Swing
		clip.addLineListener( new LineListener() {
			@Override
			public void update( LineEvent event ) {
				if ( event.getType() == LineEvent.Type.STOP && reproduciendo ) {
					reproduciendo = false;
					if ( clip != null ) {
						clip.setMicrosecondPosition( 0 );
					}
					if ( alTerminar != null ) {
						SwingUtilities.invokeLater( alTerminar );
					}
				}
			}
		});
	}

	public void play() {
		if ( clip == null || reproduciendo ) {
			return;
		}
		if ( clip.getMicrosecondPosition() >= clip.getMicrosecondLength() ) {
			clip.setMicrosecondPosition( 0 );
		}
		reproduciendo = true;
		clip.start();
	}

	public void pause() {
		if ( clip == null || !reproduciendo ) {
			return;
		}
		reproduciendo = false;
		clip.stop();
	}

	public void stop() {
		if ( clip == null ) {
			return;
		}
		reproduciendo = false;
		clip.stop();
		clip.setMicrosecondPosition( 0 );
	}

	public boolean isReproduciendo() {
		return reproduciendo;
	}

	public void cerrar() {
		reproduciendo = false;
		if ( clip != null ) {
			clip.stop();
			clip.close();
			clip = null;
		}
	}

	// Comprueba si el archivo seleccionado es un .wav valido antes de copiarlo
	public static boolean esArchivoWavValido( File archivo ) {
		if ( archivo == null || !archivo.exists() ) {
			return false;
		}
		try {
			AudioInputStream stream = AudioSystem.getAudioInputStream( archivo );
			stream.close();
			return true;
		} catch ( Exception e ) {
			return false;
		}
	}
}