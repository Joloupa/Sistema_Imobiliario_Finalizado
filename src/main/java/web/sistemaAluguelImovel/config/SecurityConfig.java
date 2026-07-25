package web.sistemaAluguelImovel.config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import web.sistemaAluguelImovel.notification.NotificacaoSweetAlert2;
import web.sistemaAluguelImovel.notification.TipoNotificaoSweetAlert2;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(configurer -> configurer
                // Qualquer um pode fazer requisições para essas URLs
                .requestMatchers("/favicon.ico", "/css/**", "/js/**", "/images/**", "/",
                        "/index.html", "/login", "/cadastro", "/cadastro/**")
                .permitAll()
                // Um usuário autenticado e com o papel ADMIN pode fazer requisições para
                // essas URLs
                // .requestMatchers("/vacina/cadastrar").hasRole("ADMIN")
                // .requestMatchers("/imovel/cadastrar").hasRole("ADMIN")
                // .requestMatchers("/usuario/cadastrar").hasRole("ADMIN")
                .requestMatchers("/relatorios/todasvacinas").hasAuthority("ADMIN") // Seria para ter
                                                                              // acesso ao relatorio
                //AS DUAS LINHAS DE BAIXO SÃO AS ORIGINAIS
                // .requestMatchers("/usuario/**").hasRole("ADMIN")
                // .requestMatchers("/imovel/**").hasRole("ADMIN")

                //TESTE DE BAIXO 1
                // .requestMatchers("/usuario/**").permitAll()
                // .requestMatchers("/imovel/**").permitAll()

                //TESTE DE BAIXO SOLUÇÃO 2
                // Qualquer usuário autenticado pode pesquisar/cadastrar usuários e imóveis
                // (não é uma funcionalidade restrita a ADMIN; hasAuthority("ADMIN") aqui
                // bloqueava indevidamente qualquer usuário autenticado sem esse papel)
                // Exclusão (remoção) de imóveis e usuários é operação administrativa;
                // usuário comum pode cadastrar/pesquisar/editar (o seu próprio) mas não
                // excluir nem mexer nos imóveis/usuários dos demais. A checagem de que o
                // imóvel pertence ao próprio usuário comum é feita no ImovelController.
                .requestMatchers("/imovel/remover/**").hasAuthority("ADMIN")
                .requestMatchers("/imovel/alterar/**").hasAuthority("ADMIN")
                .requestMatchers("/usuario/remover/**").hasAuthority("ADMIN")
                .requestMatchers("/usuario/alterar/**").hasAuthority("ADMIN")
                .requestMatchers("/usuario/**").authenticated()
                .requestMatchers("/imovel/**").authenticated()
                .requestMatchers("/contrato/**").authenticated()
                // Cadastro de contas de acesso (login + papéis) é uma operação
                // administrativa e não tinha nenhuma proteção — ficava liberada
                // para qualquer pessoa não autenticada (falha de controle de acesso)
                .requestMatchers("/usuariopapel/**").hasAuthority("ADMIN")

                // Tabela de logins cadastrados no sistema: acesso exclusivo do ADMIN
                .requestMatchers("/logins/**").hasAuthority("ADMIN")


                // .requestMatchers("URL").hasAnyRole("ADMIN", // "USUARIO")
                // .requestMatchers("/login").permitAll()).formLogin(form -> form
                 .anyRequest().permitAll()).formLogin(form -> form //Ou use esse se a linha de cima não der certo
                // .anyRequest().authenticated()).formLogin(form -> form
                        // Uma página de login customizada
                        .loginPage("/login")
                        // Define a URL para onde o usuário será redirecionado após o login
                        .defaultSuccessUrl("/index.html").successHandler(successHandler())
                        // Define a URL para o caso de falha no login
                        // .failureUrl("/login-error")
                        .permitAll())
                .logout(logout -> logout.logoutUrl("/logout")
                         .logoutSuccessHandler((_, response, _) -> response //DESCOMENTEI
                         .addHeader("HX-Redirect", "/")) //DESCOMENTEI
                        .logoutSuccessHandler((request, response, authentication) -> {
                            if ("true".equals(request.getHeader("HX-Request"))) {
                                response.addHeader("HX-Trigger", "atualizarAuth");
                                String hxLocationPayload =
                                        "{\"path\":\"/\", \"target\":\"#main\", \"swap\":\"outerHTML\"}";
                                response.addHeader("HX-Location", hxLocationPayload);
                                response.setStatus(HttpServletResponse.SC_OK);
                            } else {
                                response.sendRedirect("/");
                            }
                        }).invalidateHttpSession(true).deleteCookies("JSESSIONID"))
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
                .csrf((csrf) -> csrf
                        // .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()));
        return http.build();
    }

    // private AuthenticationSuccessHandler successHandler() {
    //     return (request, response, authentication) -> {

    //          authentication.getAuthorities()
    //             .forEach(a -> System.out.println("ROLE: " + a.getAuthority()));

    //         String targetUrl = "/index.html"; // Default para login padrão
    //         boolean isDeepLink = false;


    //         RequestCache requestCache = new HttpSessionRequestCache();
    //         SavedRequest savedRequest = requestCache.getRequest(request, response);
    //         if (savedRequest != null) {
    //             targetUrl = savedRequest.getRedirectUrl();
    //             requestCache.removeRequest(request, response); // Limpa o cache
    //             isDeepLink = true; // Marca que recuperamos uma navegação anterior
    //         }

    //         // Mensagem de sucesso exibida na página de destino (toast SweetAlert2,
    //         // usando a mesma infraestrutura já utilizada nos cadastros do sistema)
    //         FlashMap flashMap = new FlashMap();
    //         flashMap.put("notificacao", new NotificacaoSweetAlert2("Login realizado com sucesso!",
    //                 TipoNotificaoSweetAlert2.SUCCESS, 4000));
    //         flashMap.setTargetRequestPath(targetUrl);
    //         new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);

    //         if (isDeepLink) {
    //             String hxLocationPayload = String.format(
    //                     "{\"path\":\"%s\", \"target\":\"#main\", \"swap\":\"outerHTML\"}",
    //                     targetUrl);
    //             response.addHeader("HX-Location", hxLocationPayload);
    //             response.addHeader("HX-Trigger", "atualizarAuth");
    //         } else {
    //             response.addHeader("HX-Redirect", targetUrl);
    //         }
    //         response.setStatus(HttpServletResponse.SC_OK);
    //     };
    // }

    // FRAGMENTO ABAIXO É TEMPORARIO, EXCLUIR DEPOIS DE TESTAR
    // INACREDITAVEL ESSE FRAGMENTO FUNCIONOU
   private AuthenticationSuccessHandler successHandler() {
    return (request, response, authentication) -> {

        authentication.getAuthorities()
            .forEach(a -> System.out.println("ROLE: " + a.getAuthority()));

        response.sendRedirect("/index.html");
    };
}

    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery("select nome_usuario, senha, ativo " + "from usuariopapel "
                + "where nome_usuario = ?");

        //O freagmento de baixo foi substituido pelo fragmento que está abaixo dele

        // manager.setAuthoritiesByUsernameQuery("SELECT tab.nome_usuario , papel.nome FROM"
        //         + "(SELECT usuario.nome_usuario , usuario.codigo FROM usuariopapel WHERE nome_usuario = ?) as tab "
        //         + " INNER JOIN usuario_papel ON codigo_usuario = tab.codigo "
        //         + " INNER JOIN papel ON codigo_papel = papel.codigo;");
        

        manager.setAuthoritiesByUsernameQuery("SELECT up.nome_usuario, p.nome "
                + "FROM usuariopapel up " + "INNER JOIN usuario_papel upa "
                + "ON up.codigo = upa.codigo_usuario " + "INNER JOIN papel p "
                + "ON p.codigo = upa.codigo_papel " + "WHERE up.nome_usuario = ?");
                return manager;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

        // Usar um PasswordEncoder que aceite todos os esquemas disponiveis no Spring
        // Security
        // mas escolhendo quais vamos aceitar. As senhas comecam dizendo qual o esquema
        // usado {noop}, {bcrypt}, {argon2}
        String idEnconder = "argon2";
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());
        encoders.put("noop", NoOpPasswordEncoder.getInstance());
        // encoders.put("bcrypt", new BCryptPasswordEncoder());
        // encoders.put("pbkdf2", new Pbkdf2PasswordEncoder());
        // encoders.put("scrypt", new SCryptPasswordEncoder());
        // encoders.put("sha256", new StandardPasswordEncoder());
        PasswordEncoder passwordEncoder = new DelegatingPasswordEncoder(idEnconder, encoders);
        return passwordEncoder;
    }

}


final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {
    // private final CsrfTokenRequestHandler plain = new
    // CsrfTokenRequestAttributeHandler();
    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            Supplier<CsrfToken> csrfToken) {
        // Always use XorCsrfTokenRequestAttributeHandler to provide BREACH protection
        // of the CsrfToken when it is rendered in the response body.
        this.xor.handle(request, response, csrfToken);
        // Render the token value to a cookie by causing the deferred token to be
        // loaded.
        csrfToken.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        // String headerValue = request.getHeader(csrfToken.getHeaderName());
        // return (StringUtils.hasText(headerValue) ? this.plain :
        // this.xor).resolveCsrfTokenValue(request, csrfToken);
        // Essa lógica original assume que o frontend leu o cookie cru e enviou no
        // header.
        // Mas, no seu caso, o HTMX está lendo o header de resposta (que o Spring já
        // mascarou) e enviando de volta. Portanto, precisamos usar o 'this.xor' para
        // desmascarar.
        return this.xor.resolveCsrfTokenValue(request, csrfToken);
    }
}
