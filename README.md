# DevStore — Sistema de Gestão de Estoque e Vendas

Projeto integrador da disciplina **Programação Orientada a Objetos I** (N2).

- **Aluno(a): Carlos Fernando De Almeida silva

Se os acentos aparecerem estranhos no terminal do Windows, rode `chcp 65001` antes.

### Pela IDE (Eclipse / IntelliJ / NetBeans / VS Code)

Importe a pasta `src` como pasta de código-fonte, defina a codificação do projeto 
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
7 | Exceções checadas personalizadas + `try-catch` no menu | `exception`, `PrincipalDevStore` | ✅ |
| 08 | Gravação/leitura com `BufferedWriter`/`BufferedReader` e try-with-resources | `PersistenciaArquivo` | ✅ |
| 09 | Integração final e README | todo o projeto | ✅ |

## Regras de negócio

- **Eletrônico:** preço final = preço base + 15% de imposto + 1% do preço base por mês de garantia acima de 12 meses (garantia de 0 a 60 meses; voltagem 110V, 220V ou BIVOLT).
- **Vestuário:** preço final = preço base − desconto promocional (0% a 70%). Aceita cupom, que soma ao desconto atual, limitado a 70%.
- Não é permitido: código repetido ou ≤ 0, preço ≤ 0, quantidade negativa, vender mais do que há em estoque.
