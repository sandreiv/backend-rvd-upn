/**
 * Aplicación: rvd
 * Archivo: PersonaNormaDocumentoGeneralEntity.java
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
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "PERSONANORMADOCUMENTOGENERAL", schema = "GENERAL")
@IdClass(PersonaNormaDocumentoGeneralEntityId.class)
public class PersonaNormaDocumentoGeneralEntity {
    
    @Id
    @Column(name = "PEGE_ID", nullable = false)
    private Long idPersonaGeneral;

    @Id
    @Column(name = "NORG_ID", nullable = false)
    private Long idNormaGeneral;

    @Id
    @Column(name = "DOCU_ID", nullable = false)
    private Long idDocu;

    @Column(name = "PEND_REGISTRADOPOR")
    private String registradoPor;

    @Column(name = "PEND_FECHACAMBIO")
    private Date fechaCambio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PEGE_ID", insertable = false, updatable = false)
    private PersonaGeneralEntity personaGeneral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NORG_ID", insertable = false, updatable = false)
    private NormaGeneralEntity normaGeneral;

    /*
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DOCU_ID", insertable = false, updatable = false)
    private DocuEntity docu;
    */

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "PersonaNormaDocumentoGeneralEntity{" +
                "idPersonaGeneral=" + idPersonaGeneral +
                ", idNormaGeneral=" + idNormaGeneral +
                ", idDocu=" + idDocu +
                ", registradoPor=" + registradoPor +
                ", fechaCambio=" + fechaCambio +
                '}';
    }
}
