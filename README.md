# Água+ 💧

Aplicativo Android para acompanhar o consumo diário de água, feito com [Capacitor](https://capacitorjs.com/).

## Funcionalidades

- Selecione o tamanho do copo (150/200/250/300/500 ml ou personalizado) e toque no botão 🥤 para registrar
- Abas **Hoje** e **Histórico** com deslize lateral para trocar
- Anel de progresso com total do dia, meta e porcentagem
- Desfazer e zerar o dia
- Meta diária editável
- Lembretes com notificação pop-up (intervalo e horário configuráveis)
- Exportação detalhada dos últimos 7 dias em Excel (.xlsx)
- Tema claro/escuro
- **Widget redimensionável** (3x2 e 2x2) com total do dia, círculo de onda de água animado e botão de copo para registrar sem abrir o app

## Como compilar

```bash
npm install
npx cap sync android
cd android
./gradlew assembleRelease
```

Versão atual: **2.7.0** (`com.aguamais.app`)
