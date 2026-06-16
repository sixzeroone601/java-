package test;

import java.util.ArrayList;
import java.util.List;

public class NoGenericsDemo {
    public static void main(String[] args) {
        // 1. 定义一个没有泛型的列表（原始类型），它就像一个没有任何标记的纸箱
        List list = new ArrayList();

        // 2. 往里放数据：你可以随便放，编译器不管
        list.add("我是字符串");
        list.add(123); // 居然也能放整数！
        list.add(true); // 甚至能放布尔值

        // 3. 取数据：灾难现场
        // 因为编译器不知道里面装的是啥，所以取出来的时候，它认为全是 Object（最基础的类型）
        // 你必须手动告诉它：“这是 String，帮我转一下” -> (String)
        String s = (String) list.get(0);
        System.out.println(s); // 正常输出：我是字符串

        // 4. 运行时崩溃！
        // 你以为第2个也是字符串，强转了一下...
        try {
            String error = (String) list.get(1); // 实际上它是 Integer
        } catch (ClassCastException e) {
            System.out.println("报错了！程序崩溃了：" + e.getMessage());
        }
    }
}