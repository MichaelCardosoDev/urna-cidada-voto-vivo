package br.edu.urnacidada.domain;

/** Apenas votos confirmados; vazio e incompleto não são votos.
 * LEGENDA: voto no partido, válido apenas em cargo proporcional. */
public enum TipoVoto { VALIDO, LEGENDA, BRANCO, NULO }
