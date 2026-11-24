import java.util.Scanner;

public class step1 {
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        System.out.print("请输入一个数字：");

        double a = scanner.nextDouble();

        System.out.println("你输入的是：" + a);

        scanner.close();
    }
}
