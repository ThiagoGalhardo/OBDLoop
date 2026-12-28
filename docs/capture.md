# Capture contract • Regras de gravação

Proposed v1. These requirements apply to every vehicle. Requisitos propostos para qualquer veículo.

| Event | Required behavior | Comportamento esperado |
|---|---|---|
| Read | Copy the exact bytes returned by the socket before parsing. Preserve trailing bytes after the ELM prompt. | Copiar os bytes antes da interpretação e preservar as sobras após o prompt. |
| Write | Record intent and local result separately. | Separar tentativa de envio e resultado local. |
| Duplicate | Record each new reply once even if the value repeats. | Registrar cada resposta inclusive com valor igual. |
| Timeout | Preserve partial data, mark the gap and resynchronize before the next query. | Preservar o trecho parcial e ressincronizar antes da próxima consulta. |
| Unknown PID | Preserve the reply and mark it undecoded. | Guardar a resposta e indicar ausência de fórmula. |
| Backpressure | Slow down polling before the queue fills. Stop visibly on unrecoverable storage failure. | Reduzir consultas antes da saturação e avisar se for necessário parar. |
| Crash | Report the last committed sequence. An uncommitted tail may be lost. | Informar a última sequência confirmada e a possível perda do último lote. |
| Export | Default to a redacted analysis file. Require explicit choice for raw data. | Exportar uma versão sem identificadores por padrão. Exigir escolha explícita para dados brutos. |

Use session ID, segment ID, monotonically increasing sequence number and elapsed time for ordering. Store UTC for display across devices. Views can downsample charts without changing the journal.

Ordenar por sessão, segmento, sequência crescente e tempo monotônico. Armazenar UTC para comparar dispositivos. Reduzir os pontos de um gráfico somente na apresentação.

## Synthetic fixture • Exemplo simulado

The [test fixture](../examples/coolant.json) represents bytes as hexadecimal. It exercises two replies with the same temperature and a missing measurement. No personal log is required.

O [exemplo](../examples/coolant.json) representa bytes em hexadecimal. Há duas respostas com a mesma temperatura e uma medição ausente. Nenhum dado real é necessário.
