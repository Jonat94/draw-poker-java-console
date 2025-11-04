import java.util.List;
import java.util.Random;
import java.util.Scanner;

import java.util.ArrayList;
import java.util.Collections;

public class DrawPoker {

	private List<CARDS> deck = new ArrayList<CARDS>();
	private List<CARDS> hand = new ArrayList<CARDS>();
	private int sizeRanking = 15;
	private int credit = 0;
	private int bet = 0;
	private int dealingTurn = 0;
	private int turn = 0;
	private List<CARDS> selection = new ArrayList<CARDS>();
	private STATES currentState = STATES.Start;
	public static Scanner sc = new Scanner(System.in);

	public static void main(String[] args) {
		DrawPoker game ;
		int credit=300;
		if(args.length == 1)
	    {
			try {
				credit = Integer.parseInt(args[0]);
			}
		    catch(Exception e) {
		        	System.out.println("Proper Usage is: java program credit");
		        	System.exit(0);
		    }
		 }
		game = new DrawPoker(credit);
		game.start();
	}

	public DrawPoker(int cred) {
		for (STATES st : STATES.values()) {
			st.setApp(this);
		}
		this.credit = cred;

	}
	
	public void start() {
		while (currentState != STATES.Exit)
			processState();
		System.out.println("Au revoir!! :)");
		DrawPoker.sc.close();
	}

	public void processState() {
		currentState = currentState.etatSuivant();
		// System.out.println("----->etat courant:" + currentState);
	}

	public void initTurn() {
		initDeck();
		this.hand.clear();
		this.selection.clear();
		this.bet = 0;
		this.dealingTurn = 0;
		this.turn++;
	}

	public void initDeck() {
		deck.clear();
		for (CARDS c : CARDS.values()) {
			deck.add(c);
		}
	}

	public boolean bet() {
		int mise = 0;
	
		System.out.println("Combien voulez vous miser :");
		mise = DrawPoker.sc.nextInt();
		if (mise > this.credit) {
			System.out.println("Mise incorrect, vous n'avez pas suffisemment sur votre credit");
			return false;
		} else if (mise == 0) {
			System.out.println("Mise incorrect, vous devez miser plus que 0");
			return false;
		}
		this.bet = mise;
		this.credit -= mise;
		System.out.println("Mise :" + this.bet);
		System.out.println("Credit :" + this.credit);
		return true;
	}

	public void selectCard() throws Exception {
		int choix = 0;
		do {

			int[] sel = new int[this.hand.size()];
			this.selection.clear();
			boolean continueLoop = true;

			// Séléction des cartes de la main à retirer
			do {
				System.out.println(
						"Entrez un par un [entree] les numeros des cartes à changer ([1-5] - [0] pour arreter)");
				displayHand();
				choix = DrawPoker.sc.nextInt();
				if(choix < 0 || choix > 5)
					throw new Exception("choix incorect");
				if (choix == 0)
					continueLoop = false;
				else {
					displayCard(this.hand.get(choix - 1));
					sel[choix - 1] = 1;
				}
			} while (continueLoop);

			// Ajout des cartes séléctionnées à la liste des cartes à enlever
			for (int i = 0; i < sel.length; i++) {
				if (sel[i] == 1)
					this.selection.add(this.hand.get(i));
			}
			displayHand();

			System.out.println("Carte a retirer:" + this.selection);
			System.out.println("Souhaitez vous valider votre séléction ou bien la modifier ? [1-valider 0-refaire]");
			choix = sc.nextInt();
			if(choix !=0 && choix != 1)
				throw new Exception("choix incorect");
		} while (choix == 0);

		// Suppression des cartes choisis de la main du joueur
		for (int i = 0; i < this.selection.size(); i++)
			this.hand.remove(this.selection.get(i));
	}

	public void displayCard(CARDS card) {
		System.out.println(card);
	}

	public void displayHand() {
		System.out.println("Hand" + this.hand);
	}

	public void drawCard() {
		int cardIdx = 0;
		Random r = new Random();
		cardIdx = r.nextInt(deck.size());
		this.hand.add(deck.get(cardIdx));
		this.deck.remove(cardIdx);
		Collections.sort(hand);
	}

	public boolean playAgain() throws Exception {
		int choix = 0;
		if (credit > 0) {
			System.out.println("Voulez vous continuer à jouer ? [1-oui 0-non]");
			choix = DrawPoker.sc.nextInt();
			if(choix !=0 && choix != 1)
				throw new Exception("choix incorect");
			return (choix == 1) ? true : false;
		} else {
			System.out.println("Vous n'avez plus de crédit, fin de partie.");
			return false;
		}

	}
	
	
	/*Hand evaluation methods*/

	public int[] convert() {
		int result[] = new int[this.sizeRanking];
		for (int i = 0; i < hand.size(); i++) {
			result[hand.get(i).value]++;
		}
		return result;
	}

	public void printRank() {
		for (int val : convert()) {
			System.out.print(val + " ");
		}
		System.out.println();
	}

	public FIGURES evaluate() {
		if (evalSet())
			return FIGURES.SET;
		else if (evalThreeOfKind() && evalOnePair())
			return FIGURES.FULL;
		else if (evalThreeOfKind())
			return FIGURES.THREEKIND;
		else if (evalTwoPair())
			return FIGURES.TWOPAIRS;
		else if (evalOnePair())
			return FIGURES.PAIR;
		return FIGURES.NONE;
	}

	public boolean evalSet() {
		for (int count : convert()) {
			if (count == 4) {
				return true;
			}
		}
		return false;
	}

	public boolean evalThreeOfKind() {
		for (int count : convert()) {
			if (count == 3) {
				return true;
			}
		}
		return false;
	}

	public boolean evalOnePair() {
		for (int count : convert()) {
			if (count == 2) {
				return true;
			}
		}
		return false;
	}

	public boolean evalTwoPair() {
		int cpt = 0;
		for (int count : convert()) {
			if (count == 2) {
				cpt++;
			}
		}
		if (cpt == 2)
			return true;
		else
			return false;
	}

	/*Getter and setters*/
	
	public List<CARDS> getHand() {
		return hand;
	}

	public int getBet() {
		return bet;
	}

	public int getDealingTurn() {
		return dealingTurn;
	}

	public void setDealingTurn(int dealingTurn) {
		this.dealingTurn = dealingTurn;
	}

	public int getCredit() {
		return credit;
	}

	public void setCredit(int credit) {
		this.credit = credit;
	}

	public int getTurn() {
		return turn;
	}

}
