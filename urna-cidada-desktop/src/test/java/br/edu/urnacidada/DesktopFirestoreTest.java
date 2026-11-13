package br.edu.urnacidada;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.view.*;
import com.fasterxml.jackson.databind.*;
import java.net.URI;
import java.net.http.*;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.*;

/** Integração real: janela Swing → servidor Spring Boot separado → Firestore Emulator. */
@EnabledIfSystemProperty(named="desktop.integration", matches="true")
class DesktopFirestoreTest {
    JsonNode totals() throws Exception {
        String host = System.getenv("FIRESTORE_EMULATOR_HOST"); assertNotNull(host); assertEquals("127.0.0.1:8085", host);
        var r = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://" + host + "/v1/projects/demo-urna-cidada/databases/(default)/documents/resultados/simulacao-educativa-v1")).header("Authorization", "Bearer owner").GET().build(), HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() == 404) return new ObjectMapper().createObjectNode(); assertEquals(200, r.statusCode()); return new ObjectMapper().readTree(r.body()).path("fields");
    }
    long value(JsonNode n, String key) { return n.path(key).path("integerValue").asLong(); }
    @Test void swingRegistraBrancoNuloValidoReenvioENovaSimulacao() throws Exception {
        JsonNode before = totals(); ApiClient api = new ApiClient("http://127.0.0.1:8081", null);
        UrnaFrame f = SwingTest.edt(() -> { Tema.aplicar(); UrnaFrame frame = new UrnaFrame(api); frame.setVisible(true); return frame; });
        try {
            capture(f, "inicio");
            click(f, "INICIAR"); SwingTest.await(() -> f.controller() != null);
            for (String d : new String[]{"1","2","3","4"}) click(f,d);
            capture(f, "candidato"); click(f,"CONFIRMA"); click(f,"BRANCO"); click(f,"CONFIRMA");
            SwingTest.await(() -> f.mensagemRegistro().contains("EMULADOR"));
            var controller = SwingTest.edt(f::controller); assertFalse(controller.enviar(api).nuvem()); // repetição da mesma cédula
            JsonNode one = totals(); assertEquals(value(before,"simulacoes") + 1, value(one,"simulacoes")); assertEquals(value(before,"deputado-federal_1234") + 1, value(one,"deputado-federal_1234")); assertEquals(value(before,"presidente_branco") + 1, value(one,"presidente_branco"));
            click(f,"NOVA"); for (int i=0;i<4;i++) click(f,"9"); click(f,"CONFIRMA"); click(f,"1"); click(f,"1"); click(f,"CONFIRMA");
            SwingTest.await(() -> f.mensagemRegistro().contains("EMULADOR")); JsonNode two = totals();
            assertEquals(value(before,"simulacoes") + 2, value(two,"simulacoes")); assertEquals(value(before,"deputado-federal_nulo") + 1, value(two,"deputado-federal_nulo")); assertEquals(value(before,"presidente_11") + 1, value(two,"presidente_11"));
            String path = System.getProperty("desktop.screenshot"); if (path != null) SwingTest.edt(() -> { var image = new java.awt.image.BufferedImage(f.getWidth(), f.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB); var g = image.createGraphics(); f.paint(g); g.dispose(); javax.imageio.ImageIO.write(image,"png",new java.io.File(path)); return null; });
        } finally { SwingTest.edt(() -> { f.dispose(); return null; }); }
    }
    void capture(UrnaFrame f, String stage) throws Exception {
        String path = System.getProperty("desktop.screenshot"); if (path == null) return;
        SwingTest.edt(() -> { var image = new java.awt.image.BufferedImage(f.getWidth(), f.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB); var g = image.createGraphics(); f.paint(g); g.dispose(); javax.imageio.ImageIO.write(image,"png",new java.io.File(path.replace(".png", "-" + stage + ".png"))); return null; });
    }
    void click(UrnaFrame f, String name) throws Exception { SwingTest.edt(() -> { f.botao(name).doClick(); return null; }); }
}