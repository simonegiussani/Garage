package it.giussani.officina.entity;

/** Gli stati sono in ordine: un veicolo puo' passare solo a quello successivo. */
public enum StatoLavorazione {
    ARRIVATO,
    ACCETTATO,
    IN_LAVORAZIONE,
    PRONTO,
    RITIRATO;

    public boolean precede(StatoLavorazione altro) {
        return altro.ordinal() == ordinal() + 1;
    }
}
