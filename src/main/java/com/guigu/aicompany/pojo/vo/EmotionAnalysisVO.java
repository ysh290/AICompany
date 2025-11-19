package com.guigu.aicompany.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class EmotionAnalysisVO {
    /** 情绪标签，只能取：开心、平静、愤怒、焦虑、悲伤 ,并且只能选择一种*/
    private String emotionLabel;
    /**
     * 必须为5 个整数，并且必须依次表示 [开心, 平静, 愤怒, 焦虑, 悲伤] 的占比。
     * 如果在这5个情绪钟 有一个情绪没有占比，那就输出0，
     * 不要百分号，并且五个值相加必须等于 100。
     */
    private Percentage emotionPercentages;
    /** 对情绪的详细描述 */
    private String emotionDescription;


}

@Data
@AllArgsConstructor
@NoArgsConstructor
class Percentage {
    private Integer happy;
    private Integer sad;
    private Integer angry;
    private Integer anxious;
    private Integer calm;
}
