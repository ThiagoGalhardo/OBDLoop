# Test guide • Roteiro de testes

Use after a build is available. Aplicar quando houver uma versão instalável.

| Test | Pass condition | Critério |
|---|---|---|
| Simulator | Compare an independent stream of 10,000 replies against the exported bytes. Preserve duplicates, split prompts and late replies. | Comparar 10 mil respostas byte a byte com fonte independente, incluindo repetições, fragmentos e atrasos. |
| Recovery | Kill a simulated capture during writes. Reopen it and verify every committed event. | Interromper uma simulação durante a escrita e conferir os eventos confirmados após reabrir. |
| Connection | While parked, confirm both the adapter and a valid ECU response. | Com o carro estacionado, confirmar o adaptador e uma resposta válida da central. |
| Background | Start while parked, lock the phone and review after parking again. Note duration, battery change and longest gap per PID. | Iniciar estacionado, bloquear a tela e revisar ao estacionar novamente. Anotar duração, bateria e maior intervalo por PID. |
| Export | Check sample counts, gaps and timestamps after reopening. | Conferir contagens, lacunas e horários após reabrir o arquivo. |

Test on a simulator before using a vehicle. Do not interact with the app while driving. Hardware tests can reveal gaps but cannot prove that every ECU event reached the phone.

Teste no simulador primeiro. Não manipule o aplicativo enquanto dirige. Um teste no carro pode revelar lacunas, mas não comprova que todos os eventos da central chegaram ao celular.
