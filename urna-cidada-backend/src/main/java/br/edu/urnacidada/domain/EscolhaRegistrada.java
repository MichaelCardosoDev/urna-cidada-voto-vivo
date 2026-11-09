package br.edu.urnacidada.domain;

import java.util.Objects;

/** Valor imutável e anônimo: não contém identidade do participante. */
public record EscolhaRegistrada(String cargoId, TipoVoto tipo, String numero) {
    public EscolhaRegistrada {
        Candidato.textoObrigatorio(cargoId, "cargoId");
        Objects.requireNonNull(tipo, "tipo");
        if (tipo == TipoVoto.VALIDO) {
            if (numero == null || !numero.matches("[0-9]+")) {
                throw new IllegalArgumentException("Voto válido exige número.");
            }
        } else if (numero != null) {
            throw new IllegalArgumentException("Votos brancos e nulos não guardam número.");
        }
    }
}