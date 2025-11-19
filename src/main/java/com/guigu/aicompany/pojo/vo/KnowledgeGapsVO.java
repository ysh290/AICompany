package com.guigu.aicompany.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class KnowledgeGapsVO {
    /**
     * 错题总数，即总共错了多少道题目
     */
    private Integer totalErrors;
    /**
     * 分析摘要(例如：本次试卷分析完成，共发现4个薄弱知识点，主要集中在函数和方程方面)
     */
    private String summary;
    /**
     * 薄弱知识点
     */
    private List<WeakPoint> weakPoints;
}

@Data
@AllArgsConstructor
@NoArgsConstructor
class WeakPoint {

    //该题目的知识点
    private String name;
    //科目(语文，数学，英语等)
    private String subject;
    //该知识点的掌握程度
    private Integer mastery;
    //该知识点的错题数目
    private String errorCount;
    //对该知识点的学习建议
    private String suggestion;
}
