package br.edu.utfpr.pagamento.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_PAGAMENTO = "fila.pagamento";
    public static final String FILA_PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String DLX_EXCHANGE = "dlx.pagamento";
    public static final String FILA_EMAIL = "fila.email";
    public static final String FILA_ESTOQUE = "fila.estoque";
    public static final String FILA_FISCAL = "fila.fiscal";

    @Bean
    Queue filaPagamento() {
        return QueueBuilder.durable(FILA_PAGAMENTO)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(FILA_PAGAMENTO_DLQ)
                .build();
    }

    @Bean
    Queue filaPagamentoDlq() {
        return QueueBuilder.durable(FILA_PAGAMENTO_DLQ).build();
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    Binding filaPagamentoDlqBinding(Queue filaPagamentoDlq, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(filaPagamentoDlq)
                .to(deadLetterExchange)
                .with(FILA_PAGAMENTO_DLQ);
    }
}
