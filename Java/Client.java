// Client.java
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Client {
    public static void main(String[] args) throws Exception {
        // 1. 连接 localhost:8888
        try (Socket socket = new Socket("localhost", 8888);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            System.out.println("已连接服务端：" + socket.getRemoteSocketAddress());

            // 2. 发送 3 条消息，并接收 3 条回复
            String[] messages = {
                    "你好，我是客户端",
                    "这是第二条消息",
                    "这是第三条消息，再见"
            };

            for (String msg : messages) {
                out.println(msg);                       // 发送（println 自带换行，服务端 readLine 才能读到）
                System.out.println("发送 -> " + msg);

                String reply = in.readLine();           // 接收服务端回复
                System.out.println("回复 <- " + reply);
            }
        }
        // 3. 关闭资源由 try-with-resources 自动完成
        System.out.println("客户端已关闭连接");
    }
}