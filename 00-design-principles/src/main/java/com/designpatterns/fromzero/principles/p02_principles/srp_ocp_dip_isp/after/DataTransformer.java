package com.designpatterns.fromzero.principles.p02_principles.srp_ocp_dip_isp.after;

/**
 * 【只管加工数据的小合同】每个接口只装一项专一的小本领，谁需要谁再签。
 * 谁需要“把原始文本加工整理一下”，就单独签这份小合同，绝不捆绑任何读库、写文件的多余条款。
 */
public interface DataTransformer {

    // 合同唯一要求：接过一段原始文字（input），加工成新文字交回去
    String process(String input);
}
