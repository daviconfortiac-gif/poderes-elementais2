# Poderes Elementais (Fabric, Minecraft Java 1.21.1)

5 bastoes: Fogo, Agua, Terra, Ar e Raio (aba Ferramentas do criativo), 5 poderes cada.

## Como usar
- Segurar botao direito: carrega (a mao real levanta, anel gira em volta dela). 1s = nivel 2, 2s = nivel 3.
- Soltar: lanca o poder. Agachar + botao direito: troca de poder.

## Compilar
1. Instale o JDK 21 e o IntelliJ IDEA (ou use o Gradle 8.8+).
2. Abra esta pasta no IntelliJ (importa como projeto Gradle) e rode a tarefa `build`.
   Pela linha de comando: `gradle build` (ou `./gradlew build` se criar o wrapper com `gradle wrapper`).
3. O mod fica em `build/libs/poderes-elementais-1.0.0.jar`. Coloque em `mods/` junto do
   Fabric Loader (0.16+) e do Fabric API para 1.21.1.
Se a versao do Fabric API nao for encontrada, ajuste `fabric_version` em `gradle.properties`
(ver https://fabricmc.net/develop).
