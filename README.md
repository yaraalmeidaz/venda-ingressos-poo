# venda-ingressos-poo

## Sobre o Projeto

Sistema de venda de ingressos para eventos com interface grafica Swing. O projeto foi desenvolvido como atividade pratica da disciplina de Programacao Orientada a Objetos do IFSP Campus Araraquara. O sistema permite comprar ingressos por setor, persiste os dados em arquivo binario via serializacao Java e simula compras simultaneas com multithreading.

## Tecnologias

- Java 17
- IDE: NetBeans / VS Code com extensao Java
- Biblioteca grafica: javax.swing (inclusa no JDK)

## Estrutura de Pacotes

```
src/
└── venda_ingresso/
    ├── main/        - ponto de entrada, contem apenas o main()
    ├── entities/    - classe Ingresso (entidade de dominio, Serializable)
    ├── enums/       - SetorEnum com nome, valor e limite por setor
    ├── exceptions/  - excecoes customizadas do dominio
    ├── services/    - logica de negocio, persistencia e tarefa concorrente
    └── ui/          - interface grafica Swing, sem logica de negocio
```

## Como Executar

Compilando pelo terminal a partir da pasta raiz do projeto:

```bash
# compilar todos os arquivos
javac -cp src -d bin $(find src -name "*.java")

# executar a interface grafica
java -cp bin venda_ingresso.main.Principal

# ou para rodar via IDE (NetBeans/IntelliJ/Eclipse):
# importar a pasta como projeto Java e executar Principal.java
```

## Conceitos Aplicados

### Serializacao

Serializacao e o processo de converter um objeto Java em uma sequencia de bytes para gravar em arquivo. Para isso a classe precisa implementar `Serializable`. No projeto, `GerenciadorArquivo.serializar()` usa `ObjectOutputStream` para gravar a lista de ingressos em `ingressos.ser`, e `desserializar()` usa `ObjectInputStream` para carregar de volta. O campo `threadOrigem` em `Ingresso` e marcado como `transient`, o que significa que ele nao e incluido na serializacao - ao carregar o arquivo esse campo aparece como `null`.

### Multithreading

Multithreading permite que partes do programa executem em paralelo. No projeto, `CompradorRunnable` implementa `Runnable` e representa a tarefa de um comprador. O `Principal` cria cinco `Thread` com nomes distintos, chama `start()` para iniciar todas em paralelo e depois `join()` para esperar cada uma terminar antes de exibir o relatorio. Os metodos de `GerenciadorIngresso` sao `synchronized` para evitar race condition: sem isso, duas threads poderiam ler o mesmo contador e gerar codigos de ingresso duplicados. Ha tambem uma thread daemon que serializa automaticamente a cada 500ms e e encerrada com `interrupt()` apos todas as compras.

## Branches

| Branch | O que foi implementado |
|---|---|
| main | codigo inicial recebido (estado original com bugs) |
| feature/pacotes | reorganizacao de todos os arquivos nos pacotes corretos |
| feature/enums | SetorEnum com nome, valor e limite; substituicao dos if-else de preco |
| feature/excecoes | excecoes customizadas e correcao dos bugs identificados |
| feature/serializacao | GerenciadorArquivo com serializar, desserializar e exportarTxt |
| feature/threads | CompradorRunnable, synchronized no gerenciador e thread daemon |

## Autor

Nome: Yara Almeida
Turma: TSI
Disciplina: Programacao Orientada a Objetos - IFSP Campus Araraquara
Professor: Junior Fernandes Marques
