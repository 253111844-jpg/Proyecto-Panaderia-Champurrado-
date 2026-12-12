package mx.edu.upmh.poo.panaderia.modelo;

import java.io.Serializable;

/** Serializable porque viaja en la sesión HTTP. */
public record Usuario(int id, String nombreCompleto, String usuario, String contrasenaHash, Rol rol, boolean activo)
        implements Serializable { }
