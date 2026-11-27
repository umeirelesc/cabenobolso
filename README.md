# Cabe no Bolso – Planejador de despesas compartilhadas

Atividade final de Programação Orientada a Objetos.

Aplicação desktop em **Java Swing** para planejar as despesas de um passeio em grupo. Ela cadastra os participantes com o orçamento de cada um e as despesas (fixas ou por pessoa). A partir disso, calcula quanto cada participante vai gastar, mostra quem passou do orçamento e permite salvar e abrir o planejamento em arquivo.

![Tela de resumo](docs/tela-resumo.png)

## Equipe

| Nome | Matrícula |
|---|---|
| Matheus Castro Meireles | 2641580 |
| Felipe Silva Gonzaga | 2642533 |
| Cibely Dias Felix | 26416657 |
| José Airton Jorge Ferreira da Silva | 2640874 |
| Daniel Germano de Sousa Peixoto | 2640909 |

A contribuição de cada integrante está registrada no relatório técnico.

## Requisitos

- **Para executar:** Java 8 ou mais novo (JRE ou JDK). O projeto foi testado com o JDK 21 (Eclipse Temurin).
- **Para compilar:** JDK 11 ou mais novo (usa a opção `--release 8`).
- **Dependências:** nenhuma. Usa somente a biblioteca padrão do Java (Swing e `java.io`).

Se o Java não estiver instalado, baixe o **Temurin** em https://adoptium.net. Na instalação, marque a opção **"Add to PATH"**.

## Como executar

**Windows:** clique duas vezes em **`ABRIR.bat`** (ou em `CabeNoBolso.jar`).

**Linux/macOS ou terminal:**

```
java -jar CabeNoBolso.jar
```

O programa abre com um planejamento vazio. Para ver dados prontos, use o menu **Arquivo**:

- **Carregar exemplo (Ana, Bruno e Carla)**: caso de referência da seção 4 do enunciado.
- **Carregar cenário da equipe (jantar no Esttaleiro)**: cenário próprio da equipe.

Também é possível usar **Abrir arquivo** com os arquivos da pasta `dados/`.

## Como compilar

**Windows:** clique duas vezes em **`RECOMPILAR.bat`**. Ele compila o código e gera um novo `CabeNoBolso.jar`.

**Terminal (qualquer sistema), a partir da pasta do projeto:**

```
javac --release 8 -encoding UTF-8 -d bin -sourcepath src src/cabenobolso/app/Main.java src/cabenobolso/teste/TestesPlanejamento.java
java -cp bin cabenobolso.app.Main
```

## Organização das pastas

```
cabe-no-bolso/
├── ABRIR.bat / TESTAR.bat / RECOMPILAR.bat
├── CabeNoBolso.jar             programa já compilado
├── dados/
│   ├── passeio_turma.dat       caso de referência (seção 4)
│   └── jantar_esttaleiro.dat   cenário da equipe
├── docs/
│   ├── uml.md                  diagrama de classes e justificativas
│   ├── diagrama-de-classes.png
│   ├── saida-dos-testes.txt    resultado da última execução dos testes automáticos
│   ├── tela-resumo.png
│   └── evidencias/             capturas da aplicação usadas no relatório
└── src/cabenobolso/
    ├── app/           Main – inicia o programa
    ├── modelo/        regras e cálculos: Planejamento, Participante, Despesa (abstrata),
    │                  DespesaFixa, DespesaPorPessoa, Dinheiro, SimuladorAlternativas,
    │                  ResultadoSimulacao, RegraNegocioException, CasoReferencia, CenarioEquipe
    ├── controle/      PlanejamentoController – recebe as ações da tela e chama o modelo
    ├── visao/         JanelaPrincipal, um painel por página e componentes visuais
    ├── persistencia/  Persistencia (interface), ArquivoPersistencia, PersistenciaException
    └── teste/         TestesPlanejamento – testes automáticos dos cenários
```

## Como usar

1. **Participantes:** informe código, nome e orçamento e clique em **Cadastrar**. Para alterar ou excluir, clique no participante na tabela.
2. **Despesas:** informe a descrição e o valor, escolha o tipo de divisão (**Fixa** divide o valor entre os marcados; **Por pessoa** cobra o valor de cada marcado) e marque quem participa.
3. **Resumo:** mostra o custo total, quanto cada um paga em cada despesa, o total individual, a barra de uso do orçamento e a situação (dentro ou quanto excedeu).
4. **Simulador:** classifique as despesas como essenciais ou opcionais (com prioridade) e clique em **Simular alternativas**.
5. **Salvar / Abrir arquivo:** botões no menu lateral (ou Ctrl+S / Ctrl+O). Um planejamento acima do orçamento pode ser salvo normalmente para revisão.

Os valores podem ser digitados como `90`, `90,00`, `90.00` ou `1.234,56`. O menu **Ajuda > Como usar** explica tudo isso dentro do programa.

## Como reproduzir os testes

### Testes automáticos

**Windows:** clique duas vezes em **`TESTAR.bat`**. **Terminal:**

```
java -cp CabeNoBolso.jar cabenobolso.teste.TestesPlanejamento
```

A classe `TestesPlanejamento` mostra cada verificação com o valor esperado e o obtido. No final, informa o total aprovado (101 verificações). A saída completa da última execução está em [docs/saida-dos-testes.txt](docs/saida-dos-testes.txt).

| Cenário | Entrada | Resultado esperado |
|---|---|---|
| Caso de referência | Dados da seção 4 | Ana R$ 75,00, Bruno R$ 60,00, Carla R$ 75,00; total R$ 210,00; Ana e Carla excedem R$ 5,00 |
| Centavos no rateio | Fixa de R$ 100,00 para os códigos 1, 2 e 3 | R$ 33,34 / R$ 33,33 / R$ 33,33 (soma R$ 100,00) |
| Entrada ou vínculo inválido | Despesa sem participante, valor negativo ou zero, campo vazio, código duplicado | Mensagem de erro e dados inalterados |
| Alteração de orçamento | Orçamento de Ana = R$ 80,00 | Ana continua com R$ 75,00, agora dentro do limite |
| Exclusão de despesa | Excluir a atividade recreativa | R$ 60,00 por pessoa; total R$ 180,00 |
| Salvar e reiniciar | Salvar, criar outro controlador e carregar | Mesmos dados, vínculos e totais, sem duplicar |
| Problema no arquivo | Arquivo inexistente ou com conteúdo inválido | Mensagem de erro; planejamento atual preservado |
| Exclusão de participante | Excluir participante com despesa | Recusada com mensagem |

### Evidências

As capturas da validação pela interface estão em [docs/evidencias](docs/evidencias):

| Arquivo | O que mostra |
|---|---|
| `01-referencia-resumo.png` | Resumo do caso de referência (seção 4) |
| `02-referencia-simulador.png` | Simulador no caso de referência (retira a sobremesa) |
| `03-referencia-simulador-sem-solucao.png` | Simulador com orçamento de Ana = R$ 40,00 (sem solução) |
| `04-equipe-participantes.png` a `07-equipe-simulador.png` | Páginas da aplicação com o cenário da equipe |
| `08-mensagens-de-validacao.png` | Mensagens de despesa sem participante, valor negativo, descrição vazia, código duplicado, exclusão de participante vinculado e arquivo inválido |

### Testes pela interface

1. **Arquivo > Carregar exemplo** e conferir a página Resumo com a tabela da seção 4 do enunciado.
2. Na página Despesas, tentar adicionar uma despesa sem marcar participantes: deve aparecer uma mensagem e nada é cadastrado.
3. **Salvar** em um arquivo novo, fechar o programa, abrir de novo e usar **Abrir arquivo**.
4. Tentar abrir um arquivo que não seja um planejamento (por exemplo, este README renomeado para `.dat`): aparece a mensagem de erro e o planejamento atual continua aberto.

## Cenário da equipe: jantar de fim de semestre no Esttaleiro

Planejamento de um jantar da equipe no restaurante Esttaleiro, no Cais do Porto, em Fortaleza. Os valores são fictícios, estimados a partir do preço do menu de jantar divulgado pelo restaurante (R$ 115,00 com entrada, prato principal e sobremesa) e de corridas de Uber na cidade. Arquivo: `dados/jantar_esttaleiro.dat`.

| Cód. | Participante | Orçamento | Total | Situação |
|---|---|---|---|---|
| 1 | Matheus | R$ 200,00 | R$ 168,59 | Dentro do orçamento |
| 2 | Felipe | R$ 220,00 | R$ 210,58 | Dentro do orçamento |
| 3 | Cibely | R$ 180,00 | R$ 191,24 | Excede em R$ 11,24 |
| 4 | José Airton | R$ 190,00 | R$ 197,68 | Excede em R$ 7,68 |
| 5 | Daniel | R$ 180,00 | R$ 175,01 | Dentro do orçamento |

| Despesa | Tipo | Valor | Participantes |
|---|---|---|---|
| Uber ida (carro 1) | Fixa | R$ 27,80 | Matheus, Felipe, Cibely |
| Uber ida (carro 2) | Fixa | R$ 31,40 | José Airton, Daniel |
| Menu jantar (entrada, prato principal e sobremesa) | Por pessoa | R$ 115,00 | Todos |
| Refri ou suco | Por pessoa | R$ 12,00 | Todos |
| Aperol Spritz | Por pessoa | R$ 42,00 | Felipe, Cibely, José Airton |
| Tacos de atum (porção extra) | Fixa | R$ 58,00 | Matheus, Felipe, Daniel |
| Uber volta (XL) | Fixa | R$ 64,90 | Todos |

Custo total: **R$ 943,10**. As despesas fixas com divisão não exata mostram a regra dos centavos. No Uber do carro 1, Matheus e Felipe pagam R$ 9,27 e Cibely R$ 9,26. Nos tacos, Matheus paga R$ 19,34 e Felipe e Daniel R$ 19,33.

## Objetivo extra: simulador de alternativas

O `SimuladorAlternativas` mantém todas as despesas essenciais e testa todas as combinações das opcionais (até 10, ou seja, até 1.024 combinações, cada uma representada por uma máscara de bits). Ele descarta as combinações em que alguém passa do orçamento e fica com a de maior soma de prioridades. Se só as essenciais já estouram o orçamento de alguém, informa que não há solução e mostra o excesso. O planejamento original não é alterado.

| Caso | Classificação | Resultado |
|---|---|---|
| Referência (seção 7) | Transporte e almoço essenciais; atividade opcional (prioridade 3); sobremesa opcional (prioridade 1) | Retira a sobremesa: Ana e Carla R$ 65,00, Bruno R$ 50,00, total R$ 180,00 |
| Referência sem solução | Mesmo caso com orçamento de Ana = R$ 40,00 | Não há solução: as essenciais de Ana custam R$ 50,00 |
| Cenário da equipe | Ubers, menu e refri ou suco essenciais; Aperol Spritz opcional (prioridade 2); tacos opcional (prioridade 1) | Retira o Aperol Spritz: total cai de R$ 943,10 para R$ 817,10; Cibely R$ 149,24 e José Airton R$ 155,68 ficam dentro do orçamento |
| Equipe sem solução | Mesmo cenário com orçamento de Daniel = R$ 150,00 | Não há solução: as essenciais de Daniel custam R$ 155,68 |

Para reproduzir pela interface: carregue o exemplo ou o cenário da equipe (as classificações já vêm prontas), abra a página **Simulador** e clique em **Simular alternativas**. Depois, altere o orçamento indicado na página Participantes e simule de novo.

## Modelagem

![Diagrama de classes](docs/diagrama-de-classes.png)

As classes estão agrupadas pelos pacotes do projeto (`modelo`, `controle`, `visao` e `persistencia`), o que mostra a organização MVC. A justificativa de cada relação e as operações principais estão em [docs/uml.md](docs/uml.md).

## Uso de inteligência artificial

Conforme permitido pelo enunciado, a equipe usou o Claude (Anthropic) para gerar código-fonte, testes e documentação a partir das especificações da equipe. A equipe conduziu o projeto, definiu o cenário e os requisitos de uso, revisou o código e executou e validou os resultados. O detalhamento está no relatório técnico.
