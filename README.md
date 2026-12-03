# ⚓ Batalha Naval — Comando Atlântico

**Encontre. Ataque. Afunde.**

Jogo de batalha naval para desktop, desenvolvido em Java e Java Swing. Escolha entre uma campanha solo e um duelo contra o computador, prepare sua estratégia e comande uma frota em uma interface inspirada em sistemas navais táticos.

> **Versão:** 1.0
> **Java para jogar:** Java 8 ou superior  
> **JDK para compilar:** JDK 25 ou superior

## 📚 Sumário

- [🎮 Sobre o jogo](#-sobre-o-jogo)
- [📁 Estrutura do projeto](#-estrutura-do-projeto)
- [🛠️ Tecnologias](#️-tecnologias)
- [🧭 Modos de jogo](#-modos-de-jogo)
- [🚢 Frota](#-frota)
- [📊 Níveis](#-níveis)
- [⭐ Pontuação e dicas](#-pontuação-e-dicas)
- [🔊 Interface e recursos](#-interface-e-recursos)
- [☕ Requisitos](#-requisitos)
- [▶️ Como executar](#-como-executar)
- [🧱 Como compilar](#-como-compilar)

## 🎮 Sobre o jogo

O objetivo é localizar e afundar todas as embarcações inimigas. Cada tiro corresponde a uma coordenada do tabuleiro e pode atingir água, acertar uma parte de um navio ou afundar uma embarcação. A munição disponível, o tamanho do tabuleiro e a composição das frotas variam conforme o nível.

O jogo oferece duas formas de comandar sua operação:

- **Campanha solo:** encontre uma frota inimiga posicionada aleatoriamente antes que seus disparos terminem.
- **Duelo tático:** posicione sua frota e enfrente o computador em turnos alternados.

## 🖼️ Capturas de tela

As imagens abaixo apresentam a tela inicial, uma partida da campanha solo e um duelo contra o robô, com exemplos dos modos de jogo e dos elementos da interface.

### Tela inicial

![Tela inicial do Batalha Naval](prints/tela-menu.png)

### Partida em andamento

![Tela de jogo do Batalha Naval](prints/tela-jogo.png)

### Duelo contra o robô

![Duelo contra o robô no Batalha Naval](prints/tela-jogo-robo.png)

## 📁 Estrutura do projeto

```text
batalha-naval/
├── BatalhaNaval.jar
├── COMPILAR.bat
├── INICIAR.bat
├── INICIAR.sh
├── bin/                 # Arquivos gerados pela compilação
├── resources/
│   └── fonts/
├── prints/              # Capturas de tela do jogo
├── src/
│   └── batalhanaval/
└── README.md
```

### 📦 Para que servem os arquivos?

| Arquivo ou pasta | Função |
|---|---|
| `BatalhaNaval.jar` | Aplicativo compilado. É o arquivo necessário para iniciar o jogo com Java instalado. |
| `INICIAR.bat` | Atalho de inicialização para Windows; executa o JAR usando o Java configurado no sistema. |
| `INICIAR.sh` | Atalho de inicialização para Linux; executa o mesmo JAR. |
| `COMPILAR.bat` | Script de desenvolvimento para Windows; recompila o código-fonte e recria o JAR. |
| `bin/` | Saída temporária da compilação, com arquivos `.class` e recursos copiados. Pode ser apagada; será recriada ao compilar. |
| `src/` | Código-fonte Java do jogo. |
| `resources/` | Recursos usados pelo projeto, incluindo as fontes da interface. |
| `prints/` | Capturas de tela da tela inicial, campanha e duelo contra o robô. |

Os arquivos `.bat` e `.sh` são atalhos convenientes, não são necessários para o funcionamento do jogo. Também é possível iniciar o JAR diretamente com `java -jar BatalhaNaval.jar`. Para apenas jogar, não é necessário executar `COMPILAR.bat`.

**Sim, você pode excluir a pasta `bin`.** Ela contém arquivos gerados, não o código-fonte nem o JAR distribuído. O script de compilação recria essa pasta automaticamente.

## 🛠️ Tecnologias

- **Java:** linguagem e plataforma da aplicação.
- **Java Swing:** janelas, componentes e interação com o jogador.
- **Java 2D:** desenho de painéis, ícones e efeitos visuais.
- **Java Sound API:** reprodução da trilha e dos efeitos sonoros.
- **Aldrich e Rajdhani:** fontes incluídas nos recursos do projeto e incorporadas ao pacote executável.

## 🧭 Modos de jogo

Ao iniciar uma partida, informe o nome do jogador. Ele aparece na interface e no resultado do duelo.

### 🎯 Campanha solo

- A frota inimiga é posicionada aleatoriamente no início de cada partida.
- Escolha coordenadas no tabuleiro para realizar disparos.
- Acertos revelam o progresso contra uma embarcação; ao atingir todas as suas partes, ela é marcada como afundada.
- Disparos repetidos em uma coordenada já utilizada não consomem munição.
- A vitória exige afundar toda a frota dentro do limite de tiros do nível.
- Se a munição acabar antes disso, a partida termina em derrota.
- A pontuação e o tempo da partida são registrados para o nível correspondente.

### ⚔️ Duelo tático — contra o computador

- Antes do primeiro turno, posicione sua frota no tabuleiro.
- Escolha a orientação horizontal ou vertical para cada embarcação.
- Se preferir, use o posicionamento automático para gerar uma configuração válida.
- Os disparos acontecem em turnos alternados: primeiro o jogador, depois o computador.
- O computador considera os resultados dos próprios disparos para investigar casas próximas após encontrar uma embarcação.
- Não há limite de tiros no duelo; os turnos continuam até um dos lados afundar toda a frota adversária.
- Vence quem afundar primeiro toda a frota adversária.
- Os recordes do duelo são armazenados separadamente dos recordes da campanha.

#### 🧩 Preparação da frota

Durante o posicionamento manual:

1. Selecione a primeira casa da embarcação no tabuleiro.
2. Use **Girar** ou pressione **R** para alternar entre as orientações horizontal e vertical.
3. Use **Limpar** para recomeçar o posicionamento.
4. Use **Automático** para distribuir a frota automaticamente.
5. Selecione **Iniciar duelo** quando todos os navios estiverem posicionados.

A prévia no tabuleiro indica se a posição escolhida é válida. Use **Voltar** ou pressione **Esc** para cancelar a preparação e retornar ao menu.

## 🚢 Frota

Cada embarcação ocupa um número fixo de casas:

| Embarcação | Casas ocupadas |
|---|---:|
| Submarino | 1 |
| Destroier | 2 |
| Cruzador | 3 |
| Encouraçado | 4 |
| Porta-aviões | 5 |

## 📊 Níveis

| Nível | Tabuleiro | Tiros na campanha | Submarinos | Destroieres | Cruzadores | Encouraçados | Porta-aviões | Total de navios |
|---|:---:|---:|---:|---:|---:|---:|---:|---:|
| Fácil | 6 × 6 | 30 | 4 | 2 | 1 | 1 | 1 | 9 |
| Intermediário | 7 × 7 | 35 | 4 | 3 | 1 | 1 | 1 | 10 |
| Difícil | 8 × 8 | 40 | 6 | 2 | 2 | 2 | 1 | 13 |

As quantidades de embarcações definem as frotas dos dois modos. Na campanha, o posicionamento é automático; no duelo, o jogador pode posicionar sua frota manualmente ou escolher a distribuição automática.

## ⭐ Pontuação e dicas

A pontuação considera o desempenho durante a partida:

| Ação | Pontuação |
|---|---:|
| Acertar uma parte de embarcação | +10 pontos |
| Afundar uma embarcação | bônus adicional de +5 pontos por casa da embarcação |
| Acertos consecutivos | bônus progressivo de +2 por acerto, limitado a +10 |
| Disparar na água | penalidade de até −2 pontos |
| Usar uma dica | −15 pontos |
| Vencer a campanha | +10 pontos por tiro restante |
| Vencer o duelo | +100 pontos, mais +5 por casa da própria frota intacta |

O recurso **Dica** pode ser usado até três vezes por partida. Cada dica revela uma coordenada ocupada por uma embarcação e custa 15 pontos. É necessário ter pontos suficientes para utilizá-la.

## 🔊 Interface e recursos

- Interface temática com identidade visual naval e elementos gráficos próprios.
- Animações de disparo, impacto na água, acerto e afundamento.
- Efeitos sonoros para disparos, água, acertos, explosões, dicas e resultados.
- Trilha sonora ambiente e controle para ativar ou silenciar o áudio.
- Indicadores de munição, pontuação, tempo, frota restante e estado da partida.
- Barra de munição que muda de cor conforme os disparos disponíveis diminuem.
- Telas de resultado para vitória e derrota.
- Recordes independentes por nível e modo de jogo.
- Fontes Aldrich e Rajdhani incluídas no pacote do jogo.

### 🏆 Recordes

O jogo salva a melhor pontuação e o tempo correspondente para cada nível, separadamente na campanha e no duelo. A maior pontuação define o recorde; em caso de empate, prevalece o menor tempo.

Os dados são armazenados na pasta pessoal do usuário no arquivo:

```text
.batalhanaval_recordes.txt
```

## ☕ Requisitos

Para **jogar**, instale **Java 8 ou superior**. Não é necessário ter o JDK para executar o arquivo JAR.

Para **compilar** a partir do código-fonte, instale **JDK 25 ou superior**. A compilação usa `--release 8`, gerando bytecode compatível com Java 8 e evitando dependências de APIs mais recentes.

## ▶️ Como executar

Extraia o projeto para uma pasta antes de iniciar. Não abra o arquivo JAR diretamente de dentro de um ZIP.

### 🪟 Windows

1. Instale Java 8 ou superior.
2. Execute `INICIAR.bat` na pasta do projeto.

Se preferir, abra um terminal nessa pasta e execute:

```shell
java -jar BatalhaNaval.jar
```

### 🐧 Linux

Com Java 8 ou superior instalado, abra um terminal na pasta do projeto e execute:

```shell
chmod +x INICIAR.sh
./INICIAR.sh
```

Também é possível iniciar diretamente com:

```shell
java -jar BatalhaNaval.jar
```

## 🧱 Como compilar

É necessário ter JDK 25 ou superior instalado e disponível no `PATH`.

### 🪟 Windows

Execute o script abaixo na pasta do projeto:

```text
COMPILAR.bat
```

O script compila os arquivos-fonte, copia as fontes da interface e atualiza `BatalhaNaval.jar`.

### 🐧 Linux

Execute os comandos abaixo na raiz do projeto:

```shell
rm -rf bin
mkdir -p bin
javac -Xlint:-options --release 8 -encoding UTF-8 -d bin src/batalhanaval/*.java
mkdir -p bin/fonts
cp -R resources/fonts/. bin/fonts/
jar cfe BatalhaNaval.jar batalhanaval.Main -C bin .
```

---

**BATALHA NAVAL — COMANDO ATLÂNTICO**  
*Encontre. Ataque. Afunde.*

👨‍💻 Desenvolvido por **[devhenrico](https://github.com/devhenrico)**.
