package com.designpatterns.fromzero.structural.p08_adapter.before;

/**
 * 【角色自我介绍 · 反面教材版】嗨，我是仓库里的“订单发货调度员”！
 * 原本我只管把货交给遵守 Shipping 标准的快递员，日子过得很轻松。
 * 可是老板新签了顺心达，又不给配“电源转接头”（适配器），硬把外国插座塞我手里——
 * 结果我连参数类型都不敢写 Shipping 了，只能退化成什么都能装的 Object，再一个个猜你是谁！
 */
public class OrderDispatchService {

    public String dispatch(Object carrier, String address, double weight) {
        // 事故现场第 1 步：为了勉强接住“长相不合群”的顺心达，被迫用 Object 兜底，再用 instanceof 挨个认脸
        if (carrier instanceof Shipping shipping) {
            // 认出来是自家标准的快递员（比如顺丰），插头刚好对上，直接喊 ship 发货
            return shipping.ship(address, weight);
        }
        // 事故现场第 2 步：认出来是顺心达，但我这边只认 ship(地址, 重量)，它那边却要填表调 createDelivery
        if (carrier instanceof SunxindaClient) {
            // 如果不想在全公司几十个调度点里到处抄一遍“填表+拆盒”的脏活，又改不动对方代码，这里就只能当场卡死报错
            throw new UnsupportedOperationException(
                    "SunxindaClient#createDelivery(DeliveryRequest) 与内部 Shipping#ship(address, weight) 接口不兼容，无法直接调度");
        }
        // 要是传进来一个完全不认识的阿猫阿狗，直接报错提醒调用方传错东西了
        throw new IllegalArgumentException("未知物流组件: " + carrier);
    }
}
