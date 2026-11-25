package ComprehensiveExperiment;

// ==================== TicketWindow.java ====================
import java.time.LocalDateTime;

public class TicketWindow implements Runnable {
    private final String windowName;
    private final TicketCenter center;

    public TicketWindow(String windowName, TicketCenter center) {
        this.windowName = windowName;
        this.center = center;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Ticket ticket = center.sellTicket();
                LocalDateTime sellTime = LocalDateTime.now();
                System.out.println(windowName + " 卖出票：" + ticket.getId());
                center.recordSale(windowName, ticket.getId(), sellTime);
            } catch (SoldOutException e) {
                System.out.println("票已售罄，" + windowName + " 停止售票");
                break;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(windowName + " 被中断，停止售票");
                break;
            }
        }
    }

    public String getWindowName() {
        return windowName;
    }
}