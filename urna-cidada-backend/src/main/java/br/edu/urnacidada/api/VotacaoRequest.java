package br.edu.urnacidada.api;

import br.edu.urnacidada.domain.TipoVoto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

/** DTO sem qualquer campo pessoal. Nulo envia número somente para validação, não persistência. */
public record VotacaoRequest(
        @NotBlank @Pattern(regexp = "[a-zA-Z0-9-]{1,100}") String idCedula,
        @NotNull @Size(min = 2, max = 2) List<@NotNull @Valid Escolha> escolhas) {
    public record Escolha(@NotBlank @Size(max = 60) String cargoId,
                         @NotNull TipoVoto tipo,
                         @Pattern(regexp = "[0-9]{2,4}") String numero) { }
}