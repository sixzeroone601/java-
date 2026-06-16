package test;

// 定义一个泛型类，<T> 代表 Type，是一个占位符
class Box<T> {
    private T content; // 里面的东西类型是不确定的，由 T 决定

    public void pack(T item) {
        this.content = item;
    }

    public T open() {
        return content;
    }
}

public class Main {
    public static void main(String[] args) {
        // 场景 A：我要寄书
        Box<Integer> bookBox = new Box<>();
        bookBox.pack(123);
//        bookBox.pack("Java编程思想");
//         bookBox.pack(100); // ❌ 报错，书盒子里不能塞数字
//         bookBox.pack("100"); // ❌ 报错，书盒子里不能塞字符串
        System.out.println(bookBox.open());
        // 场景 B：我要寄衣服（假设有个 Clothes 类）
        // Box<Clothes> clothesBox = new Box<>();
        // ...
    }
}