package br.edu.urnacidada.persistence;

import br.edu.urnacidada.domain.EscolhaRegistrada;
import br.edu.urnacidada.domain.RepositorioVotos;
import br.edu.urnacidada.domain.TipoVoto;
import com.google.cloud.firestore.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Repository;

/** Uma transação cria recibo idempotente e soma agregados. Nenhuma cédula bruta ou
 * identidade do participante é armazenada; recibo contém somente hash de conteúdo. */
@Repository
public class FirestoreRepositorioVotos implements RepositorioVotos {
    private final ObjectProvider<Firestore> provider;
    public FirestoreRepositorioVotos(ObjectProvider<Firestore> provider) { this.provider = provider; }
    @Override public boolean isNuvem() { return System.getenv("FIRESTORE_EMULATOR_HOST") == null; }

    @Override public void registrarCedula(String id, List<EscolhaRegistrada> escolhas) throws Exception {
        if (id == null || !id.matches("[a-zA-Z0-9-]{1,100}") || escolhas.isEmpty()) {
            throw new IllegalArgumentException("Cédula inválida.");
        }
        String canonical = escolhas.stream().map(e -> e.cargoId() + ":" + e.tipo() + ":" + e.numero())
                .reduce("", (a, b) -> a + "|" + b);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8)));
        Firestore db = provider.getObject();
        DocumentReference receipt = db.collection("recibos").document(id);
        DocumentReference totals = db.collection("resultados").document("simulacao-educativa-v1");
        db.runTransaction(tx -> {
            DocumentSnapshot existing = tx.get(receipt).get();
            if (existing.exists()) {
                if (!hash.equals(existing.getString("hash"))) throw new IllegalArgumentException("Identificador reutilizado com conteúdo diferente.");
                return null;
            }
            Map<String, Object> increments = new LinkedHashMap<>();
            increments.put("simulacoes", FieldValue.increment(1L));
            for (EscolhaRegistrada escolha : escolhas) {
                String key = escolha.cargoId() + "_" + switch (escolha.tipo()) {
                    case VALIDO -> escolha.numero();
                    case LEGENDA -> "legenda_" + escolha.numero();
                    default -> escolha.tipo().name().toLowerCase(java.util.Locale.ROOT);
                };
                increments.put(key, FieldValue.increment(1L));
            }
            tx.create(receipt, Map.of("hash", hash));
            tx.set(totals, increments, SetOptions.merge());
            return null;
        }).get(12, TimeUnit.SECONDS);
    }
}