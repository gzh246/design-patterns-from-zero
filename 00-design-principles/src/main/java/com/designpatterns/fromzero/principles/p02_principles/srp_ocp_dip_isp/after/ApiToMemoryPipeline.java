package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【清爽按需签约的数据管道】只签自己真正会干的小合同，绝不硬凑数。
 * 注意看 implements 后面可以同时签多张小合同：它只签了 ApiReader（读 API）和 DataTransformer（加工），
 * 身上干干净净，彻底消灭了改造前那 4 个一调就抛异常的“假方法地雷”！
 */
public class ApiToMemoryPipeline implements ApiReader, DataTransformer {

    // 兑现 ApiReader 小合同：模拟从网络接口拉回一段 JSON 商品信息
    @Override
    public String readFromApi() {
        return "{\"sku\":\"SKU-100\",\"price\":99.0}";
    }

    // 兑现 DataTransformer 小合同：把拿到的文本统统转成大写字母
    @Override
    public String process(String input) {
        return input.toUpperCase();
    }

    // 一键跑完一次流水线：先调自己的 readFromApi() 拿原数据，再立刻交给 process(...) 转大写返回
    public String runOnce() {
        return process(readFromApi());
    }
}
