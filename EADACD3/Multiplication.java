import java.util.ArrayList;

public class Multiplication extends Expression {

    private ArrayList<Expression> expressions = new ArrayList<>();

    public void add(Expression e) {
        expressions.add(e);
    }

    public double evaluate() {
        double result = 1;
        for (Expression e : expressions) {
            result *= e.evaluate();
        }
        return result;
    }
}
