package br.edu.urnacidada.client;

import br.edu.urnacidada.domain.*;
import com.fasterxml.jackson.databind.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

/** HTTP somente; jamais grava diretamente no Firestore nem inventa confirmação. */
public final class ApiClient {
    public record EscolhaEnvio(String cargoId, TipoVoto tipo, String numero) { }
    public record Recibo(boolean ok, boolean nuvem) { }
    private final URI base;
    private final String appCheck;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper();

    public ApiClient(String url, String appCheck) {
        base = URI.create(url.replaceAll("/+$", ""));
        if (!Set.of("http", "https").contains(base.getScheme()) || base.getHost() == null
                || base.getUserInfo() != null || base.getQuery() != null || base.getFragment() != null
                || (base.getPath() != null && !base.getPath().isEmpty())) throw new IllegalArgumentException("Use a origem da API, sem /api ou credenciais.");
        if ("http".equals(base.getScheme()) && !Set.of("localhost", "127.0.0.1", "[::1]").contains(base.getHost()))
            throw new IllegalArgumentException("API remota exige HTTPS.");
        this.appCheck = appCheck;
    }
    private JsonNode request(String path, Object payload) throws IOException, InterruptedException {
        var builder = HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofSeconds(20)).header("Accept", "application/json");
        if (payload == null) builder.GET();
        else {
            builder.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload)));
            if (appCheck != null && !appCheck.isBlank()) builder.header("X-Firebase-AppCheck", appCheck);
        }
        var response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new IOException("API recusou a operação (HTTP " + response.statusCode() + "). Verifique o backend e sua configuração.");
        return json.readTree(response.body());
    }
    public Eleicao carregarEleicao() throws IOException, InterruptedException {
        if (!"UP".equals(request("/api/health", null).path("status").asText())) throw new IOException("Backend indisponível.");
        var cargos = request("/api/cargos", null);
        var candidatos = request("/api/candidatos", null);
        if (!cargos.isArray() || cargos.size() != 2 || !candidatos.isArray()) throw new IOException("Catálogo incompatível.");
        List<Cargo> lista = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            JsonNode item = cargos.get(i);
            String id = i == 0 ? "deputado-federal" : "presidente";
            int digitos = i == 0 ? 4 : 2;
            if (!id.equals(item.path("id").asText()) || item.path("digitos").asInt() != digitos) throw new IOException("Ordem ou dígitos incompatíveis.");
            Cargo cargo = i == 0 ? new CargoProporcional(id, item.path("nome").asText()) : new CargoMajoritario(id, item.path("nome").asText());
            for (JsonNode c : candidatos) if (id.equals(c.path("cargoId").asText()) && c.path("ativo").asBoolean())
                cargo.adicionarCandidato(new Candidato(c.path("id").asText(), c.path("nome").asText(), c.path("numero").asText(), id, c.path("partido").asText(), c.path("siglaPartido").asText()));
            lista.add(cargo);
        }
        return new Eleicao("Simulação Educativa", lista);
    }
    public Recibo finalizar(String idCedula, List<EscolhaEnvio> escolhas) throws IOException, InterruptedException {
        JsonNode result = request("/api/votacoes/finalizar", Map.of("idCedula", idCedula, "escolhas", escolhas));
        if (!result.path("ok").isBoolean() || !result.path("ok").booleanValue() || !result.path("nuvem").isBoolean())
            throw new IOException("O backend não confirmou o registro.");
        return new Recibo(true, result.path("nuvem").booleanValue());
    }
}