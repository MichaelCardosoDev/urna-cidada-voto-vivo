package br.edu.urnacidada.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.AccessToken;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.Firestore;
import java.io.IOException;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/** ADC em produção; token não secreto somente para o emulador local. Inicialização lazy:
 * health/catálogo funcionam sem credenciais; gravações falham explicitamente, sem fallback. */
@Configuration
public class FirebaseConfig {
    @Bean(destroyMethod = "delete") @Lazy
    public FirebaseApp firebaseApp(@Value("${app.firebase.project-id}") String projectId) throws IOException {
        if (projectId.isBlank()) throw new IllegalStateException("FIREBASE_PROJECT_ID obrigatório.");
        boolean emulador = System.getenv("FIRESTORE_EMULATOR_HOST") != null;
        if (emulador && !projectId.startsWith("demo-")) {
            throw new IllegalStateException("Emulador exige project-id demo- para impedir acesso à produção.");
        }
        GoogleCredentials credentials = emulador
                ? GoogleCredentials.create(new AccessToken("emulator-only", new Date(Long.MAX_VALUE)))
                : GoogleCredentials.getApplicationDefault();
        return FirebaseApp.initializeApp(FirebaseOptions.builder().setProjectId(projectId)
                .setCredentials(credentials).build(), "urna-cidada");
    }

    @Bean(destroyMethod = "close") @Lazy
    public Firestore firestore(ObjectProvider<FirebaseApp> app) { return FirestoreClient.getFirestore(app.getObject()); }
}