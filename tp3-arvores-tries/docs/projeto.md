# Projeto da solução - Frete por CEP

## Domínio de problema

O problema é estimar frete e prazo de entrega a partir do CEP de destino e do
peso de uma encomenda. As regras associam prefixos de CEP a valores e prazos.
Uma regra ampla, como `9`, cobre muitos CEPs; outra, como `960`, cobre uma
parte menor. A aplicação aplica a regra compatível **mais específica**, sem
exigir uma linha para cada CEP possível.

## Requisitos implementados

1. Ler um CSV UTF-8 com prefixo, zona, valor base, valor por kg e prazo em dias.
2. Inserir cada prefixo válido em uma Trie de dígitos de `0` a `9`.
3. Aceitar CEP de oito dígitos, com ou sem hífen, e peso maior que zero.
4. Encontrar a regra do maior prefixo que coincide com o CEP.
5. Calcular o frete pela fórmula `base + adicionalPorKg × pesoKg` e arredondar
   o resultado para duas casas decimais.
6. Exibir regra, zona, valor e prazo; informar quando não houver regra.
7. Contar regras inseridas, repetidas e linhas inválidas do arquivo.
8. Exibir os prefixos e as regras cadastradas na Trie.

Se um prefixo aparecer duas vezes, a primeira regra fica ativa. O arquivo de
exemplo não contém duplicatas nem linhas inválidas. No menu, um CEP ou peso
inválido produz uma mensagem sem encerrar o programa.

## Uso da Trie

Cada aresta corresponde a um dígito. Um nó pode conter uma regra e ainda ter
filhos com regras mais específicas. Por exemplo, as regras `9`, `96` e `960`
compartilham o mesmo caminho inicial. Ao consultar `96012345`, as três
combinam, mas a última regra encontrada é `960`.

![Trie com prefixos de CEP](trie-cep.svg)

O método `TrieCep.buscarMaisEspecifica` percorre os oito dígitos do CEP. A
cada nó com regra, guarda essa regra como a melhor até então. Se faltar um
filho, para a busca e devolve a última regra encontrada. Sem regra em nenhum
nó visitado, não há cotação para aquele CEP.

Inserir um prefixo custa tempo proporcional ao seu comprimento, no máximo
oito dígitos. A consulta percorre no máximo oito nós. A Trie reserva até dez
referências por nó; essa simplicidade usa mais memória do que uma representação
mais compacta.

## Modelo da implementação

![Classes e relacionamentos](modelo-classes.svg)

| Classe | Papel |
| --- | --- |
| `MenuFrete` | Lê CEP e peso, mostra a cotação e controla o menu |
| `LeitorRegras` | Lê o CSV e insere as regras na Trie |
| `RegraFrete` | Guarda prefixo, zona, valores e prazo de uma regra |
| `TrieCep` | Mantém os nós e encontra a regra de maior prefixo |
| `CalculadoraFrete` | Valida o peso e aplica a fórmula à regra encontrada |
| `CotacaoFrete` | Reúne os dados devolvidos ao menu |

`MenuFrete` cria a `TrieCep`, pede a carga ao `LeitorRegras` e chama
`CalculadoraFrete` nas consultas. `LeitorRegras` cria objetos `RegraFrete`.
Cada nó da `TrieCep` pode guardar uma dessas regras. A calculadora devolve uma
`CotacaoFrete` quando existe regra compatível.

Na demonstração pelo menu, a opção `2` mostra a árvore de prefixos e resume
cada regra. A opção `1` mostra apenas a regra aplicada, o frete e o prazo.
Para `96012345`, a busca interna passa por `9`, `96` e `960` e usa a última
regra encontrada, `960`.

## Exemplo verificável

As regras de demonstração incluem:

| Prefixo | Base | Por kg | Prazo |
| --- | ---: | ---: | ---: |
| `9` | R$ 18,00 | R$ 4,00 | 7 dias |
| `96` | R$ 12,00 | R$ 3,00 | 4 dias |
| `960` | R$ 8,00 | R$ 2,50 | 2 dias |

Para `96012345` e 2 kg, a regra `960` vence por ser a mais específica. O
cálculo é `8,00 + 2,50 × 2 = R$ 13,00`, com prazo de 2 dias. Para `96300000`
e o mesmo peso, aplica-se `96`: `12,00 + 3,00 × 2 = R$ 18,00`. Um CEP como
`80000000` não encontra regra no arquivo de exemplo.

## Validação e limites

Os testes automatizados verificam escolha da regra mais específica, fallback
para regras gerais, CEP com hífen e zero inicial, ausência de cobertura,
duplicatas, linhas inválidas, cálculo com arredondamento, peso inválido e
saídas do menu.

O CSV é simples e não aceita vírgulas dentro do nome da zona. Os preços e
prazos são definidos no arquivo de regras.
