package ComprehensiveExperiment;

// ==================== TicketQueryServer.java ====================
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class TicketQueryServer implements Runnable {
    private final TicketCenter center;
    private final int port;

    public TicketQueryServer(TicketCenter center, int port) {
        this.center = center;
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("TCP 查询服务已启动，端口：" + port);
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket, center)).start();
            }
        } catch (IOException e) {
            System.err.println("TCP 服务异常：" + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private final TicketCenter center;

        ClientHandler(Socket socket, TicketCenter center) {
            this.socket = socket;
            this.center = center;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                out.println("请输入要查询的票编号：");
                String line = in.readLine();
                if (line == null) return;
                try {
                    int ticketId = Integer.parseInt(line.trim());
                    TicketCenter.SaleRecord record = center.queryByTicketId(ticketId);
                    if (record == null) {
                        out.println("未找到票编号 " + ticketId + " 的售出记录");
                    } else {
                        out.println("票编号 " + ticketId + " 由 " + record.getWindowName()
                                + " 在 " + record.getSellTime().format(TicketCenter.FORMATTER)
                                + " 售出");
                    }
                } catch (NumberFormatException e) {
                    out.println("输入格式错误，请输入整数票编号");
                }
            } catch (IOException e) {
                System.err.println("处理客户端请求异常：" + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
