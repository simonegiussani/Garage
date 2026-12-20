package it.giussani.officina.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Veicolo extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String targa;

    private String marca;

    private String modello;

    @ManyToOne
    @JoinColumn(name = "proprietario_id")
    private Proprietario proprietario;

    /** Le targhe sono salvate in maiuscolo e senza spazi. */
    public static String normalizzaTarga(String targa) {
        return targa.replace(" ", "").toUpperCase();
    }

    public static Veicolo cercaPerTarga(String targa) {
        return find("targa", normalizzaTarga(targa)).firstResult();
    }
}
