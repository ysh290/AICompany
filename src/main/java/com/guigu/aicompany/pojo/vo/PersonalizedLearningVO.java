package com.guigu.aicompany.pojo.vo;
import lombok.Data;
import java.util.List;

@Data
public class PersonalizedLearningVO {
    /* 当前学习水平 */
    private String currentLevel;
    /* 学生排名的百分比 */
    private Integer rankPercent;
    /* 学习风格 */
    private String learningStyle;

    /* 各科计划 */
    private List<SubjectPlan> plans;

}
@Data
class SubjectPlan {
    private String subject;          // 学科
    private Integer targetScore;     // 目标分数
    private Integer improveDays;     // 建议天数
    private List<String> tasks;      // 具体任务（每日/每周）
}
