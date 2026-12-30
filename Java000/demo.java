// // // // // import java.io.File;
// // // // // import java.io.IOException;
// // // // // import java.net.InetAddress;
// // // // // import java.net.UnknownHostException;
// // // // // import java.sql.Connection;
// // // // // import java.sql.ResultSet;
// // // // // import java.sql.SQLException;
// // // // // import java.time.LocalDate;

// // // // // /**
// // // // // * demo
// // // // // */
// // // // // public class demo {

// // // // // public static double abs(double a) {
// // // // // };

// // // // // public static int Upper(int a, int b) {
// // // // // };

// // // // // public static double cifang(double a, double b) {
// // // // // };

// // // // // public static double random() {
// // // // // };

// // // // // public static long round(long a) {
// // // // // };

// // // // // public static LocalDate now() {
// // // // // };

// // // // // public static LocalDate of(int year, int month, int day) {
// // // // // };

// // // // // public int getYear() {
// // // // // };

// // // // // public int getMonth() {
// // // // // };

// // // // // public int getday() {
// // // // // };

// // // // // public LocalDate plusdays(long daydtoAdd)

// // // // // public static boolean add()

// // // // // public static boolean del();

// // // // // public static boolean exist();

// // // // // public int count()

// // // // // public static boolean empty()

// // // // // public Iterator<E> iterator();

// // // // // public FIle(String pathname)

// // // // // public boolean exists()

// // // // // public static createNewFile() throws IOException

// // // // // public boolean mkdirs()

// // // // // public boolean delete()

// // // // // public String getName()

// // // // // public void wirte(int b) throws IOException

// // // // // public void wirte(byte[] b) throws IOException

// // // // // public void flush() throws IOException

// // // // // public void close() throws IOException

// // // // // public static Connection getConnection(String url, String
// user,String password) throws SQLException

// // // // // ResultSet executeQuery(String sql) throws SQLException

// // // // // int executeUpdate(String sql) throws SQLException

// // // // // public static InetAddress getByName(String host) throws
// UnknownHostExceptionl

// // // // // public String getHostAddress()

// // // // // public String getHostName()

// // // // // public void assItem(E item)

// // // // // public Object getSelectedItem()

// // // // // public int getSelectedIndex()

// // // // // public void addActionListener(addActionListener listener)

// // // // // public JMenuItem add(JMenuItem menuItem)

// // // // // public void addAddSeparator()

// // // // // public JmenuItem add(String s)

// // // // // public static double pow(double a, double b)

// // // // // public static LocalDate of(int year,int month, int day)

// // // // // public static boolean empty()

// // // // // public static boolean AddFile() throws IOException

// // // // // public void write(String a) throws IOException

// // // // // public static Connection getConnection(String url,String
// user,String password) throws SQLException

// // // // // ResultSet executeQuery(String sql) SQLException

// // // // // int executeUpdate(String sql) SQLException

// // // // // public static InetAddress getByName(String host) throws
// UnknownHostException

// // // // // public void additem(E item)

// // // // // }

// // // // /**
// // // // * demo
// // // // */

// // // // class Student {
// // // // private String name;

// // // // public Student(String name) {
// // // // this.name = name;
// // // // }

// // // // public String getName() {
// // // // return name;
// // // // }

// // // // public void show() {
// // // // System.out.println("Name: " + getName());
// // // // }
// // // // }

// // // // public class demo {
// // // // public static void main(String[] args) {
// // // // Student s = new Student("lee");
// // // // s.show();
// // // // }
// // // // }

// // // import java.util.ArrayList;
// // // import java.util.List;

// // // /**
// // // * demo
// // // */
// // // public class demo {

// // // public static void main(String[] args) {
// // // List<Integer> list = new ArrayList<>();
// // // list.add(10);
// // // list.add(20);
// // // int sum = 0;
// // // for (int num : list) {
// // // sum += num;
// // // }

// // // System.out.println("Sum: " + sum);

// // // try {
// // // int result = sum / 0;
// // // System.out.println(result);
// // // } catch (ArithmeticException e) {
// // // System.out.println("The divisor cannot be 0");
// // // } finally {
// // // System.out.println("End of program");
// // // }

// // // }
// // // }

// // /**
// // * demo
// // */

// // class MyThread extends Thread {
// // @Override
// // public void run() {
// // for (int i = 1; i <= 3; i++) {
// // System.out.println(getName() + ": " + i);
// // }
// // }
// // }

// // public class demo {
// // public static void main(String[] args) {
// // MyThread t = new MyThread();
// // t.start();
// // System.out.println("End of main thread");
// // }

// // }

// import java.net.ServerSocket;
// import java.net.Socket;
// import java.io.OutputStream;
// import java.io.IOException;

// /**
// * demo
// */
// public class demo {

// public static void main(String[] args) throws IOException {
// ServerSocket serverSocket = new ServerSocket(7788);
// System.out.println("服务器正在运行，等待与客户端的连接");
// Socket client = serverSocket.accept();
// OutputStream os = client.getOutputStream();
// }
// }