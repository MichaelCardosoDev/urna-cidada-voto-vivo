package br.edu.urnacidada.domain;

/** Partido fictício. Como na urna real, o número do partido são os dois primeiros
 * dígitos do número de seus candidatos (e o número inteiro no cargo majoritário). */
public record Partido(String numero, String nome, String sigla) {
    public static final int DIGITOS = 2;

    public Partido {
        if (numero == null || !numero.matches("[0-9]{" + DIGITOS + "}")) {
            throw new IllegalArgumentException("Número de partido deve ter " + DIGITOS + " dígitos.");
        }
        Candidato.textoObrigatorio(nome, "nome");
        Candidato.textoObrigatorio(sigla, "sigla");
    }

    static Partido de(Candidato candidato) {
        return new Partido(candidato.getNumero().substring(0, DIGITOS), candidato.getPartido(), candidato.getSiglaPartido());
    }
}
