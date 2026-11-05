// WeChatPay.java
package dowork;

public class WeChatPay extends Payment {

    public WeChatPay(String accountName, double balance) {
        super(accountName, balance);
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getPayType() {
        return "微信支付";
    }
}