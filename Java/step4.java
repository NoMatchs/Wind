import java.util.Scanner;

public class step4 {
    public static double add(double a,double b) {return a + b;}
    public static double sub(double a,double b) {return a - b;}
    public static double mul(double a,double b) {return a * b;}
    public static double div(double a,double b) {return a / b;}

    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Please enter the first digit:");
        double a = scanner.nextDouble();

        System.out.print("Please enter the operator(+,-,*,/)->");
        String op = scanner.next();

        System.out.print("Please enter the second digit:");
        double b = scanner.nextDouble();


        double result = 0;
        switch(op){
            case "+":
                result = add(a,b); break;
            case "-":
                result = sub(a,b); break;
            case "*":
                result = mul(a,b); break;
            case "/":
                if(b == 0){
                    System.out.println("Error:division by zero");
                    scanner.close();
                    return ;
                }
                result = div(a,b);
                break;
            default:
                System.out.println("Unsupported operator:" + op);
                scanner.close();
                return ;

        }

        System.out.println("Result:" + a + " "  + op + " " + b + " = " + result);
        scanner.close();
    }
}


