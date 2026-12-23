# AMIGO AI — protótipo Android

Aplicativo Android inicial com seleção de avatar/idioma, câmera frontal, reconhecimento de fala em português, tradução local pelo ML Kit e leitura da tradução com TextToSpeech.

## Recursos desta versão
- Seleção de Lucas, Alex, Fernanda e Patrícia (seleção visual; os avatares ainda não são modelos humanos animados).
- Seleção de português brasileiro/europeu, mandarim, inglês canadense e britânico.
- Prévia da câmera frontal.
- Reconhecimento de fala em português brasileiro.
- Tradução de português para mandarim ou inglês usando modelo baixado no dispositivo.
- Leitura da tradução pela voz TTS disponível no Android.

## Limitações importantes
- A fala de entrada está configurada para português brasileiro.
- Português europeu usa o mesmo código de idioma de tradução do português brasileiro no ML Kit; a diferença de sotaque depende da voz TTS instalada.
- Inglês canadense/britânico seleciona uma localidade de voz, mas o aparelho pode oferecer outra voz ou não ter os dados instalados.
- Tradução inversa, conversa simultânea, avatar 3D/lip-sync, câmera virtual/overlay sobre OmeTV ou outros apps e gravação de tela não fazem parte desta versão.
- Reconhecimento de voz pode usar o serviço de reconhecimento configurado no Android e exigir internet.
- O usuário precisa autorizar câmera e microfone. A câmera só é iniciada após autorização.

## Abrir e compilar
Abra esta pasta no Android Studio com SDK Android 35 e JDK compatível com o Android Gradle Plugin. Sincronize o Gradle e gere o APK de debug para testar em um aparelho Android.

Este repositório ainda não contém um APK compilado nem um link público de instalação.
