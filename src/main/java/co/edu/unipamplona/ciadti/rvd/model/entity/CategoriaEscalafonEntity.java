package co.edu.unipamplona.ciadti.rvd.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "CATEGORIAESCALAFON", schema = "ACADEMICO")
public class CategoriaEscalafonEntity implements Serializable, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CAES_ID", nullable = false)
    private Long id;

    @Column(name = "CAES_DESCRIPCION")
    private String descripcion;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "CategoriaEscalafonEntity{"
                + "id=" + id
                + ", descripcion='" + descripcion + '\''
                + '}';
    }
}
