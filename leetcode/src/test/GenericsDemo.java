package test;

import java.util.ArrayList;
import java.util.List;

public class GenericsDemo {
    public static void main(String[] args) {
        // 1. 定义一个泛型列表：明确指定只能装 String
        // <String> 就是那个“标签”
        List<String> list = new ArrayList<>();

        // 2. 放数据
        list.add("我是安全的字符串");

//         list.add(123); // ❌ 报错！
        // 编译器直接拦截：这个方法只接受 String，你传个 int 进来干嘛？
        // 这就是图片里说的“编译时类型安全检测”。

        // 3. 取数据：极其丝滑
        // 不需要任何强制转换，编译器已经知道拿出来的一定是 String
        String s = list.get(0);

        System.out.println(s.toUpperCase()); // 直接调用字符串方法，安全又方便
    }
}