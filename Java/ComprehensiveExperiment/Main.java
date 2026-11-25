package ComprehensiveExperiment;

// ==================== Main.java ====================
public class Main {
    public static void main(String[] args) {
        int ticketCount = 50;   // 票总数
        int windowCount = 3;    // 售票窗口数

        TicketCenter center = new TicketCenter(ticketCount);

        // 启动 TCP 查询服务（后台线程）
        Thread queryServer = new Thread(new TicketQueryServer(center, 8888), "查询服务");
        queryServer.setDaemon(true);
        queryServer.start();

        // 启动售票窗口并等待全部结束
        center.startSelling(windowCount);

        // 售票结束后写入记录文件
        center.writeRecordsToFile("ticket_records.txt");

        System.out.println("共售出 " + center.getSoldCount() + " 张票。");
        System.out.println("TCP 查询服务仍在运行（端口 8888），可输入票编号查询。");
    }
}
