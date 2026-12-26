# Glowbar 1.2.3 — avisos fantasma e pop-ups

## Avisos fantasma

A Glowbar dava sinal com qualquer notificação publicada por uma app privada.
Agora só dá sinal quando há algo novo. Deixam de contar:

- resumos de grupo, quando as notificações individuais já deram sinal, e os
  resumos criados pelo próprio Android;
- a mesma notificação publicada outra vez, com a mesma hora;
- atividade em segundo plano: sincronizar, enviar, transferir;
- notificações minimizadas, que ficam no sistema como estavam.

No glow geral, repetições e atividade em segundo plano também deixam de piscar.

No modo de acessibilidade, o teclado, os pop-ups e o painel de notificações já
não são confundidos com a app em primeiro plano. Uma mensagem de uma conversa
aberta deixa de criar aviso.

Na dúvida, a Glowbar continua a dar sinal. A decisão usa só metadados (hora,
tipo e contagens), nunca o título nem o texto.

## Conteúdo visível no pop-up

O Android mostra o pop-up antes de avisar a Glowbar, e mantém-no visível durante
um tempo mínimo mesmo depois de a notificação ser cancelada. Uma app não o
consegue impedir. Cada app privada tem agora o botão **Desligar pop-up**, que
abre as definições de notificações dessa app.

## Diagnóstico

"Avisos recebidos" mostra também o canal, ou seja, o tipo de notificação definido
pela app, para se perceber de onde vem um aviso inesperado.
