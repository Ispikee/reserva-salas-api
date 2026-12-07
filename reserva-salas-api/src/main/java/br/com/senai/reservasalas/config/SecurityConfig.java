package br.com.senai.reservasalas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * CONFIGURAÇÃO DE SEGURANÇA (Spring Security 6 / Spring Boot 3).
 *
 * <p>Só de colocar a dependência spring-boot-starter-security no pom.xml, TODAS as
 * rotas passam a exigir login com um usuário "user" e senha aleatória impressa no
 * console. Esta classe substitui esse comportamento padrão pelo que o enunciado pede:</p>
 * <ul>
 *   <li>GET /status é público;</li>
 *   <li>todo o resto (salas e reservas) exige HTTP Basic;</li>
 *   <li>usuário "avaliador" com senha "senai123" codificada com BCrypt.</li>
 * </ul>
 *
 * <p>Como funciona o HTTP Basic: o cliente envia o cabeçalho
 * {@code Authorization: Basic base64(usuario:senha)} em TODA requisição.
 * No Postman/Insomnia: aba "Auth" -> "Basic Auth" -> usuário e senha.
 * No curl: {@code curl -u avaliador:senai123 ...}</p>
 */
@Configuration      // classe que fornece "beans" (objetos gerenciados pelo Spring)
@EnableWebSecurity  // liga a configuração web do Spring Security
public class SecurityConfig {

    /**
     * Define AS REGRAS de acesso: quais rotas são públicas e quais exigem login.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protege aplicações com FORMULÁRIO + COOKIE de sessão. Numa API REST
                // stateless com HTTP Basic ele não se aplica, e se ficar ligado,
                // todo POST/PUT/PATCH seria bloqueado com 403. Por isso desligamos.
                .csrf(csrf -> csrf.disable())

                // STATELESS: o servidor não cria sessão (nem cookie JSESSIONID).
                // Cada requisição precisa mandar as credenciais de novo — é o esperado em REST.
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Regras de autorização. A ORDEM IMPORTA: a primeira regra que
                // "casar" com a requisição é a que vale, então as mais específicas vêm antes.
                .authorizeHttpRequests(auth -> auth
                        // Rota pública de verificação de funcionamento
                        .requestMatchers(HttpMethod.GET, "/status").permitAll()
                        // "/error" é a rota interna para onde o Spring encaminha erros.
                        // Liberá-la evita que um erro vire um 401 confuso.
                        .requestMatchers("/error").permitAll()
                        // Qualquer outra rota (salas, reservas...) exige usuário autenticado
                        .anyRequest().authenticated()
                )

                // Liga a autenticação HTTP Basic com as configurações padrão.
                // Sem credenciais, ou com credenciais erradas, a resposta é
                // 401 Unauthorized com o cabeçalho "WWW-Authenticate: Basic".
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    /**
     * Codificador de senhas. O BCrypt gera um HASH (irreversível) com "sal"
     * aleatório: a mesma senha gera hashes diferentes a cada vez, e não dá para
     * descobrir a senha a partir do hash. Na hora do login, o Spring usa
     * {@code passwordEncoder.matches(senhaDigitada, hashGuardado)}.
     *
     * <p>NUNCA guarde senha em texto puro (nem use {@code {noop}}): isso tira pontos
     * no critério "a senha é tratada adequadamente".</p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Usuário exigido pelo enunciado, guardado em memória (não precisa de tabela,
     * pois cadastro de usuários NÃO faz parte do simulado).
     *
     * <p>A senha passa pelo {@code passwordEncoder.encode(...)}, então o que fica
     * guardado é o hash BCrypt, e não "senai123".</p>
     *
     * <p>roles("USER") é obrigatório para criar o usuário, mas não usamos perfis
     * diferentes (o enunciado diz que não é necessário).</p>
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails avaliador = User.builder()
                .username("avaliador")
                .password(passwordEncoder.encode("senai123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(avaliador);
    }
}
