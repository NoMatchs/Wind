// Payment.java
package dowork;

public abstract class Payment implements Payable {
    protected String accountName;
    protected double balance;

    public Payment(String accountName, double balance) {
        this.accountName = accountName;
        this.balance = balance;
    }

    public final void printReceipt(double amount) {
        System.out.println("账户[" + accountName + "] 本次支付：" + amount + " 元");
    }

    @Override
    public String toString() {
        return "Payment[accountName=" + accountName + ", balance=" + balance + "]";
    }

    @Override
    public abstract String getPayType();
}