# Bookie

Uma estante de livros cor-de-rosa para Android.

- **Busca com capa:** digite o nome do livro e ele aparece com capa, autoria e ano.
- **Notas:** de meio a cinco corações.
- **Comentários:** quantos quiser por livro, com data.
- **Estante:** separe em Quero ler, Lendo e Lido.
- **Por ano:** veja separados os livros lidos em 2026, 2025 e assim por diante.
- **Conta Google (opcional):** guarda a estante no Drive da própria pessoa e a traz de volta em outro celular.
- **Atualizações:** o app avisa quando há versão nova e instala por cima, sem perder os livros.

Sem login, os livros ficam salvos só no aparelho. Com login, vão também para uma pasta oculta do Drive que só o Bookie acessa. A busca usa a loja de livros da Apple (Brasil) e o Open Library, sem chave.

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

## Login com Google

O login depende de um projeto no [Google Cloud](https://console.cloud.google.com) com a API do Google Drive ativada, o escopo `drive.appdata` e um ID de cliente OAuth do tipo Android:

- Pacote: `com.luizfelipe.bookie`
- SHA-1: `24:9B:B1:2C:91:FC:74:51:BB:37:2F:00:67:DF:03:11:87:B5:E3:3C`

O Google reconhece o app por esses dois dados, então não há chave nem senha no código.

## Privacidade

Veja a [política de privacidade](PRIVACIDADE.md).
