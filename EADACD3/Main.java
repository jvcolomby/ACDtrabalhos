public class Main {

    public static void main(String[] args) {

        // 10 + 20
        Sum s1 = new Sum();
        s1.add(new Number(10));
        s1.add(new Number(20));

        // 50 - 5
        Subtraction s2 = new Subtraction();
        s2.add(new Number(50));
        s2.add(new Number(5));

        // (10 + 20) * (50 - 5)
        Multiplication m1 = new Multiplication();
        m1.add(s1);
        m1.add(s2);
        System.out.println("(10 + 20) x (50 - 5) = " + m1.evaluate());

        // 10 + 20 + 30
        Sum s3 = new Sum();
        s3.add(new Number(10));
        s3.add(new Number(20));
        s3.add(new Number(30));
        System.out.println("10 + 20 + 30 = " + s3.evaluate());

        // (10 + 20) * 5
        Sum s4 = new Sum();
        s4.add(new Number(10));
        s4.add(new Number(20));
        Multiplication m2 = new Multiplication();
        m2.add(s4);
        m2.add(new Number(5));
        System.out.println("(10 + 20) x 5 = " + m2.evaluate());

        // (100 - 20) / (5 + 3)
        Subtraction s5 = new Subtraction();
        s5.add(new Number(100));
        s5.add(new Number(20));
        Sum s6 = new Sum();
        s6.add(new Number(5));
        s6.add(new Number(3));
        Division d1 = new Division();
        d1.add(s5);
        d1.add(s6);
        System.out.println("(100 - 20) / (5 + 3) = " + d1.evaluate());

        // ((10 + 20) * 5) - ((100 / 4) + 7)
        Sum a1 = new Sum();
        a1.add(new Number(10));
        a1.add(new Number(20));
        Multiplication a2 = new Multiplication();
        a2.add(a1);
        a2.add(new Number(5));

        Division b1 = new Division();
        b1.add(new Number(100));
        b1.add(new Number(4));
        Sum b2 = new Sum();
        b2.add(b1);
        b2.add(new Number(7));

        Subtraction fim = new Subtraction();
        fim.add(a2);
        fim.add(b2);
        System.out.println("((10 + 20) x 5) - ((100 / 4) + 7) = " + fim.evaluate());
    }
}
