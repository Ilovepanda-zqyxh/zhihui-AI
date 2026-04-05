package com.xuh.answer.config;

import com.zhipu.oapi.ClientV4;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class AiConfig {

    /**
     * apiKey，需要从开放平台获�?     */
    private String apiKey;

    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "apiKey", matchIfMissing = false)
    public ClientV4 getClientV4() {
        if (StringUtils.isBlank(apiKey) || "改为自己�?key".equals(apiKey)) {
            return null;
        }
        return new ClientV4.Builder(apiKey).build();
    }
}
