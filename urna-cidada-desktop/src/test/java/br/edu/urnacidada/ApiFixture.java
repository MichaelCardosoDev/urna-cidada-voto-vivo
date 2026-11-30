package br.edu.urnacidada;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

final class ApiFixture implements AutoCloseable {
    final HttpServer server;
    final AtomicInteger posts = new AtomicInteger();
    volatile int status = 200;
    volatile String resposta = "{\"ok\":true,\"nuvem\":false}";
    volatile String ultimoEnvio;
    ApiFixture() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/health", e -> send(e, "{\"status\":\"UP\"}", 200));
        server.createContext("/api/cargos", e -> send(e, "[{\"id\":\"deputado-federal\",\"nome\":\"Deputado Federal\",\"digitos\":4},{\"id\":\"presidente\",\"nome\":\"Presidente\",\"digitos\":2}]", 200));
        server.createContext("/api/candidatos", e -> send(e, "[{\"id\":\"d1\",\"nome\":\"Aurora Ventania\",\"numero\":\"1234\",\"cargoId\":\"deputado-federal\",\"partido\":\"Partido fictício\",\"siglaPartido\":\"PF\",\"ativo\":true},{\"id\":\"p1\",\"nome\":\"Estela Horizonte\",\"numero\":\"12\",\"cargoId\":\"presidente\",\"partido\":\"Partido fictício\",\"siglaPartido\":\"PF\",\"ativo\":true}]", 200));
        server.createContext("/api/votacoes/finalizar", e -> { posts.incrementAndGet(); ultimoEnvio = new String(e.getRequestBody().readAllBytes(), StandardCharsets.UTF_8); send(e, resposta, status); });
        server.start();
    }
    private static void send(com.sun.net.httpserver.HttpExchange e, String body, int status) throws java.io.IOException {
        byte[] data = body.getBytes(StandardCharsets.UTF_8); e.getResponseHeaders().set("Content-Type", "application/json"); e.sendResponseHeaders(status, data.length); e.getResponseBody().write(data); e.close();
    }
    String url() { return "http://127.0.0.1:" + server.getAddress().getPort(); }
    public void close() { server.stop(0); }
}