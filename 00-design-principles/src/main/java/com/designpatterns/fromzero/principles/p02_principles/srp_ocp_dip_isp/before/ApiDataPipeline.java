package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.before;

/**
 * 【被迫签“胖合同”的倒霉员工】它本来只想干两件事：“从 API 拿数据”和“把数据转大写”。
 * 但因为 implements（签了）DataProcessor 那份大胖合同，Java 编译器逼着它必须把 6 个方法全写齐，
 * 于是多出了 4 个一碰就爆炸的“假方法”，像 4 颗埋在代码里的地雷！
 */
public class ApiDataPipeline implements DataProcessor {

    // 【地雷 1】根本不用数据库，却被迫留个空壳，别人误调就直接扔出“不支持”异常
    @Override
    public void readFromDb() {
        // 实际上根本没连数据库，一调就立刻报错崩溃
        throw new UnsupportedOperationException("ApiDataPipeline 不支持从 DB 读取");
    }

    // 【地雷 2】根本不用读文件，同样只能写个一调就炸的假实现应付编译器
    @Override
    public void readFromFile() {
        // 实际上根本不碰硬盘文件，也是迫于胖合同才硬凑的方法
        throw new UnsupportedOperationException("ApiDataPipeline 不支持从文件读取");
    }

    // 真正需要干的活 1：模拟从网络 API 拉回来一段 JSON 商品文字
    @Override
    public String readFromApi() {
        // 返回一条商品 JSON 示例，包含商品编号和价格 99.0
        return "{\"sku\":\"SKU-100\",\"price\":99.0}";
    }

    // 真正需要干的活 2：把拿回来的文字全部转换成大写字母
    @Override
    public String process(String input) {
        // 调用 Java 自带的 toUpperCase() 把所有小写英文字母变成大写
        return input.toUpperCase();
    }

    // 【地雷 3】根本不写文件，却挂在类上诱骗调用方，一调就报错
    @Override
    public void writeToFile(String data) {
        // 同样是胖接口强塞出来的“假动作”
        throw new UnsupportedOperationException("ApiDataPipeline 不支持写入文件");
    }

    // 【地雷 4】根本不写数据库，也是被胖合同强行塞进来的多余方法
    @Override
    public void writeToDb(String data) {
        // 一共 6 个方法里有 4 个都是地雷，外人根本分不清哪些能调、哪些一调就炸
        throw new UnsupportedOperationException("ApiDataPipeline 不支持写入 DB");
    }
}
