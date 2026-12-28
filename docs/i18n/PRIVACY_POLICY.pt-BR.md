# Política de Privacidade — BeadCheck

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato:** maanindersinghsidhu@gmail.com

## 1. Arquitetura Offline-First

A calculadora principal de parâmetros de soldagem, o visualizador interativo de perfis de cordão, o guia de defeitos e o armazenamento local de receitas operam 100% offline no seu dispositivo, sem exigir conta ou conexão com a internet.

## 2. Acesso a Câmera e Fotos

- As permissões de câmera e seleção de galeria são utilizadas exclusivamente quando você opta por capturar ou selecionar a foto de um cordão de solda para a análise Pro de IA.
- Ao usar o diagnóstico ao vivo do Gemini 2.5 Flash (Pro), a foto selecionada e os parâmetros ativos são enviados com segurança para o Firebase Logic estritamente para gerar seu resultado diagnóstico e não são vendidos ou usados para fins publicitários.

## 3. Conta Opcional e Sincronização em Nuvem

- Entrar com o Google (via Android Credential Manager e Firebase Authentication) é estritamente opcional.
- Se você fizer login e ativar a sincronização de frotas, os perfis de suas máquinas de solda, receitas e auditorias serão armazenados em seu caminho de usuário isolado no Cloud Firestore (`fleet-04-maani` / `bead-check`) exclusivamente para backup entre dispositivos.

## 4. Assinaturas e Pagamentos

As compras no aplicativo (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) são processadas pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena números de cartões de pagamento.

## 5. Exclusão de Dados e Solicitações

Você pode sair da conta ou excluir receitas e máquinas salvas no aplicativo a momentos, ou enviar um e-mail para `maanindersinghsidhu@gmail.com` para solicitar a exclusão de registros sincronizados na nuvem.
