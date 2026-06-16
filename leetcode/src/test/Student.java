package test;

public class Student {
    String name;
    int age;
    String sex;

    // 无参构造
    public Student() {
        // 调用下面有两个参数的构造方法
        this("张三", 18);
//        this("张三", 18, "男");
    }

    // 全参构造
    public Student(String name, int age) {
        this(name, age, "男");
    }

    public Student(String name, int age, String sex) {
        this.name = name;
        this.age = age;
        this.sex = sex;
    }

    public static void main(String[] args) {
        // 走无参构造，内部自动调用全参构造赋值
        Student s = new Student();
        System.out.println(s.name + "," + s.age + "," + s.sex); // 默认学生，18
    }
}