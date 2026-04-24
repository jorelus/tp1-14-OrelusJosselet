package mbds.haiti.tp014orelusjosselet;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;

import java.io.Serializable;

public class LlmClientPourGemini implements Serializable {
    // Remplacer par votre clé API
    private final String API_KEY = "AIzaSyB-3q76yj80-93Q6PQFyY_3k7hMd0Uoq8I";
    private final String URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + API_KEY;

    public Response envoyerRequete(Entity<String> entity) {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target(URL);
        return target.request().post(entity);
    }
}
