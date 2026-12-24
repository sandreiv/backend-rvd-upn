/**
 * Aplicación: rvd
 * Archivo: TipoNormaGeneralEntity.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.entity
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.entity;

import java.util.Date;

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
@Table(name = "TIPONORMAGENERAL", schema = "GENERAL")
public class TipoNormaGeneralEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TING_ID", nullable = false)
    private Long id;

    @Column(name = "TING_DESCRIPCION")
    private String descripcion;

    @Column(name = "TING_REGISTRADOPOR")
    private String registradoPor;

    @Column(name = "TING_FECHACAMBIO")
    private Date fechaCambio;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "TipoNormaGeneralEntity{" +
                "id=" + id +
                ", descripcion=" + descripcion +
                ", registradoPor=" + registradoPor +
                ", fechaCambio=" + fechaCambio +
                '}';
    }
}
