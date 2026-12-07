package br.com.senai.reservasalas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal: é por aqui que a aplicação inicia.
 *
 * <p>{@code @SpringBootApplication} liga a configuração automática do Spring Boot
 * e faz o "component scan": o Spring procura classes anotadas com
 * {@code @RestController}, {@code @Service}, {@code @Repository}, {@code @Configuration}...
 * NESTE pacote e nos SUBPACOTES. Por isso todas as outras classes ficam dentro de
 * {@code br.com.senai.reservasalas.*}. Se você criar uma classe fora desse pacote,
 * o Spring não vai enxergá-la.</p>
 *
 * <p>Ordem do que acontece ao rodar:</p>
 * <ol>
 *   <li>conecta no PostgreSQL;</li>
 *   <li>o Flyway executa as migrations pendentes (V1, V2...);</li>
 *   <li>o Hibernate valida as entidades contra as tabelas (ddl-auto=validate);</li>
 *   <li>o Tomcat sobe na porta 8080.</li>
 * </ol>
 */
@SpringBootApplication
public class ReservaSalasApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservaSalasApiApplication.class, args);
    }
}
