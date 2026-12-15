import java.util.ArrayList;

public class Subtraction extends Expression {

    private ArrayList<Expression> expressions = new ArrayList<>();

    public void add(Expression e) {
        expressions.add(e);
    }

    public double evaluate() {
        // minuendo - subtraendo
        double minuendo = expressions.get(0).evaluate();
        double subtraendo = expressions.get(1).evaluate();
        return minuendo - subtraendo;
    }
}
