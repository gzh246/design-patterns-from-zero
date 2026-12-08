package com.designpatterns.fromzero.labs.lab04_overengineering.overengineered;

/**
 * 【角色自我介绍】“杀鸡用牛刀”博物馆 · 第 1 间房子：配置格式名牌（枚举）
 *
 * 本来隔壁 SimpleConfigParser 30 行一个文件就干完了，这里硬生生拆成了 9 间房子！
 * 这第 1 间房子里就只摆了两块牌子：JSON 和 XML，后面 8 间房子都要绕着这两块牌子大做文章。
 */
public enum ConfigFormat {
    // 整个需求从头到尾其实也就只有这两种固定格式
    JSON, XML
}
