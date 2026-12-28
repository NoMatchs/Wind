package demo01;

class Student {
    static int count = 0;
    String name;

    static {
        System.out.println("静态");

    }
    {
        count++;
        System.out.println("构造代码");
    }

    public Student(String name) {
        this.name = name;
        System.out.println("构造方法:" + name);
    }
}

public class demo {
    public static void main(String[] args) {
        Student s1 = new Student("zhangsan");
        Student s2 = new Student("lisi");
        System.out.println("count= " + Student.count);
    }
}