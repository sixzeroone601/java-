package test;

// 定义一个简单接口
interface Run {
    void run();
}

public class Test {
    public static void main(String[] args) {
        // 匿名内部类：没有类名，当场实现接口、当场创建对象
        Run r = () -> System.out.println("匿名内部类");
        r.run();
    }
}