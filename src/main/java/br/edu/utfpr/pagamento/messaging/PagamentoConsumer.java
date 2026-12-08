package br.edu.utfpr.pagamento.messaging;

import br.edu.utfpr.pagamento.config.RabbitConfig;
import br.edu.utfpr.pagamento.domain.CompraEvento;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PagamentoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PagamentoConsumer.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public PagamentoConsumer(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO)
    public void receber(org.springframework.amqp.core.Message message) {
        String corpo = new String(message.getBody());
        try {
            CompraEvento evento = objectMapper.readValue(corpo, CompraEvento.class);
            if (evento.valor() < 0) {
                log.error("Pagamento com valor negativo para a compra {}. Rejeitando para a DLQ.", evento.compraId());
                rabbitTemplate.convertAndSend(RabbitConfig.DLX_EXCHANGE, RabbitConfig.FILA_PAGAMENTO_DLQ, corpo,
                        m -> {
                            m.getMessageProperties().setHeader("x-compra-id", evento.compraId());
                            return m;
                        });
                return;
            }
            log.info("Pagamento da compra {} aprovado no valor de R$ {}", evento.compraId(), evento.valor());
            String emailResultado = objectMapper.writeValueAsString(Map.of(
                    "tipo", "RESULTADO_PAGAMENTO",
                    "compraId", evento.compraId(),
                    "mensagem", "Pagamento aprovado no valor de R$ " + evento.valor()));
            rabbitTemplate.convertAndSend(RabbitConfig.FILA_EMAIL, emailResultado);
            rabbitTemplate.convertAndSend(RabbitConfig.FILA_ESTOQUE, corpo);
            rabbitTemplate.convertAndSend(RabbitConfig.FILA_FISCAL, corpo);
        } catch (Exception e) {
            log.error("Erro ao processar pagamento", e);
            throw new IllegalStateException(e);
        }
    }
}
