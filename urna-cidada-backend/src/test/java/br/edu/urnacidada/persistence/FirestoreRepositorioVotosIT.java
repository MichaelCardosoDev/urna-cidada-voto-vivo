package br.edu.urnacidada.persistence;

import br.edu.urnacidada.domain.*;
import com.google.auth.oauth2.*;
import com.google.cloud.firestore.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.ObjectProvider;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@EnabledIfSystemProperty(named = "firebase.emulator", matches = "true")
class FirestoreRepositorioVotosIT {
    private Firestore db;
    private FirestoreRepositorioVotos repo;
    private static final List<EscolhaRegistrada> VOTOS = List.of(
            new EscolhaRegistrada("deputado-federal", TipoVoto.VALIDO, "1234"),
            new EscolhaRegistrada("presidente", TipoVoto.BRANCO, null));

    @BeforeEach void iniciar() throws Exception {
        String host = System.getenv("FIRESTORE_EMULATOR_HOST");
        assertNotNull(host, "O perfil emulator exige FIRESTORE_EMULATOR_HOST; nunca usa produção.");
        assertTrue(host.startsWith("127.0.0.1:") || host.startsWith("localhost:"));
        var response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://" + host
                + "/emulator/v1/projects/demo-urna-cidada/databases/(default)/documents"))
                .DELETE().build(), HttpResponse.BodyHandlers.discarding());
        assertEquals(200, response.statusCode());
        db = FirestoreOptions.newBuilder().setProjectId("demo-urna-cidada").setEmulatorHost(host)
                .setCredentials(GoogleCredentials.create(new AccessToken("emulator-only", new Date(Long.MAX_VALUE))))
                .build().getService();
        ObjectProvider<Firestore> provider = mock(ObjectProvider.class);
        when(provider.getObject()).thenReturn(db); repo = new FirestoreRepositorioVotos(provider);
    }
    @AfterEach void fechar() throws Exception { if (db != null) db.close(); }
    @Test void gravaAtomicoContaUmaVezEReciboNaoContemEscolhas() throws Exception {
        repo.registrarCedula("id-1", VOTOS); repo.registrarCedula("id-1", VOTOS);
        var totals = db.collection("resultados").document("simulacao-educativa-v1").get().get();
        assertEquals(1L, totals.getLong("simulacoes"));
        assertEquals(1L, totals.getLong("deputado-federal_1234"));
        assertEquals(1L, totals.getLong("presidente_branco"));
        var receipt = db.collection("recibos").document("id-1").get().get();
        assertEquals(Set.of("hash"), receipt.getData().keySet());
        assertFalse(repo.isNuvem());
    }
    @Test void concorrenciaMesmoIdNaoDuplicaContagem() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < 8; i++) futures.add(executor.submit(() -> { repo.registrarCedula("id-1", VOTOS); return null; }));
            for (var future : futures) future.get(30, TimeUnit.SECONDS);
        }
        assertEquals(1L, db.collection("resultados").document("simulacao-educativa-v1").get().get().getLong("simulacoes"));
    }
    @Test void idsDiferentesContamDuasCedulas() throws Exception {
        repo.registrarCedula("id-1", VOTOS); repo.registrarCedula("id-2", VOTOS);
        assertEquals(2L, db.collection("resultados").document("simulacao-educativa-v1").get().get().getLong("simulacoes"));
    }
    @Test void mesmoIdComConteudoDiferenteNaoAlteraTotais() throws Exception {
        repo.registrarCedula("id-1", VOTOS);
        assertThrows(Exception.class, () -> repo.registrarCedula("id-1", List.of(
                new EscolhaRegistrada("deputado-federal", TipoVoto.NULO, null), VOTOS.get(1))));
        assertEquals(1L, db.collection("resultados").document("simulacao-educativa-v1").get().get().getLong("simulacoes"));
    }
    @Test void clienteAnonimoNaoPodeEscreverContagens() throws Exception {
        String host = System.getenv("FIRESTORE_EMULATOR_HOST");
        var response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://" + host
                + "/v1/projects/demo-urna-cidada/databases/(default)/documents/resultados/ataque"))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString("{\"fields\":{\"simulacoes\":{\"integerValue\":\"999\"}}}"))
                .build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(403, response.statusCode());
    }
}