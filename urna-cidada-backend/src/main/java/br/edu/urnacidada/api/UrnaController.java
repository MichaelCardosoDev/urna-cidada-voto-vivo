package br.edu.urnacidada.api;

import br.edu.urnacidada.domain.*;
import br.edu.urnacidada.service.FinalizacaoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UrnaController {
    private final Eleicao eleicao;
    private final FinalizacaoService service;
    public UrnaController(Eleicao eleicao, FinalizacaoService service) { this.eleicao = eleicao; this.service = service; }
    public record CargoDto(String id, String nome, int digitos, String sistema, String descricao) { }
    @GetMapping("/health") public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "URNA CIDADÃ", "persistencia", "nao-verificada");
    }
    @GetMapping("/cargos") public List<CargoDto> cargos() {
        return eleicao.getCargos().stream().map(c -> new CargoDto(c.getId(), c.getNome(), c.getDigitos(), c.getSistema(), c.descreverSistema())).toList();
    }
    @GetMapping("/candidatos") public List<Candidato> candidatos() {
        return eleicao.getCargos().stream().flatMap(c -> c.listarCandidatos().stream()).toList();
    }
    @GetMapping("/candidatos/{cargo}/{numero}") public Candidato candidato(@PathVariable String cargo, @PathVariable String numero) {
        return eleicao.getCargos().stream().filter(c -> c.getId().equals(cargo))
                .flatMap(c -> c.buscarPorNumero(numero).stream()).findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Candidato fictício não encontrado."));
    }
    @PostMapping("/votacoes/finalizar") public VotacaoService.ResultadoEnvio finalizar(@Valid @RequestBody VotacaoRequest request) {
        return service.finalizar(request);
    }
}