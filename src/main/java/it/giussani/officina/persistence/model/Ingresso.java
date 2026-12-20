package it.giussani.officina.persistence.model;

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

/** Una permanenza del veicolo in officina, dall'arrivo al ritiro. */
@Entity
@Getter
@Setter
public class Ingresso {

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
}
