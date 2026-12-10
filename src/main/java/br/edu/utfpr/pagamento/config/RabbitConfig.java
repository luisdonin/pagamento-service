package br.edu.utfpr.pagamento.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_PAGAMENTO = "fila.pagamento";
    public static final String FILA_PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String FILA_ESTOQUE = "fila.estoque";
    public static final String FILA_FISCAL = "fila.fiscal";
    public static final String FILA_EMAIL = "fila.email";
    public static final String DLX_EXCHANGE = "dlx.pagamento";

    @Bean
    public Queue filaPagamento() {
        return new Queue(FILA_PAGAMENTO, true, false, false,
                java.util.Map.of(
                        "x-dead-letter-exchange", DLX_EXCHANGE,
                        "x-dead-letter-routing-key", FILA_PAGAMENTO_DLQ));
    }

    @Bean
    public Queue filaPagamentoDlq() {
        return new Queue(FILA_PAGAMENTO_DLQ, true);
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(filaPagamentoDlq()).to(dlxExchange()).with(FILA_PAGAMENTO_DLQ);
    }

    @Bean
    public Queue filaEstoque() {
        return new Queue(FILA_ESTOQUE, true);
    }

    @Bean
    public Queue filaFiscal() {
        return new Queue(FILA_FISCAL, true);
    }

    @Bean
    public Queue filaEmail() {
        return new Queue(FILA_EMAIL, true);
    }
}
