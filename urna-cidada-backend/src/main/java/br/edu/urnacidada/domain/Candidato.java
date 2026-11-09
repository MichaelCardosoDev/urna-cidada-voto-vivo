package br.edu.urnacidada.domain;

/** Candidato fictício: identidade encapsulada e imutável, exceto sua ativação. */
public final class Candidato {
    private final String id;
    private final String nome;
    private final String numero;
    private final String cargoId;
    private final String partido;
    private final String siglaPartido;
    private boolean ativo = true;

    public Candidato(String id, String nome, String numero, String cargoId,
                     String partido, String siglaPartido) {
        this.id = textoObrigatorio(id, "id");
        this.nome = textoObrigatorio(nome, "nome");
        this.numero = textoObrigatorio(numero, "numero");
        if (!numero.matches("[0-9]+")) throw new IllegalArgumentException("Número deve conter apenas dígitos.");
        this.cargoId = textoObrigatorio(cargoId, "cargoId");
        this.partido = textoObrigatorio(partido, "partido");
        this.siglaPartido = textoObrigatorio(siglaPartido, "siglaPartido");
    }

    static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " é obrigatório.");
        return valor;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getNumero() { return numero; }
    public String getCargoId() { return cargoId; }
    public String getPartido() { return partido; }
    public String getSiglaPartido() { return siglaPartido; }
    public boolean isAtivo() { return ativo; }
    public void desativar() { ativo = false; }
}