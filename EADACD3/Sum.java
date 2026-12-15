import java.util.ArrayList;

public class Sum extends Expression {

    private ArrayList<Expression> expressions = new ArrayList<>();

    public void add(Expression e) {
        expressions.add(e);
    }

    public double evaluate() {
        double soma = 0;
        for (Expression e : expressions) {
            soma += e.evaluate();
        }
        return soma;
    }
}
