# Diagrama de classes

![Diagrama de classes](diagrama-de-classes.png)

O diagrama acima também está em formato Mermaid logo abaixo (o GitHub desenha automaticamente). As classes estão agrupadas pelos pacotes do projeto, o que mostra a organização MVC: `visao` → `controle` → `modelo`, com a persistência isolada no pacote `persistencia`.

Classes auxiliares não desenhadas para manter o diagrama legível: `RegraNegocioException` e `PersistenciaException` (exceções), `CasoReferencia` e `CenarioEquipe` (montam os dados de exemplo), `Estilo`, `Botao`, `PainelArredondado` e `Icone` (componentes visuais) e `Main` (inicia o programa).

```mermaid
classDiagram
    direction TB
    namespace modelo {
        class Planejamento {
            -String nome
            -Map~Integer,Participante~ participantes
            -List~Despesa~ despesas
            +cadastrarParticipante(int, String, long) void
            +alterarParticipante(int, String, long) void
            +excluirParticipante(int) void
            +adicionarDespesa(Despesa) void
            +substituirDespesa(int, Despesa) void
            +removerDespesa(int) void
            +totalDoParticipante(Participante) long
            +custoTotal() long
            +valorExcedido(Participante) long
        }
        class Participante {
            -int codigo
            -String nome
            -long orcamento
            +getCodigo() int
            +setNome(String) void
            +setOrcamento(long) void
        }
        class Despesa {
            <<abstract>>
            -String descricao
            -long valor
            -List~Participante~ participantes
            -boolean essencial
            -int prioridade
            +calcularRateio()* Map~Integer,Long~
            +getTipo()* String
            +valorDe(Participante) long
            +getCustoTotal() long
            +envolve(Participante) boolean
        }
        class DespesaFixa {
            +calcularRateio() Map~Integer,Long~
            +getTipo() String
        }
        class DespesaPorPessoa {
            +calcularRateio() Map~Integer,Long~
            +getTipo() String
        }
        class SimuladorAlternativas {
            +simular(Planejamento) ResultadoSimulacao
        }
        class ResultadoSimulacao {
            -boolean temSolucao
            -List~Despesa~ mantidas
            -List~Despesa~ retiradas
            +getCustoTotal() long
        }
        class Dinheiro {
            +paraCentavos(String, String)$ long
            +formatar(long)$ String
        }
    }
    namespace controle {
        class PlanejamentoController {
            -Planejamento planejamento
            -Persistencia persistencia
            -List~Runnable~ ouvintes
            +cadastrarParticipante(String, String, String) void
            +salvarDespesa(int, String, String, String, List) void
            +excluirDespesa(int) void
            +simular() ResultadoSimulacao
            +salvar(File) void
            +carregar(File) void
        }
    }
    namespace persistencia {
        class Persistencia {
            <<interface>>
            +salvar(Planejamento, File) void
            +carregar(File) Planejamento
        }
        class ArquivoPersistencia {
            +salvar(Planejamento, File) void
            +carregar(File) Planejamento
        }
    }
    namespace visao {
        class JanelaPrincipal {
            -CardLayout cartoes
            +mostrarPagina(int) void
        }
        class PainelParticipantes
        class PainelDespesas
        class PainelResumo
        class PainelSimulador
    }
    Planejamento "1" *-- "0..*" Participante : participantes
    Planejamento "1" *-- "0..*" Despesa : despesas
    Despesa "0..*" --> "1..*" Participante : envolve
    Despesa <|-- DespesaFixa
    Despesa <|-- DespesaPorPessoa
    Persistencia <|.. ArquivoPersistencia
    PlanejamentoController "1" --> "1" Planejamento
    PlanejamentoController "1" --> "1" Persistencia
    PlanejamentoController ..> SimuladorAlternativas
    SimuladorAlternativas ..> ResultadoSimulacao
    JanelaPrincipal *-- PainelParticipantes
    JanelaPrincipal *-- PainelDespesas
    JanelaPrincipal *-- PainelResumo
    JanelaPrincipal *-- PainelSimulador
    JanelaPrincipal --> PlanejamentoController
```

## Justificativa das relações

- **Planejamento – Participante (composição, 1 para 0..\*)**: os participantes só existem dentro de um planejamento. Ficam num `TreeMap<Integer, Participante>` com o código como chave, o que impede código repetido e mantém a ordem crescente usada no rateio dos centavos.
- **Planejamento – Despesa (composição, 1 para 0..\*)**: as despesas também pertencem ao planejamento. Ficam num `ArrayList<Despesa>` porque a ordem de cadastro importa para as tabelas e o acesso é pelo índice da linha selecionada.
- **Despesa – Participante (associação, 0..\* para 1..\*)**: toda despesa tem pelo menos um participante, e um participante pode estar em várias despesas. A despesa guarda a referência ao **mesmo objeto** `Participante` do planejamento; por isso, quando o orçamento ou o nome mudam, tudo é recalculado sem duplicar dados.
- **Despesa ← DespesaFixa / DespesaPorPessoa (herança)**: `calcularRateio()` é abstrato e cada subclasse implementa a sua regra. O `Planejamento` só usa referências do tipo `Despesa` (polimorfismo).
- **Persistencia ← ArquivoPersistencia (realização)**: o controlador depende apenas da interface, então a forma de salvar pode mudar sem alterar o resto.
- **PlanejamentoController → Planejamento / Persistencia (associação 1 para 1)**: o controlador recebe as ações da tela, chama o modelo e avisa as telas registradas para se atualizarem.
- **JanelaPrincipal ◆ painéis (composição)**: cada página da interface é um painel criado e mantido pela janela.

## Operações principais

| Operação | Classe | Conceito |
|---|---|---|
| `calcularRateio()` | `DespesaFixa`, `DespesaPorPessoa` | sobrescrita / polimorfismo |
| `totalDoParticipante()` | `Planejamento` | usa referências do tipo abstrato `Despesa` |
| `setNome()`, `setOrcamento()` | `Participante` | encapsulamento com validação |
| `excluirParticipante()` | `Planejamento` | regra de vínculo (impede excluir quem tem despesa) |
| `salvar()`, `carregar()` | `Persistencia` / `ArquivoPersistencia` | interface + serialização |
| `simular()` | `SimuladorAlternativas` | objetivo extra (busca por máscara de bits) |
