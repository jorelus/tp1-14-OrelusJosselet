package mbds.haiti.tp014orelusjosselet;


import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * Backing bean pour la page JSF index.xhtml.
 * Portée view pour conserver l'état de la conversation qui dure pendant plusieurs requêtes HTTP.
 * La portée view nécessite l'implémentation de Serializable (le backing bean peut être mis en mémoire secondaire).
 */
@Named
@ViewScoped
public class Bb implements Serializable {
    private boolean debug;
    private String texteRequeteJson;
    private String texteReponseJson;
    /**
     * Rôle "système" que l'on attribuera plus tard à un LLM.
     * Possible d'écrire un nouveau rôle dans la liste déroulante.
     */
    private String roleSysteme;

    /**
     * Quand le rôle est choisi par l'utilisateur dans la liste déroulante,
     * il n'est plus possible de le modifier (voir code de la page JSF), sauf si on veut un nouveau chat.
     */
    private boolean roleSystemeChangeable = true;

    /**
     * Liste de tous les rôles de l'API prédéfinis.
     */
    private List<SelectItem> listeRolesSysteme;

    /**
     * Dernière question posée par l'utilisateur.
     */
    private String question;

    /**
     * Dernière réponse de l'API OpenAI.
     */
    private String reponse = "";

    /**
     * La conversation depuis le début.
     */
    private StringBuilder conversation = new StringBuilder();

    /**
     * Service pour modifier la question et générer la réponse.
     */

    @Inject
    private Modificateur modificateur;

    /**
     * Contexte JSF. Utilisé pour qu'un message d'erreur s'affiche dans le formulaire.
     */
    @Inject
    private FacesContext facesContext;

    /**
     * Obligatoire pour un bean CDI (classe gérée par CDI), s'il y a un autre constructeur.
     */
    public Bb() {
    }

public String getRoleSysteme() {
    return roleSysteme;
    }

    public void setRoleSysteme(String roleSysteme) {
        this.roleSysteme = roleSysteme;
    }

    public boolean isRoleSystemeChangeable() {
        return roleSystemeChangeable;
    }

public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    /**
     * setter indispensable pour le textarea.
     *
     * @param reponse la réponse à la question.
     */
    public void setReponse(String reponse) {
        this.reponse = reponse;
    }


    public String getConversation() {
        return conversation.toString();
    }

    public void setConversation(String conversation) {
        this.conversation = new StringBuilder(conversation);
    }

    /**
     * Envoie la question au serveur.
     * En attendant de l'envoyer à un LLM, le serveur fait un traitement quelconque, juste pour tester :
     * Le traitement consiste à copier la question en minuscules et à l'entourer avec "||". Le rôle système
     * est ajouté au début de la première réponse.
     *
     * @return null pour rester sur la même page.
     */

    public String envoyer() {
        if (question == null || question.isBlank()) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Texte question vide", "Il manque le texte de la question");
            facesContext.addMessage(null, message);
            return null;
        }

        try {
            String roleSystemPourModification = null;
            if (this.conversation.isEmpty()) {
                roleSystemPourModification = this.roleSysteme;
                this.roleSystemeChangeable = false;
            } // <--- IL MANQUAIT CETTE ACCOLADE ICI

            // 1. Appeler le modificateur et récupérer l'objet interaction
            LlmInteraction interaction = this.modificateur.modifier(this.question, roleSystemPourModification);

            // 2. Mettre à jour la réponse texte
            this.reponse = interaction.reponseExtraite();

            // 3. METTRE À JOUR LES TEXTAREAS DE DEBUG
            this.texteRequeteJson = interaction.texteRequeteJson();
            this.texteReponseJson = interaction.texteReponseJson();

            afficheConversation();

        } catch (RequeteException e) {
            FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Erreur Gemini", e.getMessage());
            facesContext.addMessage(null, message);
            this.texteRequeteJson = e.getRequeteJson();
        }
        return null;
    }


    /**
     * Pour afficher la conversation dans le textArea de la page JSF.
     */
    private void afficheConversation() {
        this.conversation.append("== User:\n").append(question).append("\n== Serveur:\n").append(reponse).append("\n");
    }


    public List<SelectItem> getRolesSysteme() {
        if (this.listeRolesSysteme == null) {
            // Génère les rôles de l'API prédéfinis
            this.listeRolesSysteme = new ArrayList<>();
            // Vous pouvez évidemment écrire ces rôles dans la langue que vous voulez.
            String role = """
                    Vous êtes un assistant utile. Vous aidez l'utilisateur à trouver les informations dont il a besoin.
                     Si l'utilisateur pose une question, vous y répondez.
                    """;
            // 1er argument : la valeur du rôle, 2ème argument : le libellé du rôle
            this.listeRolesSysteme.add(new SelectItem(role, "Assistant"));

            role = """
                    Vous êtes un interprète. Vous traduisez de l'anglais vers le français et du français vers l'anglais.
                    Si l'utilisateur tape un texte en français, vous le traduisez en anglais.
                    Si l'utilisateur tape un texte en anglais, vous le traduisez en français.
                    Si le texte ne contient qu'un à trois mots, donnez quelques exemples d'utilisation 
                    de ces mots en anglais.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Traducteur Anglais-Français"));

            role = """
                    Vous êtes un guide touristique. Si l'utilisateur tape le nom d'un pays ou d'une ville, 
                    vous lui indiquez quels sont les principaux lieux à visiter dans le pays ou la ville et 
                    vous lui indiquez le prix moyen d'un repas.
                    """;
            this.listeRolesSysteme.add(new SelectItem(role, "Guide touristique"));
        }

        return this.listeRolesSysteme;
    }

    public void toggleDebug() {
        this.debug = !this.debug;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public String getTexteRequeteJson() {
        return texteRequeteJson;
    }

    public void setTexteRequeteJson(String texteRequeteJson) {
        this.texteRequeteJson = texteRequeteJson;
    }

    public String getTexteReponseJson() {
        return texteReponseJson;
    }

    public void setTexteReponseJson(String texteReponseJson) {
        this.texteReponseJson = texteReponseJson;
    }

    public String nouveauChat() {
        return "index.xhtml?faces-redirect=true";
    }
}
