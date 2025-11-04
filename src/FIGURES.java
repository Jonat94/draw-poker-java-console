
public enum FIGURES {
PAIR(2), TWOPAIRS(3), THREEKIND(5), FULL(10), SET(20), NONE(0);
	int multi;
	FIGURES(int mu){
		this.multi=mu;
	}
}
