package com.guigu.aicompany.config;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.ai.zhipuai.api.ZhiPuAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ChatClientConfig {

    @Bean
    @Qualifier("openAiClient")
    public ChatClient openAiChatClient(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("我是伴学时光")
                .build();
    }

    //由于spring已经自动装配了yml文件的，这里就不再创建
    // 视觉模型客户端
    @Bean
    @Qualifier("zhiPuVisionClient")
    public ChatClient zhiPuVisionClient(ZhiPuAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("我是伴学时光")
                .build();
    }

    // 文本模型客户端
    @Bean
    @Qualifier("zhiPuTextClient")
    public ChatClient zhiPuTextClient(
            @Value("${spring.ai.zhipuai.api-key}") String apiKey,
            @Value("${spring.ai.zhipuai.base-url}") String baseUrl) {

        // 1. 底层 API
        ZhiPuAiApi api = new ZhiPuAiApi(baseUrl, apiKey);

        // 2. 专用选项（模型名、温度）
        ZhiPuAiChatOptions options = new ZhiPuAiChatOptions();
        options.setModel("glm-4.5-flash");
        options.setTemperature(0.7);

        // 3. 创建 Model
        ZhiPuAiChatModel textModel = new ZhiPuAiChatModel(api, options);

        // 4. 包成 ChatClient
        return ChatClient.builder(textModel)
                .defaultSystem("我是伴学时光，专注于文本内容分析")
                .build();
    }
}
