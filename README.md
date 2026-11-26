# MOTOR GENÉRICO DE JOGOS DE TABULEIRO (BOARD GAME ENGINE)

> **Disciplina:** Linguagem de Programação Orientada a Objetos (LPOO) — 2026.2  
> **Professor:** Leandro Honorato de Souza Silva  
> **Autor:** Filipe Lucca Alacoque Vaz  
> **Linguagem:** Java (JDK 17+)

---

## 1. DESCRIÇÃO DO PROJETO

Este projeto consiste em uma **Engine Genérica e Extensível para Jogos de Tabuleiro** baseados em turnos, desenvolvida em Java.

O grande objetivo da arquitetura é **desacoplar totalmente as regras do jogo do código-fonte**: novos jogos de tabuleiro podem ser adicionados ao sistema sem alterar nenhuma linha de código Java, bastando criar um arquivo de configuração `.json` na pasta de jogos.

O motor suporta:
- **Jogos de Colocação:** onde peças são inseridas no tabuleiro a cada turno (como *Jogo da Velha*, *Connect Four* e *Gomoku*).
- **Jogos de Movimentação e Captura:** com montagem inicial de peças no tabuleiro e deslocamento tático (como *Damas* e jogos de travessia).

---

## 2. PILARES DE LPOO NO PROJETO

1. **Abstração:** Interfaces coesas como `PlacementRule`, `MovementRule`, `CaptureRule`, `WinCondition` e `DrawCondition` definem os contratos das mecânicas, isolando o núcleo da engine (`Game`) dos detalhes concretos de cada jogo.
2. **Encapsulamento:** A matriz de células em `Board` é estritamente privada (`private final Piece[][] cells`). O acesso ao estado é protegido por métodos que validam limites e ocupação (`place()`, `remove()`, `movePiece()`, `isEmpty()`). Classes de valor como `Position` e `Move` são imutáveis.
3. **Polimorfismo:** A classe `Game` executa chamadas polimórficas (ex: `winCondition.hasWinner(...)`, `placementRule.resolve(...)`, `movementRule.validate(...)`). A máquina virtual Java decide em tempo de execução qual regra executar sem a necessidade de estruturas de decisão `switch` ou cadeias de `if/else`.
4. **Herança:** Utilizada na hierarquia de tratamento de erros (`RuntimeException` $\rightarrow$ `GameException` $\rightarrow$ exceções específicas de domínio), permitindo captura centralizada na interface com o usuário. Para as regras do jogo, priorizou-se **composição sobre herança**.

---

## 3. PRINCÍPIOS SOLID

- **S — Single Responsibility Principle (Responsabilidade Única):** Cada classe possui um único propósito bem delimitado:
  - `Board`: gerencia exclusivamente o estado da grade matricial e a presença das peças.
  - `TurnManager`: controla a alternância circular de turnos e o jogador ativo.
  - `GameLoader`: realiza a leitura sintática e estrutural dos arquivos JSON.
  - `GameFactory`: orquestra a montagem das instâncias e injeção de dependências.
  - `ConsoleUI`: gerencia a interação via teclado e a renderização no terminal.
- **O — Open/Closed Principle (Aberto para Extensão, Fechado para Modificação):** A engine utiliza o padrão **Strategy**. Para criar uma nova mecânica de vitória ou movimento, basta implementar a interface correspondente e registrá-la na `RuleFactory`. A classe `Game` permanece inalterada.
- **L — Liskov Substitution Principle (Substituição de Liskov):** Qualquer implementação concreta cumpre fielmente o contrato de sua interface. Por exemplo, `AlignmentWinCondition`, `ReachPositionWinCondition` e `EliminationWinCondition` podem ser substituídas entre si sem quebrar o fluxo do motor.
- **I — Interface Segregation Principle (Segregação de Interface):** Em vez de uma interface monolítica `GameRule`, as responsabilidades foram divididas em contratos pequenos e específicos: `PlacementRule`, `MovementRule`, `CaptureRule`, `WinCondition` e `DrawCondition`.
- **D — Dependency Inversion Principle (Inversão de Dependência):** A classe central `Game` depende exclusivamente de abstrações (interfaces), nunca de implementações concretas (como `DiagonalMovementRule` ou `FullBoardDrawCondition`). A criação dos objetos concretos é delegada às fábricas (`RuleFactory` e `GameFactory`).

---

## 4. TECNOLOGIAS E DEPENDÊNCIAS

- **Java JDK:** Versão 17 ou superior.
- **Google Gson (2.10+):** Biblioteca para leitura e parse dos arquivos `.json` de configuração (localizada em `lib/gson-2.10.1.jar`).
- **Terminal com suporte a ANSI:** Para renderização colorida dos símbolos dos jogadores no console.

---

## 5. ESTRUTURA DO PROJETO

```text
PROJETO/
├── .vscode/                    # Configurações do VS CODE 
│   └── settings.json
├── games/                      # Arquivos JSON com a configuração de cada jogo
│   ├── Connect_four.json
│   ├── Damas.json
│   ├── Gomoku.json
│   ├── Jogo_da_velha.json
│   └── Travessia_ortogonal.json
├── lib/                        # Bibliotecas externas
│   └── gson-2.10.1.jar
├── src/                        # Código-fonte Java
│   ├── config/                 # Leitura, validação de JSON e fábricas
│   │   ├── GameConfig.java
│   │   ├── GameFactory.java
│   │   ├── GameLoader.java
│   │   ├── InitialPieceConfig.java
│   │   ├── RuleConfig.java
│   │   └── RuleFactory.java
│   ├── engine/                 # Núcleo da engine, tabuleiro e partidas
│   │   ├── Board.java
│   │   ├── Game.java
│   │   ├── GameState.java
│   │   ├── GameStatus.java
│   │   ├── Move.java
│   │   ├── Piece.java
│   │   ├── Player.java
│   │   ├── Position.java
│   │   └── TurnManager.java
│   ├── exceptions/             # Exceções personalizadas de domínio
│   │   ├── GameException.java
│   │   ├── InvalidConfigurationException.java
│   │   ├── InvalidMoveException.java
│   │   ├── InvalidPositionException.java
│   │   └── OccupiedPositionException.java
│   ├── main/                   # Ponto de entrada da aplicação
│   │   └── Main.java
│   ├── rules/                  # Mecânicas específicas (Strategy)
│   │   ├── capture/            # Regras de captura
│   │   │   ├── CaptureRule.java
│   │   │   ├── JumpCaptureRule.java
│   │   │   └── NoCaptureRule.java
│   │   ├── conditions/         # Condições de vitória e empate
│   │   │   ├── AlignmentWinCondition.java
│   │   │   ├── DrawCondition.java
│   │   │   ├── EliminationWinCondition.java
│   │   │   ├── FullBoardDrawCondition.java
│   │   │   ├── NoDrawCondition.java
│   │   │   ├── ReachPositionWinCondition.java
│   │   │   └── WinCondition.java
│   │   ├── movement/           # Regras de deslocamento
│   │   │   ├── DiagonalMovementRule.java
│   │   │   ├── MovementRule.java
│   │   │   └── OrthogonalMovementRule.java
│   │   └── placement/          # Regras de colocação
│   │       ├── FreePlacementRule.java
│   │       ├── GravityPlacementRule.java
│   │       └── PlacementRule.java
│   └── ui/                     # Interface via terminal
│       └── ConsoleUI.java
└── README.md
```

---

## 6. REGRAS IMPLEMENTADAS

### Regras de Colocação (`placement`)
* **`"EMPTY_POSITION"`**: Permite colocar a peça em qualquer casa vazia válida do tabuleiro (`FreePlacementRule`).
* **`"GRAVITY"`**: O jogador escolhe a coluna, e a peça cai verticalmente até a casa vazia mais baixa disponível (`GravityPlacementRule`).

### Regras de Movimento (`movement`)
* **`"DIAGONAL"`**: Deslocamento exclusivamente pelas diagonais, com validação de caminho livre (`DiagonalMovementRule`). Requer o parâmetro `"maxDistance"`.
* **`"ORTHOGONAL"`**: Deslocamento em linhas retas (horizontal ou vertical), com checagem de obstáculos intermediários (`OrthogonalMovementRule`). Requer o parâmetro `"maxDistance"`.

### Regras de Captura (`capture`)
* **`"JUMP"`**: Salto diagonal de 2 casas sobre uma peça adversária, aterrissando em uma casa vazia posterior e removendo a peça pulada (`JumpCaptureRule`).
* **`"NONE"`**: Jogo sem captura (`NoCaptureRule`).

### Condições de Vitória (`winCondition`)
* **`"ALIGNMENT"`**: Vence o primeiro jogador que alinhar $N$ peças consecutivas em qualquer direção (horizontal, vertical ou diagonal). Requer o parâmetro `"quantity"`.
* **`"ELIMINATION"`**: Vence o jogador quando todas as peças dos adversários forem removidas do tabuleiro (`EliminationWinCondition`).
* **`"REACH_POSITION"`**: Vence o jogador que alcançar a linha extrema oposta ao seu lado inicial no tabuleiro (`ReachPositionWinCondition`).

### Condições de Empate (`drawCondition`)
* **`"FULL_BOARD"`**: Declara empate se todas as casas do tabuleiro forem preenchidas sem que haja um vencedor (`FullBoardDrawCondition`).
* **`"NONE"`**: Jogo sem condição de empate (`NoDrawCondition`).

---

## 7. TRATAMENTO DE ERROS E RESILIÊNCIA

* **Validação de JSON na Inicialização:** Se um arquivo JSON contiver sintaxe inválida, campos ausentes ou regras desconhecidas, a engine descarta com segurança apenas o arquivo defeituoso, exibindo uma mensagem explicativa no terminal e permitindo que todos os demais jogos válidos rodem normalmente.
* **Validação de Jogadas em Tempo de Execução:** Entradas fora dos limites, caracteres não numéricos ou movimentos ilegais são interceptados por exceções customizadas (`GameException`). A interface exibe a mensagem de erro amigável e solicita uma nova jogada sem interromper o loop da partida.

---

## 8. JOGOS INCLUÍDOS

A engine já acompanha 5 jogos configurados na pasta `games/`:

| Jogo | Categoria | Dimensões | Colocação / Movimento | Vitória | Empate |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **Jogo da Velha** | Colocação | 3x3 | Posição Livre (`EMPTY_POSITION`) | Alinhamento de 3 | Tabuleiro Cheio |
| **Connect Four** | Colocação | 6x7 | Gravidade por Coluna (`GRAVITY`) | Alinhamento de 4 | Tabuleiro Cheio |
| **Gomoku** | Colocação | 10x10 | Posição Livre (`EMPTY_POSITION`) | Alinhamento de 5 | Tabuleiro Cheio |
| **Damas** | Movimento / Captura | 8x8 | Movimento Diagonal (`DIAGONAL`) | Eliminação Total | Sem empate |
| **Travessia Ortogonal** | Movimento | 5x3 | Movimento Ortogonal (`ORTHOGONAL`) | Chegar ao Lado Oposto | Sem empate |

---

## 9. COMO COMPILAR E EXECUTAR

### Pré-requisitos
* Java JDK 17 ou superior instalado.
* Terminal aberto na pasta raiz do projeto.

### Execução no VS Code
1. Abra a pasta do projeto no VS Code.
2. Certifique-se de que o arquivo `lib/gson-2.10.1.jar` está listado nas dependências (em **Java Projects → Referenced Libraries**).
3. Abra o arquivo `src/main/Main.java` e clique no botão **Run**.

### Execução via Terminal

#### 1. Compilação:
**Windows (PowerShell / CMD):**
```bash
javac -cp "lib/*;src" -d bin src/engine/*.java src/exceptions/*.java src/rules/placement/*.java src/rules/movement/*.java src/rules/capture/*.java src/rules/conditions/*.java src/config/*.java src/ui/*.java src/main/Main.java
```

**Linux / macOS:**
```bash
javac -cp "lib/*:src" -d bin $(find src -name "*.java")
```

#### 2. Execução:
**Windows (PowerShell / CMD):**
```bash
java -cp "bin;lib/*" main.Main
```

**Linux / macOS:**
```bash
java -cp "bin:lib/*" main.Main
```

---

## 10. COMO ADICIONAR UM NOVO JOGO

Basta criar um novo arquivo `.json` dentro do diretório `games/`. Na próxima inicialização, o motor carregará o jogo automaticamente no menu.

### Exemplo 1: Jogo de Colocação (`games/Jogo_da_velha_4x4.json`)
```json
{
  "game": "Jogo da Velha 4x4",
  "board": { "rows": 4, "columns": 4 },
  "players": { "count": 2, "symbols": ["X", "O"] },
  "rules": {
    "placement": { "type": "EMPTY_POSITION" },
    "capture": { "type": "NONE"},
    "winCondition": { "type": "ALIGNMENT", "quantity": 4 },
    "drawCondition": { "type": "FULL_BOARD" }
  }
}
```

### Exemplo 2: Jogo com Movimento e Peças Iniciais (`games/Damas_4x4.json`)
```json
{
  "game": "Damas 4x4",
  "board": { "rows": 4, "columns": 4 },
  "players": { "count": 2, "symbols": ["X", "O"] },
  "rules": {
    "movement": { "type": "DIAGONAL", "maxDistance": 1 },
    "capture": { "type": "JUMP" },
    "winCondition": { "type": "ELIMINATION" },
    "drawCondition": { "type": "NONE" }
  }
  "initialSetup": [
    { "player": 0, "row": 0, "column": 1 },
    { "player": 0, "row": 0, "column": 3 },
    { "player": 1, "row": 3, "column": 0 },
    { "player": 1, "row": 3, "column": 2 }
  ]
}
```

---

## 11. LIMITAÇÕES E POSSÍVEIS MELHORIAS

* **Múltiplas regras de movimento simultâneas:** Atualmente cada jogo admite uma única regra ativa de deslocamento. Uma expansão futura poderá permitir composição de regras (como movimentar-se na diagonal ou na ortogonal na mesma partida).
* **Detecção de empate por ausência de jogadas (*stalemate*):** Em jogos de movimentação, o término ocorre por eliminação ou meta alcançada. A detecção de afogamento (jogador sem nenhuma jogada legal possível) é uma melhoria prevista.
* **Promoção de peças:** No jogo de Damas tradicional, peças que atingem a última linha são coroadas como damas. Atualmente, a engine mantém peças homogêneas do início ao fim.
* **Variantes de captura:** A regra de captura por salto atual é restrita a 2 casas na diagonal. Como trabalho futuro, podem ser adicionadas capturas ortogonais (estilo Resta-Um / Damas Turco) ou captura por substituição (estilo Xadrez).
* **Flexibilidade na travessia:** Atualmente, a condição de vitória por travessia (`ReachPositionWinCondition`) assume de forma fixa que o primeiro jogador deve alcançar a última linha do tabuleiro (`rows - 1`) e o segundo deve alcançar a primeira linha (`0`). Isso restringe jogos de travessia a fluxos exclusivamente verticais (topo-para-base e vice-versa).