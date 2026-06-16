import java.util.Arrays;
import java.util.HashMap;
import java.util.Scanner;

public class One {
    public static void main(String[] args) {
        /*
        给定一个整数数组 nums 和一个整数目标值 target，请你在该数组中找出 和为目标值 target  的那 两个 整数，并返回它们的数组下标。
        你可以假设每种输入只会对应一个答案，并且你不能使用两次相同的元素。
        你可以按任意顺序返回答案。
     */
        //输入数组长度
        System.out.println("输入数组长度：");
        Scanner sc = new Scanner(System.in);
        int l = sc.nextInt();
        //输入数组元素
        int[] nums = new int[l];
        for (int i = 0; i < nums.length; i++) {
            System.out.println("输入数组元素：");
            nums[i] = sc.nextInt();
        }
        //输入目标值
        System.out.println("请输入目标值：");
        int target = sc.nextInt();
        One one = new One();
        int[] result = one.sum(nums, target);
        System.out.println(Arrays.toString(result));
    }

    //定义函数
//    public int[] sum(int[] nums,int target){
//        //双层循环，让数组中的数两两相加，求出结果
//        for (int i =0;i<nums.length;i++){
//            for (int j=i+1;j<nums.length;j++){
//                if (nums[i]+nums[j]==target){
//                    return new int[] {i,j};
//                }
//            }
//        }
//        return new int[]{};
//    }

    public int[] sum(int[] nums, int target) {
        //使用哈希表法
        HashMap<Integer, Integer> map = new HashMap<>();
        //求目标数与当前数组元素的差值，如果哈希表中有对应的值的键值对存在，则直接返回i和那个数的索引，也就是题目要求的2个索引，别问，问就是有这个规律
        for (int i=0;i<nums.length;i++){
            int num = target-nums[i];
            if (map.containsKey(num)){
                return new int[]{map.get(num),i};
            }
            map.put(nums[i],i);
        }
        return new int[]{};
    }

}
