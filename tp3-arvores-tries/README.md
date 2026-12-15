# TP3 - Simulador de frete por CEP com Trie

Trabalho de Algoritmos e Classificação de Dados. Dupla: Tiago Saraçol e João
Colomby. Professor: Carlos Michael Betemps.

## Problema

O programa estima frete e prazo de entrega a partir do CEP de destino e do
peso de uma encomenda. Uma faixa de CEP pode ter uma regra geral e outras mais
específicas. A Trie organiza os prefixos dos CEPs e permite encontrar a regra
compatível mais específica sem percorrer todas as regras cadastradas. Esse
mecanismo pode ser usado em diferentes sistemas que precisam cotar entregas.

## Funcionalidades

1. Carregar regras de entrega de um arquivo CSV.
2. Receber CEP de oito dígitos, com ou sem hífen, e peso positivo em kg.
3. Escolher a regra do prefixo de CEP mais específico.
4. Calcular `valor base + valor por kg × peso`, arredondado para centavos.
5. Mostrar a regra aplicada, o frete estimado e o prazo.
6. Informar quando não existir regra para o CEP.
7. Mostrar os prefixos e as regras cadastradas na Trie.

O [projeto da solução](docs/projeto.md) descreve as classes, a Trie e os casos
de teste.

## Como executar

Na pasta `trabalhos/tp3-arvores-tries`, com Java 21 instalado:

```bash
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out acd.tp3.aplicacao.MenuFrete
```

Para carregar outro arquivo de regras:

```bash
java -cp out acd.tp3.aplicacao.MenuFrete caminho/para/regras.csv
```

O CSV usa as colunas `prefixo,zona,valor_base,valor_por_kg,prazo_dias`, com
ponto nos valores decimais. No menu, o peso pode ser digitado com vírgula ou ponto. A pasta de trabalho deve ser a do TP3 para que o arquivo padrão seja
encontrado.

No menu, a opção `2` mostra a Trie carregada do CSV. A opção `1` informa a regra aplicada, o frete e o prazo para o CEP e o peso informados.

## Testes

```bash
javac -cp out -d out $(find src/test/java -name '*.java')
java -cp out acd.tp3.frete.TestesTrieCep
java -cp out acd.tp3.frete.TestesLeitorECotacao
java -cp out acd.tp3.aplicacao.TestesMenuFrete
```
