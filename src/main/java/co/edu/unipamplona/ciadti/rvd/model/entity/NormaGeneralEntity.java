/**
 * Aplicación: rvd
 * Archivo: NormaGeneralEntity.java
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "NORMAGENERAL", schema = "GENERAL")
public class NormaGeneralEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NORG_ID", nullable = false)
    private Long id;

    @Column(name = "ENEG_ID")
    private Long idEntidadEmisoraGeneral;

    @Column(name = "TING_ID")
    private String idTipoNormaGeneral;

    @Column(name = "NORG_NUMERO")
    private String numero;

    @Column(name = "NORG_DESCRIPCION")
    private String descripcion;

    @Column(name = "NORG_FECHAEXPEDICION")
    private Date fechaExpedicion;

    @Column(name = "NORG_FECHAINICIOVIGENCIA")
    private Date fechaInicioVigencia;

    @Column(name = "NORG_FECHAFINVIGENCIA")
    private Date fechaFinVigencia;

    @Column(name = "NORG_ARCHIVO")
    private String archivo;

    @Column(name = "NORG_VIGENTE")
    private String vigente;

    @Column(name = "NORG_RESTRINGIDO")
    private String restringido;

    @Column(name = "NORG_RESPONSABLE")
    private String responsable;

    @Column(name = "NORG_REGISTRADOPOR")
    private String registradoPor;

    @Column(name = "NORG_FECHACAMBIO")
    private Date fechaCambio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ENEG_ID", insertable = false, updatable = false)
    private EntidadEmisoraGeneralEntity entidadEmisoraGeneral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TING_ID", insertable = false, updatable = false)
    private TipoNormaGeneralEntity tipoNormaGeneral;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "NormaGeneralEntity{" +
                "id=" + id +
                ", idEntidadEmisoraGeneral=" + idEntidadEmisoraGeneral +
                ", idTipoNormaGeneral=" + idTipoNormaGeneral +
                ", numero=" + numero +
                ", descripcion=" + descripcion +
                ", fechaExpedicion=" + fechaExpedicion +
                ", fechaInicioVigencia=" + fechaInicioVigencia +
                ", fechaFinVigencia=" + fechaFinVigencia +
                ", archivo=" + archivo +
                ", vigente=" + vigente +
                ", restringido=" + restringido +
                ", responsable=" + responsable +
                ", registradoPor=" + registradoPor +
                ", fechaCambio=" + fechaCambio +
                '}';
    }
}
