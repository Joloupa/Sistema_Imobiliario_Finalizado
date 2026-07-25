package web.sistemaAluguelImovel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import web.sistemaAluguelImovel.interceptor.NotificacaoHeaderInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    
    private NotificacaoHeaderInterceptor notificacaoInterceptor;

    public WebConfig(NotificacaoHeaderInterceptor notificacaoInterceptor) {
        this.notificacaoInterceptor = notificacaoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(notificacaoInterceptor);
    }
}
