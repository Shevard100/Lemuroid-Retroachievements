# Lemuroid + RetroAchievements

Unofficial fork of [Lemuroid](https://github.com/Swordfish90/Lemuroid) (GPLv3) with
[RetroAchievements](https://retroachievements.org) support through
[rcheevos](https://github.com/RetroAchievements/rcheevos) (MIT).

## Usar

1. Baixe o APK (Actions → *RetroAchievements APK* → artefato) e instale. Ele convive com o Lemuroid oficial.
2. Configurações → RetroAchievements → Entrar.
3. Abra um jogo. Um aviso mostra o nome do jogo e o seu progresso.

A senha é enviada só para retroachievements.org no login. No aparelho fica apenas o token, fora do backup.

## Compilar

    ./retroachievements/build-libretrodroid.sh
    ./gradlew :lemuroid-app:assembleFreeDynamicDebug

A biblioteca que roda os cores (LibretroDroid) é baixada em um commit fixo e recebe o
`retroachievements/libretrodroid.patch`.

## Limitações

- **Hardcore:** o RetroAchievements só conta hardcore para emuladores aprovados, o que este não é.
  Espere desbloqueios softcore. A opção já bloqueia carregar estados e opções de core proibidas.
- Sem lista de conquistas, medidores de progresso ou indicadores de desafio dentro do jogo: só avisos.
- Desbloqueios sem internet são reenviados enquanto o jogo estiver aberto e se perdem ao fechar.
- Sem internet ao abrir o jogo, as conquistas ficam desligadas naquela sessão.
- Carregar um estado salvo zera o progresso parcial das conquistas.
- Sem suporte: DOS, 3DS e discos em CHD/PBP/CSO (use CUE/BIN ou ISO).
- O login é feito na interface de celular; a tela de configurações de TV não tem essa opção.
