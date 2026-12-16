package bowling;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Partie de bowling pour plusieurs joueurs.
 * Délègue le calcul du score de chaque joueur à une {@link PartieMonoJoueur}.
 */
public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	private static final String PARTIE_TERMINEE = "Partie terminée";

	private final Map<String, PartieMonoJoueur> parties = new LinkedHashMap<>();
	private String[] joueurs;
	private int indexJoueurCourant;
	private boolean demarree = false;
	private boolean terminee = false;

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur");
		}
		Map<String, PartieMonoJoueur> nouvelles = new LinkedHashMap<>();
		for (String nom : nomsDesJoueurs) {
			if (nom == null || nouvelles.put(nom, new PartieMonoJoueur()) != null) {
				throw new IllegalArgumentException("Nom de joueur invalide ou en double");
			}
		}
		parties.clear();
		parties.putAll(nouvelles);
		joueurs = nomsDesJoueurs.clone();
		indexJoueurCourant = 0;
		terminee = false;
		demarree = true;
		return messageProchainTir();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (!demarree) {
			throw new IllegalStateException("La partie n'est pas démarrée");
		}
		if (terminee) {
			throw new IllegalStateException(PARTIE_TERMINEE);
		}
		PartieMonoJoueur courante = parties.get(joueurs[indexJoueurCourant]);
		boolean memeJoueurRejoue = courante.enregistreLancer(nombreDeQuillesAbattues);
		if (!memeJoueurRejoue) {
			indexJoueurCourant = (indexJoueurCourant + 1) % joueurs.length;
		}
		if (parties.values().stream().allMatch(PartieMonoJoueur::estTerminee)) {
			terminee = true;
			return PARTIE_TERMINEE;
		}
		return messageProchainTir();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		PartieMonoJoueur partie = parties.get(nomDuJoueur);
		if (partie == null) {
			throw new IllegalArgumentException("Joueur inconnu");
		}
		return partie.score();
	}

	private String messageProchainTir() {
		String nom = joueurs[indexJoueurCourant];
		PartieMonoJoueur p = parties.get(nom);
		return String.format("Prochain tir : joueur %s, tour n° %d, boule n° %d",
				nom, p.numeroTourCourant(), p.numeroProchainLancer());
	}
}
