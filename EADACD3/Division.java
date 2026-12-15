import java.util.ArrayList;

public class Division extends Expression {

    private ArrayList<Expression> expressions = new ArrayList<>();

    public void add(Expression e) {
        expressions.add(e);
    }

    public double evaluate() {
        double dividendo = expressions.get(0).evaluate();
        double divisor = expressions.get(1).evaluate();
        return dividendo / divisor;
    }
}
