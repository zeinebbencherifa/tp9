package bowling;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartieMultiJoueursTest {

	private IPartieMultiJoueurs partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	void exempleDeLEnonce() {
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(new String[] { "Pierre", "Paul" }));
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 2", partie.enregistreLancer(5));
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1", partie.enregistreLancer(3));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 1", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 2", partie.enregistreLancer(7));
		assertEquals("Prochain tir : joueur Paul, tour n° 2, boule n° 1", partie.enregistreLancer(3));
		assertEquals(18, partie.scorePour("Pierre"));
		assertEquals(10, partie.scorePour("Paul"));
	}

	@Test
	void joueurInconnu() {
		partie.demarreNouvellePartie(new String[] { "Pierre", "Paul" });
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> partie.scorePour("Jacques"));
		assertEquals("Joueur inconnu", e.getMessage());
	}

	@Test
	void scoreAvantDemarrage() {
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Pierre"));
	}

	@Test
	void tableauNull() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(null));
	}

	@Test
	void tableauVide() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(new String[0]));
	}

	@Test
	void nomNull() {
		assertThrows(IllegalArgumentException.class,
				() -> partie.demarreNouvellePartie(new String[] { "Pierre", null }));
	}

	@Test
	void nomEnDouble() {
		assertThrows(IllegalArgumentException.class,
				() -> partie.demarreNouvellePartie(new String[] { "Pierre", "Pierre" }));
	}

	@Test
	void lancerSansPartieDemarree() {
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	void unSeulJoueurRejoueAvecLeTourSuivant() {
		partie.demarreNouvellePartie(new String[] { "Solo" });
		assertEquals("Prochain tir : joueur Solo, tour n° 1, boule n° 2", partie.enregistreLancer(4));
		assertEquals("Prochain tir : joueur Solo, tour n° 2, boule n° 1", partie.enregistreLancer(4));
		assertEquals(8, partie.scorePour("Solo"));
	}

	@Test
	void partieTermineeAvecDesZeros() {
		partie.demarreNouvellePartie(new String[] { "Pierre", "Paul" });
		String retour = null;
		for (int i = 0; i < 40; i++) {
			retour = partie.enregistreLancer(0);
		}
		assertEquals("Partie terminée", retour);
		assertEquals(0, partie.scorePour("Pierre"));
		assertEquals(0, partie.scorePour("Paul"));
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(0));
	}

	@Test
	void partieParfaite() {
		partie.demarreNouvellePartie(new String[] { "Pierre", "Paul" });
		String retour = null;
		for (int i = 0; i < 24; i++) {
			retour = partie.enregistreLancer(10);
		}
		assertEquals("Partie terminée", retour);
		assertEquals(300, partie.scorePour("Pierre"));
		assertEquals(300, partie.scorePour("Paul"));
	}

	@Test
	void nouvellePartieRemetTout_AZero() {
		partie.demarreNouvellePartie(new String[] { "Pierre" });
		partie.enregistreLancer(5);
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(new String[] { "Paul" }));
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Pierre"));
		assertEquals(0, partie.scorePour("Paul"));
	}
}
