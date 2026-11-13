package br.edu.urnacidada.config;

import com.google.cloud.firestore.Firestore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

/** Exercita a configuração Spring real, não apenas o adaptador com provider mockado. */
@SpringBootTest(properties={"app.firebase.project-id=demo-urna-cidada", "app.firebase.app-check-required=false"})
@EnabledIfSystemProperty(named="firebase.emulator", matches="true")
class FirebaseWiringIT {
    @Autowired ObjectProvider<Firestore> firestore;
    @Test void beanLazyConectaAoEmuladorSemProxyDeFirebaseApp() throws Exception {
        assertNotNull(System.getenv("FIRESTORE_EMULATOR_HOST"));
        var document = firestore.getObject().collection("resultados").document("wiring-test");
        document.set(java.util.Map.of("teste",true)).get(); assertEquals(true, document.get().get().getBoolean("teste")); document.delete().get();
    }
}