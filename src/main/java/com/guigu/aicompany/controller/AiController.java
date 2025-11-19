package com.guigu.aicompany.controller;

import com.guigu.aicompany.common.BaseResult;
import com.guigu.aicompany.pojo.dto.PersonalizedLearningDTO;
import com.guigu.aicompany.pojo.vo.EmotionAnalysisVO;
import com.guigu.aicompany.pojo.vo.KnowledgeGapsVO;
import com.guigu.aicompany.pojo.vo.PersonalizedLearningVO;
import com.guigu.aicompany.pojo.vo.StressDetectionVO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.model.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.MediaType;

/**
 * AI功能相关接口
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Qualifier("zhiPuVisionClient")           // 指定智谱
    private final ChatClient zhiPuVisionClient;
    @Qualifier("zhiPuTextClient")
    private final ChatClient zhiPuTextClient;    // 文本模型
    @Qualifier("openAiClient")
    private final ChatClient openAiClient;

//这是 Spring 官方最推荐的注入方式，比字段注入 @Autowired private ChatClient zhiPu; 更安全、可测试。
    public AiController(@Qualifier("zhiPuVisionClient") ChatClient zhiPuVision,
                        @Qualifier("zhiPuTextClient") ChatClient zhiPuText,
                        @Qualifier("openAiClient") ChatClient openAiClient) {
        this.zhiPuVisionClient = zhiPuVision;
        this.zhiPuTextClient = zhiPuText;
        this.openAiClient = openAiClient;
    }

    /**
     * 个性化学习路径
     * @param req
     * @return
     */
    @PostMapping("/personalized-learning")
    public BaseResult<?> personalizedLearning(@RequestBody PersonalizedLearningDTO req){

        var converter = new BeanOutputConverter<>(PersonalizedLearningVO.class);
       // 把“格式要求”追加到用户 prompt
        String finalPrompt = """
                年级：%s，总人数：%s，排名：%s
                各科分数：%s
                请严格按照下面 JSON Schema 返回，不要有多余解释：
                注意：你是一名资深中考和高考的规划师，请根据学生年级、班级、总人数、排名、各科分数：
                       1. 判断学生属于哪种【学习风格】（格式：“文科型：您擅长记忆和理解，语言表达能力较强，适合通过阅读、讨论等方式学习”或者“理科型：您逻辑思维能力强，擅长分析和推理，适合通过练习和实验来巩固知识”）。
                       2. 按之前要求输出每科提分计划,每科3点。必须针对该风格。
                       3.根据成绩和排名判断学生的当前水平(优秀，良好，中等，待提升)，还有排名百分比，但是不要百分号
                输出示例:
                {
                        "currentLevel": "良好",
                        "rankPercent": 93,
                        "learningStyle": "理科型：您逻辑思维能力强，擅长分析和推理，适合通过练习和实验来巩固知识。",
                        "plans": [
                            {
                                "subject": "语文",
                                "targetScore": 115,
                                "improveDays": 30,
                                "tasks": [
                                    "每天阅读一篇文言文并翻译",
                                    "每周完成两篇作文训练",
                                    "定期参加小组讨论"
                                ]
                            },
                            {
                                "subject": "数学",
                                "targetScore": 130,
                                "improveDays": 45,
                                "tasks": [
                                    "每日做一套模拟题",
                                    "每周进行错题整理和分析",
                                    "参加数学竞赛辅导班"
                                ]
                            },
                            {
                                "subject": "英语",
                                "targetScore": 105,
                                "improveDays": 60,
                                "tasks": [
                                    "每天背单词并默写",
                                    "每周听读一篇英文文章",
                                    "参与英语角活动"
                                ]
                            }
                        ]
                }
                只给 JSON，不要代码块
                %s
                """.formatted(req.getGrade(),
                req.getClassSize(),
                req.getRank(),
                req.getScores(), converter.getJsonSchema());
        String text=zhiPuVisionClient.prompt().user(finalPrompt).call().content();
        // 清理响应文本，移除 Markdown 代码块标记
        String cleanedText = cleanJsonResponse(text);

        // 用 converter 把文本转成 Bean
        PersonalizedLearningVO result = converter.convert(cleanedText);
        return BaseResult.success(result);
    }

    /**
     * 知识漏洞分析
     * @param file
     * @param prompt
     * @return
     */
    @PostMapping("/knowledge-gaps")
    public BaseResult<?> knowledgeGaps(@RequestPart MultipartFile file, @RequestParam(value ="prompt") String prompt) {
        // 1. 构造 Spring AI 的 Media 对象,
        // Media是 Spring 提供的类，用于封装媒体资源（如图片、PDF、视频等），包含了图片类型 + 图片内容
            Media media = new Media(
                    MediaType.parseMediaType(file.getContentType()), //  解析 MIME 类型 image/jpeg 等
                    file.getResource() // 文件资源
            );
        // 2. 创建 converter（指定目标类型）
        var converter = new BeanOutputConverter<>(KnowledgeGapsVO.class);
        // 3. 把“格式要求”追加到用户 prompt
        String finalPrompt = """
                %s
                请严格按照下面 JSON Schema 返回，不要有多余解释：
                注意：你是一名资深的【中小学试卷分析师】，擅长从试卷照片中精准提取错题并统计知识点。
                你的唯一任务：按下面【输出示例】的字段、格式、约束，返回一段合法 JSON，否则会被系统判定为事故。
                
                【输出示例】
                {
                  "totalErrors": 8,
                  "summary": "本次试卷分析完成，共发现 3 个薄弱知识点，总错题 8 道；主要集中在【三角函数】（4 道）。",
                  "weakPoints": [
                    {
                      "name": "三角函数",
                      "subject": "数学",
                      "mastery": 30,
                      "errorCount": "4",
                      "suggestion": "先复习任意角概念，再做 20 道“化简求值”基础题，最后总结诱导公式。"
                    },
                    {
                      "name": "古诗词默写",
                      "subject": "语文",
                      "mastery": 50,
                      "errorCount": "2",
                      "suggestion": "每天默写 1 篇课内古诗，注意通假字与异体字。"
                    },
                    {
                      "name": "现在完成时",
                      "subject": "英语",
                      "mastery": 40,
                      "errorCount": "2",
                      "suggestion": "用时间轴画法区分 have gone / have been，再做 10 道填空巩固。"
                    }
                  ]
                }
                
                ① errorCount 之和必须等于 totalErrors；
                ② mastery 取 0~100 整数；
                ③ 禁止出现“道”、“个”等单位，errorCount 只给阿拉伯数字字符串
                思考步骤（在内心完成，不要输出）：
                1. 逐题识别错题(一定要精准) → 2. 归类到知识点 → 3. 统计每知识点错题数 → 4. 求和得 totalErrors . 再写 summary。
                %s
                """.formatted(prompt, converter.getJsonSchema());
        String text=zhiPuVisionClient.prompt().user(p->p.text(finalPrompt).media(media)).call().content();
        // 清理响应文本，移除 Markdown 代码块标记
        String cleanedText = cleanJsonResponse(text);

        // 用 converter 把文本转成 Bean
        KnowledgeGapsVO result = converter.convert(cleanedText);

        return BaseResult.success(result);
    }

    /**
     * 多模态情绪识别
     * @param file
     * @param prompt
     * @return
     */

    @PostMapping("/emotion-analysis")
    public BaseResult<?> emotionAnalysis(@RequestPart MultipartFile file, @RequestParam(value ="prompt") String prompt) {
        // 1. 构造 Spring AI 的 Media 对象,
        // Media是 Spring 提供的类，用于封装媒体资源（如图片、PDF、视频等），包含了图片类型 + 图片内容
        Media media = new Media(
                MediaType.parseMediaType(file.getContentType()), //  解析 MIME 类型 image/jpeg 等
                file.getResource() // 文件资源
        );

        // 2. 创建 converter（指定目标类型）
        var converter = new BeanOutputConverter<>(EmotionAnalysisVO.class);

        // 3. 把“格式要求”追加到用户 prompt
        String finalPrompt = """
                %s
                请严格按照下面 JSON Schema 返回，不要有多余解释：
                注意：情绪标签只能选择一种
                emotionPercentages 必须是长度为 5 的整数数组，
                顺序对应 [开心, 平静, 愤怒, 焦虑, 悲伤]，总和 100，不要百分号。
                输出示例:
                {
                        "emotionLabel": "悲伤",
                        "emotionPercentages": {
                            "happy": 0,
                            "sad": 65,
                            "angry": 10,
                            "anxious": 20,
                            "calm": 5
                        },
                        "emotionDescription": "此人用手遮住面部，看起来处于痛苦或困扰的状态。"
                }
                %s
                """.formatted(prompt, converter.getJsonSchema());
        String text=zhiPuVisionClient.prompt().user(p->p.text(finalPrompt).media(media)).call().content();
        // 清理响应文本，移除 Markdown 代码块标记
        String cleanedText = cleanJsonResponse(text);

        // 用 converter 把文本转成 Bean
        EmotionAnalysisVO result = converter.convert(cleanedText);
        return BaseResult.success(result);
    }

    /**
     * 清理 AI 返回的 JSON 响应，移除 Markdown 代码块标记
     */
    private String cleanJsonResponse(String text) {
        if (text == null) return null;

        // 移除 ```json 和 ``` 标记
        String cleaned = text.replaceAll("```json", "").replaceAll("```", "").trim();

        // 如果还有 <|user|> 等标记，也移除
        cleaned = cleaned.replaceAll("<\\|.*?\\|>", "").trim();

        // 打印清理前后的文本用于调试
        System.out.println("原始响应: " + text);
        System.out.println("清理后: " + cleaned);

        return cleaned;
    }

    @GetMapping("/stress-detection")
    public BaseResult<?> stressDetection(@RequestParam String stressDescription, @RequestParam(value ="prompt") String prompt) {

        var converter = new BeanOutputConverter<>(StressDetectionVO.class);
        // 把“格式要求”追加到用户 prompt
        String finalPrompt = """
                压力描述:%s
                %s
                请严格按照下面 JSON Schema 返回，不要有多余解释：
                注意：压力程度:较高,中等,较低。suggestions需要3-5条
                输出示例:
                 {
                        "stressScore": 70,
                        "stressLevel": "较高",
                        "caringWords": "我理解你现在的感受，努力学习却没有看到理想成绩确实会让人感到沮丧和压力。请记住，你的价值不仅仅由成绩定义，你的努力和坚持本身就是非常可贵的品质。",
                        "suggestions": [
                            "尝试调整学习方法，找到适合自己的学习方式，可能是记忆技巧、思维导图或其他更适合你的学习策略",
                            "寻求老师或同学的帮助，他们可能有不同的解题思路和学习方法可以分享给你",
                            "设定小而具体的目标，逐步实现，这样可以积累成就感，避免因大目标未达成而感到挫折",
                            "保证充足的休息和适当的运动，良好的身心状态是高效学习的基础",
                            "考虑进行学习效率分析，找出时间管理和注意力分配上的问题，优化学习计划"
                        ]
                    }
                只给 JSON，不要代码块
                %s
                """.formatted(stressDescription, prompt, converter.getJsonSchema());
        String text=zhiPuTextClient.prompt().user(finalPrompt).call().content();
        // 清理响应文本，移除 Markdown 代码块标记
        String cleanedText = cleanJsonResponse(text);

        // 用 converter 把文本转成 Bean
        StressDetectionVO result = converter.convert(cleanedText);
        return BaseResult.success(result);
    }
}
