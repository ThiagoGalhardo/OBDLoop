<div align="center">

# OBDLoop

**Gravador de viagens e dados OBD-II para Android, com código aberto.**

[![Fase](https://img.shields.io/badge/fase-desenvolvimento-0f766e)](#estado-do-projeto)
[![Plataforma](https://img.shields.io/badge/meta-Android_8%2B-38566b)](#compatibilidade)
[![Licença](https://img.shields.io/badge/licença-MIT-0f766e)](LICENSE)

[English](README.md) · **Português do Brasil**

[Como funciona](#o-que-conta-como-leitura) · [Compatibilidade](#compatibilidade) · [Etapas](#etapas) · [Contribuir](CONTRIBUTING.md)

</div>

A temperatura do motor ficou em 90 °C por dez minutos. O carro respondeu 90 °C a cada consulta? Ou a conexão caiu e o painel continuou mostrando o último valor?

O OBDLoop nasceu dessa dúvida. A ideia é que você possa tocar em qualquer ponto do gráfico de uma viagem e consultar a resposta que gerou aquela leitura. Se o carro parar de responder, o gráfico deve mostrar a lacuna.

## Estado do projeto

**Em desenvolvimento inicial. Ainda não há APK do OBDLoop.** A base escolhida é o [OBD2 Dash, de Mohid Fida](https://github.com/M0hid-ai/obd2-dash). O código importado ainda inclui recursos da base, como acesso à rede e limpeza de falhas. Use o simulador até validarmos a versão somente leitura. Os testes em veículos ainda estão pendentes.

Por enquanto, você pode revisar as [regras de gravação](docs/capture.md), propor casos de teste ou descrever quais equipamentos consegue testar. Quando houver uma versão instalável, use o [roteiro de validação](docs/testing.md).

## O que conta como leitura?

Exemplo simulado de três consultas ao sensor de temperatura do líquido de arrefecimento.

| Tempo | Consulta | Resposta | Registro |
|---|---|---|---|
| 0,0 s | `01 05` | `41 05 82` | 90 °C |
| 1,0 s | `01 05` | `41 05 82` | Outra leitura de 90 °C |
| 2,0 s | `01 05` | `NO DATA` | Lacuna com a resposta preservada |

Três consultas, duas medições e uma lacuna. A escolha dos mostradores no painel e o bloqueio da tela não devem alterar o registro.

## Como os dados serão usados

~~~mermaid
flowchart TD
    A[Central do veículo] --> B[Adaptador ELM327]
    B --> C[Leitor Bluetooth no Android]
    C --> D[(Registro local)]
    D --> E[Decodificador versionado]
    E --> F[Gráficos e reprodução]
    D --> G[Arquivo técnico]
    E --> H[Exportação CSV]
~~~

- **Gravar no celular.** Preservar os bytes recebidos, valores repetidos, falhas e reconexões. Mostrar até onde os dados foram salvos.
- **Entender uma viagem.** Comparar temperatura, rotação, velocidade e carga na mesma linha do tempo e conferir a idade de cada valor.
- **Reanalisar o histórico.** Aplicar novas fórmulas a respostas antigas sem alterar o registro original.
- **Manter o controle.** A primeira versão será local, sem conta obrigatória ou envio de telemetria. GPS opcional. Sem apagar falhas ou acionar componentes do carro.

## Compatibilidade

| Componente | Meta inicial | Validação |
|---|---|---|
| Celular | Android 8.0 ou superior | Pendente |
| Adaptador | Compatível com ELM327 e Bluetooth clássico com perfil serial SPP | Pendente |
| Veículo | Qualquer marca com dados OBD-II padronizados acessíveis | Por combinação de carro e adaptador |
| BLE, Wi-Fi, USB e módulos proprietários | Fora da primeira etapa | Contribuições bem-vindas |

Cada veículo oferece um conjunto de sensores. O aplicativo só pode registrar o que chega ao leitor. Mudanças rápidas podem ocorrer entre consultas. A captura integral da rede CAN e o acesso a todas as centrais ficam fora do escopo inicial.

## Compilar a base importada

Instale o JDK 17 ou 21, a plataforma Android SDK 36 e o Build Tools 36. Na raiz do repositório, execute o Gradle Wrapper. No Windows, use `gradlew.bat`.

~~~sh
./gradlew testDebugUnitTest assembleDebug
~~~

Caminho esperado do APK: `app/build/outputs/apk/debug/app-debug.apk`. As instruções vêm do projeto original e ainda precisam de validação independente. Consulte as [regras de gravação](docs/capture.md).

## Etapas

| Marco | Como validar |
|---|---|
| 01 · Base reproduzível | Registrar a revisão original, compilar do zero, documentar ferramentas e testar o simulador |
| 02 · Gravação | Comparar byte a byte 10 mil respostas simuladas com repetições e fragmentação |
| 03 · Confiabilidade | Testar tela apagada, desconexões, interrupções de escrita e pouco espaço |
| 04 · Versão de teste | Publicar instruções de compilação, limitações conhecidas e exemplo verificado de exportação |
| 05 · Validação comunitária | Documentar sucessos e falhas em diferentes celulares, adaptadores e veículos |

Consulte os [critérios de aceitação](docs/testing.md) e a [matriz de compatibilidade](docs/compatibility.md).

## Privacidade e segurança

Configure o aparelho com o carro estacionado. Respostas brutas podem conter o chassi do veículo. O GPS pode revelar sua casa ou seu trabalho. Compartilhe exemplos simulados ou trechos revisados sem identificadores. Consulte [como relatar problemas de segurança](SECURITY.md).

## Como contribuir

Você pode ajudar com Kotlin, traduções, testes de adaptadores e documentação. O [guia de contribuição](CONTRIBUTING.md) explica como descrever um problema com a versão do app, o tipo de conexão e o menor exemplo que reproduz a falha.

## Licença e créditos

[MIT](LICENSE). A base escolhida é o [OBD2 Dash](https://github.com/M0hid-ai/obd2-dash), copyright © 2026 Mohid Fida. Preservamos a licença original. Consulte a [origem do código](docs/provenance.md).
