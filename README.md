# DevStore — Sistema de Gestão de Estoque e Vendas

Projeto integrador da disciplina **Programação Orientada a Objetos I** (N2).

- **Aluno(a):** _SEU NOME COMPLETO_
- **Matrícula:** _SUA MATRÍCULA_

## Como executar

Requisito: JDK 8 ou superior (testado no JDK 25).

### Pelo terminal (na pasta raiz do projeto)

Linux / macOS / Git Bash:

```bash
javac -encoding UTF-8 -d out src/br/com/devstore/*/*.java
java -cp out br.com.devstore.main.PrincipalDevStore
```

Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out br.com.devstore.main.PrincipalDevStore
```

Se os acentos aparecerem estranhos no terminal do Windows, rode `chcp 65001` antes.

### Pela IDE (Eclipse / IntelliJ / NetBeans / VS Code)

Importe a pasta `src` como pasta de código-fonte, defina a codificação do projeto como **UTF-8**
e execute a classe `br.com.devstore.main.PrincipalDevStore`.

Na primeira execução, o sistema carrega 6 produtos de exemplo. Os dados são salvos em
`dados/estoque_devstore.txt` (opção 12 ou ao sair) e lidos automaticamente na próxima execução.

## Estrutura de pacotes

```
src/br/com/devstore/
├── model/        Produto (abstrata), Eletronico, Vestuario
├── interfaces/   Vendavel, Promocional
├── service/      GerenciadorEstoque, GalpaoEstoque, OrdenadorEstoque
├── repository/   PersistenciaArquivo
├── exception/    CodigoInvalidoException, EstoqueEsgotadoException
└── main/         PrincipalDevStore (menu / método main)
```

## Progresso dos módulos

| Módulo | Requisito | Onde está | Status |
|---|---|---|---|
| 01 | Subclasse `Vestuario` e busca linear por código | `Vestuario`, `GerenciadorEstoque.buscarProdutoPorCodigo` | ✅ |
| 02 | Matriz 2D do galpão, `alocarProduto`, `exibirMapaGalpao` | `GalpaoEstoque` | ✅ |
| 03 | Bubble Sort (preço) e Selection Sort (nome), antes/depois | `OrdenadorEstoque` | ✅ |
| 04 | `calcularPrecoFinal()` sobrescrito, polimorfismo, `instanceof` e downcasting | `Eletronico`, `Vestuario`, opção 11 do menu | ✅ |
| 05 | `Produto` abstrata, interfaces `Vendavel` e `Promocional` | `model`, `interfaces` | ✅ |
| 06 | `ArrayList<Produto>`, remoção por código, `size()` | `GerenciadorEstoque` | ✅ |
| 07 | Exceções checadas personalizadas + `try-catch` no menu | `exception`, `PrincipalDevStore` | ✅ |
| 08 | Gravação/leitura com `BufferedWriter`/`BufferedReader` e try-with-resources | `PersistenciaArquivo` | ✅ |
| 09 | Integração final e README | todo o projeto | ✅ |

## Regras de negócio

- **Eletrônico:** preço final = preço base + 15% de imposto + 1% do preço base por mês de garantia acima de 12 meses (garantia de 0 a 60 meses; voltagem 110V, 220V ou BIVOLT).
- **Vestuário:** preço final = preço base − desconto promocional (0% a 70%). Aceita cupom, que soma ao desconto atual, limitado a 70%.
- Não é permitido: código repetido ou ≤ 0, preço ≤ 0, quantidade negativa, vender mais do que há em estoque.

## Telas de execução

_Adicione aqui prints do sistema rodando (menu, mapa do galpão, ordenação, relatório polimórfico)._
