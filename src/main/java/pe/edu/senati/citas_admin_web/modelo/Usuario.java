package pe.edu.senati.citas_admin_web.modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
/**
 * Entidad JPA: la clase Usuario unida a la tabla usuarios.
 */

@Entity
@Table(name = "usuarios")



public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 60)
    private String password;

    @Column(nullable = false)
    private Long rolId;

    @Column(nullable = false)
    private Boolean activo;
     @Transient
private String rolNombre;

@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
@JsonIgnore
private List<Auditoria> auditoria = new ArrayList<>();
public void agregarAuditoria(Auditoria hijo) {
    hijo.setUsuario(this);
    auditoria.add(hijo);
}
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getRolId() {
        return rolId;
    }

    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
   

public String getRolNombre() {
    return rolNombre;
}

public void setRolNombre(String rolNombre) {
    this.rolNombre = rolNombre;
}
public List<Auditoria> getAuditoria() {
    return auditoria;
}
}
