package com.guigu.aicompany.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class StressDetectionVO {
    /* 压力指数 */
    private Integer stressScore;
    /* 压力程度 */
    private String stressLevel;
    /* 温暖话语,即关心的话语（心灵鸡汤） (例如：您的努力不会白费，每一份付出都会在未来的某一天得到回报) */
    private String caringWords;
    /* 建议与关怀 例如：suggestions = [
      '尝试深呼吸练习，每天5-10分钟，有助于缓解压力',
      '合理安排时间，制定学习计划，避免临时抱佛脚',
      '保证充足的睡眠，每天至少7-8小时',
    ];*/
    private List<String> suggestions;
}
