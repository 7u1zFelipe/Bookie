# Bookie

Uma estante de livros cor-de-rosa para Android.

- **Busca com capa:** digite o nome do livro e ele aparece com capa, autoria e ano.
- **Notas:** de meio a cinco corações.
- **Comentários:** quantos quiser por livro, com data.
- **Estante:** separe em Quero ler, Lendo e Lido.
- **Atualizações:** o app avisa quando há versão nova e instala por cima, sem perder os livros.

Os livros ficam salvos só no aparelho. A busca usa a loja de livros da Apple (Brasil) e o Open Library, sem chave.

## Instalar

Baixe o `.apk` da [versão mais recente](https://github.com/7u1zFelipe/Bookie/releases/latest) no celular (Android 8 ou mais novo) e abra o arquivo.

## Publicar uma atualização

Basta enviar para a `main`:

```
git add .
git commit -m "Descreva a novidade"
git push
```

O GitHub testa, compila, assina e publica a próxima versão (1.0.0, 1.0.1, ...). As mensagens dos commits aparecem como novidades no app.

- Para escolher o número, rode **Publicar versão** na aba Actions e informe, por exemplo, `1.1.0`.
- Para enviar sem publicar, coloque `[skip release]` na mensagem do commit. Mudanças só em arquivos `.md` também não publicam.

## Compilar no computador

Precisa do JDK 17 e do Android SDK 36.

```
./gradlew testDebugUnitTest assembleRelease
```

A assinatura usa `keystore/bookie-release.jks` e `keystore.properties`, que não vão para o GitHub. **Guarde uma cópia dos dois:** sem essa chave, o Android recusa atualizações por cima do app instalado.
