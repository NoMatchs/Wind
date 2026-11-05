// CreditCardPay.java
package dowork;

public class CreditCardPay extends Payment {
    private double creditLimit;

    public CreditCardPay(String accountName, double balance, double creditLimit) {
        super(accountName, balance);
        this.creditLimit = creditLimit;
    }

    @Override
    public boolean pay(double amount) {
        if (balance + creditLimit >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getPayType() {
        return "信用卡支付";
    }

    @Override
    public String toString() {
        return "CreditCardPay[accountName=" + accountName
                + ", balance=" + balance
                + ", creditLimit=" + creditLimit + "]";
    }
}