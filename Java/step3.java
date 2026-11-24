import java.util.Scanner;

public  class step3
{
    public static double add(double a,double b)
    {
        return a + b;
    }

    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Please enter the first digit:");
        double a = scanner.nextDouble();

        System.out.print("Please enter the second digit:");
        double b = scanner.nextDouble();

        double result = add(a,b);
        System.out.println("Result:" + result);

        scanner.close();
    }
}