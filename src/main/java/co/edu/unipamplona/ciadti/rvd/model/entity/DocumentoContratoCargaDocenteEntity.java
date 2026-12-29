/**
 * Aplicación: rvd
 * Archivo: DocumentoContratoCargaDocenteEntity.java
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
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "DOCUMENTOCONTRATOCARGADOCENTE", schema = "RVDIES")
public class DocumentoContratoCargaDocenteEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DCCD_ID", nullable = false)
    private Long id;

    @Column(name = "CADO_ID")
    private Long idCargaDocente;

    @Column(name = "DOVI_ID")
    private Long idDocumentoVinculacion;

    @Column(name = "LABO_ID")
    private Long idLabor;

    @Lob
    @Column(name = "DCCD_DATA")
    private String data;

    @Column(name = "DCCD_REGISTRADOPOR")
    private String registradoPor;

    @Column(name = "DCCD_FECHACAMBIO")
    private Date fechaCambio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CADO_ID", insertable = false, updatable = false)
    private CargaDocenteEntity cargaDocente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DOVI_ID", insertable = false, updatable = false)
    private DocumentoVinculacionEntity documentoVinculacion;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "DetalleNormaCargaDocenteEntity{" +
                "idCargaDocente=" + idCargaDocente +
                ", idDocumentoVinculacion=" + idDocumentoVinculacion +
                ", idLabor=" + idLabor +
                ", registradoPor=" + registradoPor +
                ", fechaCambio=" + fechaCambio +
                '}';
    }
}
