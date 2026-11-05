// TestPayment.java
package dowork;

public class TestPayment {
    public static void main(String[] args) {
        Payable[] payables = new Payable[2];
        payables[0] = new WeChatPay("张三", 1000);
        payables[1] = new CreditCardPay("李四", 500, 2000);

        for (Payable p : payables) {
            System.out.println("支付方式：" + p.getPayType());
            boolean success = p.pay(300);
            System.out.println("支付结果：" + success);
            if (success) {
                // 因为 printReceipt 定义在 Payment 中，需要向下转型
                ((Payment) p).printReceipt(300);
            }
            System.out.println();
        }

        System.out.println("完整信息：");
        System.out.println(payables[0].toString());
        System.out.println(payables[1].toString());
        System.out.println();

        WeChatPay w1 = new WeChatPay("王五", 800);
        WeChatPay w2 = new WeChatPay("王五", 800);
        System.out.println("w1.equals(w2) = " + w1.equals(w2));
    }
}