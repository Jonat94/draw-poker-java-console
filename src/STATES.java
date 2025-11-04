
public enum STATES {

	Start {

		@Override
		public STATES etatSuivant() {
			app.initTurn();
			System.out.println("Tour:" + app.getTurn());
			System.out.println("Credit :" + app.getCredit());
			return Bet;
		}
	},
	Bet {

		@Override
		public STATES etatSuivant() {
			if (app.bet()) {
				return ReceiveCards;
			} else
				return this;
		}
	},
	ReceiveCards {

		@Override
		public STATES etatSuivant() {
			while (app.getHand().size() < 5)
				app.drawCard();
			// System.out.println("Deck :" + app.getDeck());
			System.out.println("Hand :" + app.getHand());

			if (app.getDealingTurn() == 0) {
				System.out.println(app.evaluate());
				app.setDealingTurn(1);
				return SelectCards;
			} else
				return Evaluate;
		}

	},
	SelectCards {

		@Override
		public STATES etatSuivant() {
			try {
				app.selectCard();
			} catch (Exception e) {
				e.printStackTrace();
				DrawPoker.sc.next();
				return this;
			}
			return ReceiveCards;
		}
	},
	Evaluate {

		@Override
		public STATES etatSuivant() {
			System.out.println(app.evaluate());
			System.out.println("Gain:" + (app.evaluate().multi * app.getBet()));
			app.setCredit(app.getCredit() + app.evaluate().multi * app.getBet());
			if (app.evaluate() != FIGURES.NONE)
				app.setCredit(app.getCredit() + app.getBet());
			System.out.println("Credit :" + app.getCredit());
			return EndTurn;
		}

	},
	EndTurn {

		@Override
		public STATES etatSuivant() {
			try {
				if(app.playAgain())
					return Start;
				else
					return Exit;
			} catch (Exception e) {
				e.printStackTrace();
				return this;
			}
		}

	},
	Exit {

		@Override
		public STATES etatSuivant() {
			return Exit;
		}

	};

	DrawPoker app;
	public abstract STATES etatSuivant();
	public void setApp(DrawPoker d) {
		this.app = d;
	}
}
