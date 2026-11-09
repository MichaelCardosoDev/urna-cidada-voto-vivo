package br.edu.urnacidada.api;

import br.edu.urnacidada.config.*;
import br.edu.urnacidada.domain.RepositorioVotos;
import br.edu.urnacidada.service.FinalizacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UrnaController.class, properties = {
        "app.firebase.app-check-required=false", "app.cors.allowed-origins=http://localhost:8080"})
@Import({EleicaoConfig.class, FinalizacaoService.class, SecurityConfig.class, FirebaseProtectionFilter.class})
class UrnaControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean RepositorioVotos repo;
    @MockitoBean com.google.firebase.FirebaseApp firebaseApp;
    static final String VALID = """
        {"idCedula":"test-1","escolhas":[
        {"cargoId":"deputado-federal","tipo":"VALIDO","numero":"1234"},
        {"cargoId":"presidente","tipo":"VALIDO","numero":"11"}]}
        """;
    @Test void healthNaoAfirmaConexaoFirebase() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.persistencia").value("nao-verificada"));
    }
    @Test void listaDoisCargosComDigitosCorretos() throws Exception {
        mvc.perform(get("/api/cargos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].digitos").value(4)).andExpect(jsonPath("$[1].digitos").value(2));
    }
    @Test void listaSeteCandidatos() throws Exception {
        mvc.perform(get("/api/candidatos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(7));
    }
    @Test void encontraCandidatoFicticio() throws Exception {
        mvc.perform(get("/api/candidatos/deputado-federal/1234")).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Aurora Ventania"));
    }
    @Test void candidatoInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/candidatos/presidente/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.ok").value(false));
    }
    @Test void finalizaAposPersistir() throws Exception {
        when(repo.isNuvem()).thenReturn(true);
        mvc.perform(post("/api/votacoes/finalizar").contentType("application/json").content(VALID))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true)).andExpect(jsonPath("$.nuvem").value(true));
        verify(repo).registrarCedula(eq("test-1"), argThat(v -> v.size() == 2 && v.get(0).numero().equals("1234")));
    }
    @Test void rejeitaClassificacaoForjada() throws Exception {
        mvc.perform(post("/api/votacoes/finalizar").contentType("application/json").content(VALID.replace("1234", "9999")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repo);
    }
    @Test void rejeitaCargoInvertido() throws Exception {
        mvc.perform(post("/api/votacoes/finalizar").contentType("application/json").content(VALID.replace("deputado-federal", "presidente")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repo);
    }
    @Test void rejeitaIdentificadorInvalido() throws Exception {
        mvc.perform(post("/api/votacoes/finalizar").contentType("application/json").content(VALID.replace("test-1", "../escape")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repo);
    }
    @Test void erroDeGravacaoRetorna503SemSucesso() throws Exception {
        doThrow(new RuntimeException("segredo interno")).when(repo).registrarCedula(anyString(), anyList());
        mvc.perform(post("/api/votacoes/finalizar").contentType("application/json").content(VALID))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.ok").value(false))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("segredo interno"))));
    }
    @Test void rejeitaOrigemCorsNaoAutorizada() throws Exception {
        mvc.perform(options("/api/votacoes/finalizar").header("Origin", "https://nao-autorizado.example")
                .header("Access-Control-Request-Method", "POST")).andExpect(status().isForbidden());
    }
    @Test void aceitaSomenteOrigemCorsConfigurada() throws Exception {
        mvc.perform(options("/api/votacoes/finalizar").header("Origin", "http://localhost:8080")
                .header("Access-Control-Request-Method", "POST")).andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8080"));
    }
    @Test void administrativoSemTokenNaoPodeAcessar() throws Exception {
        mvc.perform(get("/api/admin/oficinas")).andExpect(status().isUnauthorized());
    }
}