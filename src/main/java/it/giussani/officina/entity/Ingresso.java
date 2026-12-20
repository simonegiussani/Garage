package it.giussani.officina.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/** Una permanenza del veicolo in officina, dall'arrivo al ritiro. */
@Entity
@Getter
@Setter
public class Ingresso extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "veicolo_id")
    private Veicolo veicolo;

    @Enumerated(EnumType.STRING)
    private StatoLavorazione stato;

    private String descrizione;

    @Column(name = "data_ingresso")
    private OffsetDateTime dataIngresso;

    @Column(name = "data_inizio_lavorazione")
    private OffsetDateTime dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private OffsetDateTime dataFineLavorazione;

    @Column(name = "data_ritiro")
    private OffsetDateTime dataRitiro;

    /** Un veicolo e' in officina finche' non viene ritirato. */
    public static List<Ingresso> presenti() {
        return list("""
                from Ingresso i
                join fetch i.veicolo v
                join fetch v.proprietario
                where i.dataRitiro is null
                order by i.dataIngresso
                """);
    }

    public static boolean inOfficina(Veicolo veicolo) {
        return count("veicolo = ?1 and dataRitiro is null", veicolo) > 0;
    }
}
