/**
 * Aplicación: rvd
 * Archivo: MateriaTdgEntity.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.entity
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/11/2026
 * Modificaciones:
 * 03/11/2026 - Creación según RVDIES.MATERIATDG
 * 17/12/2026 - MATE_CODIGOMATERIA como texto, igual que ACADEMICO.MATERIA.
 */
package co.edu.unipamplona.ciadti.rvd.model.entity;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import jakarta.persistence.NamedStoredProcedureQuery;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureParameter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;


@NamedStoredProcedureQuery(
    name = "MateriaParticularEntity.deleteByProcedure",
    procedureName = "RVDIES.PR_RVDIES_D_MATERIAPARTICULAR",
    parameters = {
        @StoredProcedureParameter(
            name = "P_MAPA_ID",
            mode = ParameterMode.IN,
            type = Long.class
        ),
        @StoredProcedureParameter(
            name = "P_MAPA_REGISTRADOPOR",
            mode = ParameterMode.IN,
            type = String.class
        ),
        @StoredProcedureParameter(
            name = "P_EXITO",
            mode = ParameterMode.OUT,
            type = BigDecimal.class
        )
    }
)

@Getter
@Setter
@Entity
@Table(name = "MATERIAPARTICULAR", schema = "RVDIES")
public class MateriaParticularEntity implements Serializable, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MAPA_ID", nullable = false)
    private Long id;

    @Column(name = "MATE_CODIGOMATERIA", length = 30)
    private String codigoMateria;

    @Column(name = "PROG_ID")
    private Long idPrograma;

    @Enumerated(EnumType.STRING)
    @Column(name = "MAPA_TIPOMATERIA", length = 30)
    private TipoMateriaEnum tipoMateria;

    @Column(name = "MAPA_DOCENTESXGRUPO")   
    private Long docentesxgrupo;

    @Column(name = "MAPA_REGISTRADOPOR")
    private String registradoPor;

    @Column(name = "MAPA_FECHACAMBIO")
    private Date fechaCambio;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "MateriaTdgEntity{"
                + "id=" + id
                + ", codigoMateria=" + codigoMateria
                + ", idPrograma=" + idPrograma
                + ", tipoMateria=" + tipoMateria
                + ", registradoPor=" + registradoPor
                + ", fechaCambio=" + fechaCambio
                + '}';
    }
}
