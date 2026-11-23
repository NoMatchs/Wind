package com.example;

import java.util.Scanner;

public class Calculator {

    // 加法
    public static double add(double a, double b) {
        return a + b;
    }

    // 减法
    public static double sub(double a, double b) {
        return a - b;
    }

    // 乘法
    public static double mul(double a, double b) {
        return a * b;
    }

    // 除法：除数为 0 时抛异常
    public static double div(double a, double b) {
        if (b == 0) {
            throw new ArithmeticException("除数不能为 0");
        }
        return a / b;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("===== 简易计算器 =====");

        while (true) {
            try {
                // 1. 读第一个数
                System.out.print("请输入第一个数字（输入 q 退出）：");
                String firstInput = scanner.next();
                if (firstInput.equalsIgnoreCase("q")) {
                    System.out.println("再见！");
                    break;
                }
                double a = Double.parseDouble(firstInput);

                // 2. 读运算符
                System.out.print("请输入运算符 (+, -, *, /)：");
                String op = scanner.next();

                // 3. 读第二个数
                System.out.print("请输入第二个数字：");
                double b = Double.parseDouble(scanner.next());

                // 4. 根据运算符计算结果
                double result;
                switch (op) {
                    case "+":
                        result = add(a, b);
                        break;
                    case "-":
                        result = sub(a, b);
                        break;
                    case "*":
                        result = mul(a, b);
                        break;
                    case "/":
                        result = div(a, b);
                        break;
                    default:
                        System.out.println("不支持的运算符：" + op);
                        continue; // 跳过本次循环，重新开始
                }

                System.out.println("结果：" + a + " " + op + " " + b + " = " + result);
                System.out.println("------------------------");

            } catch (NumberFormatException e) {
                System.out.println("输入的不是合法数字，请重新输入。");
            } catch (ArithmeticException e) {
                System.out.println("计算出错：" + e.getMessage());
            }
        }

        scanner.close();
    }
}