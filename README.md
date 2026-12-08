# pagamento-service

Serviço de pagamento do Projeto Prático 2 (TSIN36B).

Consome a fila `fila.pagamento` e simula a transação:

- **Valor positivo:** aprova, envia e-mail com o resultado e publica em `fila.estoque` e `fila.fiscal`.
- **Valor negativo:** rejeita a mensagem, que é roteada pela dead letter exchange para `fila.pagamento.dlq`, consumida pelo Gerenciador de Eventos.

## Filas

- Consome: `fila.pagamento`
- Publica: `fila.estoque`, `fila.fiscal`, `fila.email`
- DLQ declarada em `fila.pagamento` com `x-dead-letter-exchange: dlx.pagamento` → `fila.pagamento.dlq`

Porta: `8084`
