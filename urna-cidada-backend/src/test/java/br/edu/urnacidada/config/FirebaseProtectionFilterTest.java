package br.edu.urnacidada.config;

import com.google.firebase.FirebaseApp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FirebaseProtectionFilterTest {
    @Test void escritaSemAppCheckEhBloqueadaAntesDoFirebase() throws Exception {
        ObjectProvider<FirebaseApp> provider = mock(ObjectProvider.class);
        var filter = new FirebaseProtectionFilter(provider, true);
        var request = new MockHttpServletRequest("POST", "/api/votacoes/finalizar");
        request.setServletPath("/api/votacoes/finalizar");
        var response = new MockHttpServletResponse(); var chain = new MockFilterChain();
        filter.doFilter(request, response, chain);
        assertEquals(403, response.getStatus()); assertNull(chain.getRequest());
        verifyNoInteractions(provider);
    }
    @Test void modoLocalExplicitoPermiteContinuarSemAppCheck() throws Exception {
        ObjectProvider<FirebaseApp> provider = mock(ObjectProvider.class);
        var filter = new FirebaseProtectionFilter(provider, false);
        var request = new MockHttpServletRequest("POST", "/api/votacoes/finalizar");
        request.setServletPath("/api/votacoes/finalizar");
        var chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        assertNotNull(chain.getRequest()); verifyNoInteractions(provider);
    }
}