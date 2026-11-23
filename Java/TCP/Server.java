// Server.java
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {
    public static void main(String[] args) throws Exception {
        // 1. 创建 ServerSocket 监听 8888 端口
        ServerSocket serverSocket = new ServerSocket(8888);
        System.out.println("服务端已启动，正在监听 8888 端口...");

        int count = 0;
        // 2. 循环 accept() 等待客户端连接，每个连接开启一个新线程
        while (true) {
            Socket socket = serverSocket.accept();
            count++;
            System.out.println("客户端 " + count + " 已连接："
                    + socket.getInetAddress().getHostAddress()
                    + ":" + socket.getPort());

            Thread t = new Thread(() -> handleClient(socket), "Client-" + count);
            t.start();
        }
        // 服务端一般不关闭 serverSocket，Ctrl+C 结束
    }

    // 3. 处理逻辑：接收消息 -> 打印 -> 回复
    public static void handleClient(Socket socket) {
        String ip = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();

        // try-with-resources：退出时自动关闭 Socket 及流
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String line;
            while ((line = in.readLine()) != null) {     // readLine() 返回 null 表示客户端断开
                System.out.println("收到 [" + ip + "] 的消息：" + line);
                out.println("服务端已收到：" + line);       // 自动 flush（autoFlush=true）
            }
        } catch (IOException e) {
            System.out.println("与客户端 " + ip + " 通信异常：" + e.getMessage());
        } finally {
            System.out.println("客户端 " + ip + " 已断开，资源已关闭");
        }
    }
}