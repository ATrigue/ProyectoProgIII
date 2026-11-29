package domain;

import java.util.ArrayList;
import java.util.TreeMap;

import javax.swing.ImageIcon;

public class Usuario {
	private int codigo;	// Código identificativo del usuario
	private String nomUsuario;  //Nombre de usuario del usuario
	private ImageIcon fotoPerfil;   //Foto de perfil que desee poner el usuario
	private String descripcion;   //Descripcion de su perfil
	private Catalogo catalogoUsuario;
	private TreeMap<Long, Usuario> mapAmigos;
	private ArrayList<Contenido> listaFavoritos;
	
	
	//Constructores
	public Usuario() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Usuario(int codigo, String nomUsuario, ImageIcon fotoPerfil, String descripcion) {
		super();
		this.codigo = codigo;
		this.nomUsuario = nomUsuario;
		this.fotoPerfil = fotoPerfil;
		this.descripcion = descripcion;
		this.mapAmigos = new TreeMap<Long, Usuario>();
		this.listaFavoritos = new ArrayList<Contenido>();
		this.catalogoUsuario = new Catalogo();
	}
	
	
	//Getters y setters
	public int getCodigo() {
		return codigo;
	}
	public String getNomUsuario() {
		return nomUsuario;
	}
	public void setNomUsuario(String nomUsuario) {
		this.nomUsuario = nomUsuario;
	}
	public ImageIcon getFotoPerfil() {
		return fotoPerfil;
	}
	public void setFotoPerfil(ImageIcon fotoPerfil) {
		this.fotoPerfil = fotoPerfil;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public TreeMap<Long, Usuario> getMapAmigos() {
		return mapAmigos;
	}	
	public Catalogo getCatalogoUsuario() {
		return catalogoUsuario;
	}
	public ArrayList<Contenido> getListaFavoritos() {
		return listaFavoritos;
	}

	
	
	//To String
	@Override
	public String toString() {
		return "Usuario [codigo=" + codigo + ", nomUsuario=" + nomUsuario + ", fotoPerfil=" + fotoPerfil + ", descripcion=" + descripcion
				+ ", mapAmigos=" + mapAmigos + ", catalogoUsuario=" + catalogoUsuario +  ", listaFavoritos=" + listaFavoritos  + "]";
	}
	

}
