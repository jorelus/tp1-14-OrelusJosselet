package mbds.haiti.tp014orelusjosselet;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import java.io.Serializable;
import java.util.Locale;

/**
 * Classe de service pour les modificateurs de question.
 * Un modificateur de question prend en entrée une question et retourne
 * la question modifiée.
 */
@Dependent // Portée CDI pour rendre la classe injectable par CDI dans les autres classes.
// Portée Dependent : l'instance sera supprimée quand la classe qui l'a injectée sera supprimée.
public class Modificateur implements Serializable { // Car CDI peut mettre l'instance en mémoire secondaire.

    @Inject
    private JsonAdapterPourGemini jsonAdapter;

    /**
     * Envoie la question à l'IA et récupère l'interaction complète (JSON + Texte).
     *
     * @param question la question de l'utilisateur.
     * @param roleSysteme le rôle de l'IA (transmis lors de la première requête).
     * @return un objet LlmInteraction contenant les JSON et la réponse texte.
     * @throws RequeteException si l'appel à l'API échoue.
     */

    public LlmInteraction modifier(String question, String roleSysteme) throws RequeteException {
        if (roleSysteme != null) {
            jsonAdapter.setSystemRole(roleSysteme);
        }
        // Appelle Gemini via l'adaptateur
        return jsonAdapter.envoyerRequete(question);
    }

}
