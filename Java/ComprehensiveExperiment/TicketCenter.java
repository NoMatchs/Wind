package ComprehensiveExperiment;

// ==================== TicketCenter.java ====================
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TicketCenter {
    private final Queue<Ticket> ticketPool = new LinkedList<>();
    private final List<SaleRecord> saleRecords = Collections.synchronizedList(new ArrayList<>());
    private final Map<Integer, SaleRecord> soldMap = new ConcurrentHashMap<>();
    private final Object lock = new Object();
    private volatile boolean soldOut = false;

    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public TicketCenter(int ticketCount) {
        for (int i = 1; i <= ticketCount; i++) {
            ticketPool.offer(new Ticket(i));
        }
    }

    /**
     * 从票池取一张票并移除；票池为空时抛出 SoldOutException
     */
    public Ticket sellTicket() throws SoldOutException, InterruptedException {
        synchronized (lock) {
            if (ticketPool.isEmpty()) {
                soldOut = true;
                throw new SoldOutException("票已售罄");
            }
            Ticket ticket = ticketPool.poll();
            return ticket;
        }
    }

    /**
     * 记录售票信息（窗口名、票编号、售出时间）
     */
    public void recordSale(String windowName, int ticketId, LocalDateTime sellTime) {
        SaleRecord record = new SaleRecord(windowName, ticketId, sellTime);
        saleRecords.add(record);
        soldMap.put(ticketId, record);
    }

    /**
     * 启动多个售票窗口线程
     */
    public void startSelling(int windowCount) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= windowCount; i++) {
            TicketWindow window = new TicketWindow("窗口" + i, this);
            Thread t = new Thread(window, "窗口" + i);
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 将所有售票记录写入 ticket_records.txt
     */
    public void writeRecordsToFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("窗口名\t票编号\t售出时间");
            writer.newLine();
            synchronized (saleRecords) {
                for (SaleRecord r : saleRecords) {
                    writer.write(r.getWindowName() + "\t" + r.getTicketId() + "\t"
                            + r.getSellTime().format(FORMATTER));
                    writer.newLine();
                }
            }
            System.out.println("售票记录已写入文件：" + fileName);
        } catch (IOException e) {
            System.err.println("写入售票记录文件失败：" + e.getMessage());
        }
    }

    /**
     * 根据票编号查询已售记录
     */
    public SaleRecord queryByTicketId(int ticketId) {
        return soldMap.get(ticketId);
    }

    public boolean isSoldOut() {
        return soldOut;
    }

    public int getSoldCount() {
        return saleRecords.size();
    }

    // ==================== 内部类：售票记录 ====================
    public static class SaleRecord {
        private final String windowName;
        private final int ticketId;
        private final LocalDateTime sellTime;

        public SaleRecord(String windowName, int ticketId, LocalDateTime sellTime) {
            this.windowName = windowName;
            this.ticketId = ticketId;
            this.sellTime = sellTime;
        }

        public String getWindowName() {
            return windowName;
        }

        public int getTicketId() {
            return ticketId;
        }

        public LocalDateTime getSellTime() {
            return sellTime;
        }
    }
}
