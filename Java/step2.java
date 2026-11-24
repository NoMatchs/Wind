import java.util.Scanner;

public class step2 {
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        System.out.print("请输入第一个数字：");
        double a = scanner.nextDouble();

        System.out.print("请输入第二个数字：");
        double b = scanner.nextDouble();

        Double result = a + b;
        System.out.println("结果：" + a + " + " + b + " = " + result);

        scanner.close();
    }
    
}
