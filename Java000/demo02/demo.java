package demo02;

class A {
    static int x = 0;
    static {
        x += 5;

    }

    public static void show() {
        System.out.println(x);
    }
}

public class demo {
    public static void main(String[] args) {
        A.show();
        A.x += 10;
        A.show();
    }
}
