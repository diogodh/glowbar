# Glowbar 1.2.2 — avisos perdidos e bateria

## Correções

- **Avisos privados perdidos.** No modo clássico, a última app aberta ficava
  guardada e nunca era atualizada depois de o aviso limpar. A notificação
  seguinte dessa app era suprimida sem criar aviso. O histórico passa a ser
  consultado de novo a cada notificação. Com o ecrã apagado ou bloqueado, o
  aviso é sempre criado.
- **"Testar"** volta a mostrar o flash, mesmo com a barra escondida enquanto as
  definições estão abertas.
- **Esconder/Mostrar**: esconder nas definições e esconder pela notificação são
  agora estados independentes. O texto da notificação fica sempre certo e sair
  das definições já não anula um "Esconder".
- **Progresso preso**: limpa quando a app troca a notificação de progresso por
  uma normal ("Concluído") sem passar pelos 100%.
- **Acordar o ecrã com duração curta**: se foi a Glowbar a acordar o ecrã, a
  contagem só começa quando desbloqueias ou voltas a ligar o ecrã.
- **Flash preso** quando as animações do Android estão desativadas.

## Bateria

- Animação a ~30 fps, em vez da taxa do ecrã (até 120 Hz).
- O anel é desenhado numa vista com o tamanho dele, em vez da largura toda do
  ecrã. A janela, a posição e a deteção do cutout não mudaram.
- O modo Flow não anima quando o indicador de bateria impõe uma cor fixa.
- A sondagem da app em primeiro plano para com o ecrã apagado e lê só os eventos
  novos, em vez de reler tudo desde o aviso mais antigo.

## CI

- O APK fica disponível como artefacto em todas as execuções, incluindo pull
  requests, sem ser preciso publicar uma release.
