import java.util.*;
public class execute {
    public static void main(String[] args) {
        int x = 10;
        int y = 20;
        System.out.println("Sum is" + " " + x + y);
        for (int i = 0; i < 5; i++) {
            System.out.println("i =" + " " + i);
        }
        if (x > y) {
            System.out.println("x is greater");
            } else {
            System.out.println("y is greater");
        }
        greet("Bob");
    }
    public static void greet(String name) {
            System.out.println("Hello" + " " + name);
    }
}
