// package demo04;

// class Test {
//     static {
//         System.out.println("Static code block");
//     }
//     {
//         System.out.println("Construct code block");
//     }

//     public Test() {
//         System.out.println("Construct method");
//     }
// }

// // class Student {
// // static String school = "xia";
// // String name;

// // public Student(String name) {
// // this.name = name;
// // }

// // public static void show() {
// // System.out.println(school);
// // }
// // }

// // public class demo {
// // public static void main(String[] args) {
// // new Test();
// // new Test();
// // Student s;
// // // Student.show();
// // }
// // }

// class Person {
//     String name = "parent class name";

//     void say()
//     {
//     System.out.println("Person say");

//     public Person(String name) {
//         this.name = name;
//     }
// }

// class Student extends Person {

//     String name = "Subclass name";

//     void test() {
//         System.out.println(this.name);
//         System.out.println(super.name);
//         super.say();
//     }

//     public static void main(String[] args) {
//         Student s = new Student();  // 创建子类对象
//         s.test();                   // 调用 test()
// }

package demo04;

class Person {
    String name = "父类名字";

    void say() {
        System.out.println("Person say");
    }
}

class Student extends Person {
    String name = "子类名字";

    void test() {
        System.out.println(this.name); // 子类名字
        System.out.println(super.name); // 父类名字
        super.say(); // 调用父类的 say()
    }

    public static void main(String[] args) {
        Student s = new Student(); // 创建子类对象
        s.test(); // 调用 test()
    }
}