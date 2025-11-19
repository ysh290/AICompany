package com.guigu.aicompany.pojo.dto;

import lombok.Data;

import java.util.List;

/**
 * 个性化学习路径功能前端所传参数
 */

@Data
public class PersonalizedLearningDTO {

    private Integer classSize;   // 班级总人数
    private Integer rank;       // 班级排名
    private String grade;       // 年级，如 初二/高一
    private List<SubjectScore> scores; //各科分数

    @Data
    public static class SubjectScore {
        private String subject; // 语文/数学/英语...
        private Integer score;  // 分数
    }
}
