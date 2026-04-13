# 📱 Guia de Teste do App - ControleFinanceiro

## ✅ Pré-requisitos

Antes de testar, certifique-se que:
- ✅ Build foi compilado com sucesso (`BUILD SUCCESSFUL`)
- ✅ APK foi gerado em `app/build/outputs/apk/debug/app-debug.apk`
- ✅ Você tem um emulador/dispositivo Android conectado

---

## 📥 Opção 1: Instalar via Gradle

### Passo 1: Conectar Dispositivo
```bash
# Verificar se dispositivo está conectado
adb devices

# Você deve ver algo como:
# List of attached devices
# emulator-5554   device
```

### Passo 2: Instalar App
```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew installDebug
```

Ou use o script:
```bash
build.bat
```

### Passo 3: Verificar Instalação
```bash
# App deve aparecer no dispositivo
adb shell pm list packages | findstr controlefinanceiro
```

---

## 📥 Opção 2: Instalar via ADB

### Comando Direto
```bash
adb install app\build\outputs\apk\debug\app-debug.apk
```

### Se Estiver Já Instalado
```bash
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

---

## 📥 Opção 3: Android Studio

1. Abrir Android Studio
2. Clicar em "Run" (Play button) na toolbar
3. Selecionar dispositivo/emulador
4. App será compilado e instalado automaticamente

---

## 🧪 Checklist de Testes

### Tela de Login (MainActivity)

- [ ] **App Abre Sem Crash**
  - App não deve fechar imediatamente
  - Tela de login deve aparecer

- [ ] **EditTexts Estão Corretos**
  - Email field deve aparecer com espaçamento lateral
  - Password field deve aparecer com espaçamento lateral
  - Texto deve estar alinhado verticalmente no centro

- [ ] **Entrar Dados**
  - Conseguir digitar email
  - Conseguir digitar senha
  - Texto deve aparecer corretamente

- [ ] **Validação de Email**
  - Email inválido: deve mostrar toast "Por favor, insira um email válido"
  - Email vazio: deve mostrar toast "Preencha todos os campos!"

- [ ] **Botão Login**
  - Clique em "Sign In" com dados válidos
  - Deve tentar buscar no banco de dados
  - Se usuário não existir: toast "E-mail ou senha incorretos."

- [ ] **Botão Criar Conta**
  - Clique em "Create Account"
  - Deve abrir tela de cadastro

### Tela de Cadastro (CadastroActivity)

- [ ] **Tela Aparece Corretamente**
  - Tela deve abrir sem crash
  - Layout deve estar correto
  - EditTexts devem ter espaçamento

- [ ] **EditTexts Funcionam**
  - Nome: conseguir digitar nome
  - Email: conseguir digitar email
  - Senha: conseguir digitar senha (masked)

- [ ] **Validações**
  - Nome vazio: toast "Preencha todos os campos!"
  - Email vazio: toast "Preencha todos os campos!"
  - Email inválido: toast "Por favor, insira um email válido"
  - Senha vazia: toast "Preencha todos os campos!"
  - Senha < 6 caracteres: toast "A senha deve ter pelo menos 6 caracteres"

- [ ] **Botão Registrar**
  - Preencher todos os campos corretamente
  - Clicar em "Register Now"
  - Deve salvar no banco de dados
  - Toast "Utilizador criado com sucesso!"
  - Deve voltar para tela de login

- [ ] **Botão Voltar**
  - Clique em botão voltar
  - Deve retornar para tela de login

### Funcionalidade de Login

- [ ] **Criar Conta e Fazer Login**
  1. Na tela de cadastro:
     - Nome: "João Silva"
     - Email: "joao@email.com"
     - Senha: "senha123"
  2. Clicar em "Register Now"
  3. Deve retornar para login
  4. Na tela de login:
     - Email: "joao@email.com"
     - Senha: "senha123"
  5. Clicar em "Sign In"
  6. Deve entrar no app (DashboardActivity)

- [ ] **Login com Dados Incorretos**
  1. Email: "joao@email.com"
  2. Senha: "senhaErrada"
  3. Clicar em "Sign In"
  4. Toast: "E-mail ou senha incorretos."

- [ ] **Login com Dados Vazios**
  1. Deixar campos vazios
  2. Clicar em "Sign In"
  3. Toast: "Preencha todos os campos!"

---

## 📊 Teste de Layout

### EditTexts
- [ ] Padding lateral correto (16dp)
- [ ] Texto alinhado verticalmente
- [ ] Ícone de hint visível
- [ ] Sem truncamento de texto
- [ ] Sem overflow

### Botões
- [ ] Cores corretas
- [ ] Tamanho apropriado
- [ ] Clickable
- [ ] Feedback visual ao clicar

### Fundo
- [ ] Imagem de fundo aparece
- [ ] Sem distorção
- [ ] Sem cortes

### Navegação
- [ ] Transições suaves
- [ ] Sem delay
- [ ] Botão voltar funciona

---

## 🔍 Como Debugar Problemas

### Se App Fechar ao Abrir
1. Verificar Logcat:
   ```bash
   adb logcat | findstr "ControleFinanceiro"
   ```

2. Procurar por "Exception" ou "Error" no log

3. Consultar FIX_APP_CRASH.md para possíveis soluções

### Se EditText Não Aparecer
1. Verificar se o drawable bg_input.xml está correto
2. Ver se o padding foi adicionado no EditText
3. Recompilar: `.\gradlew clean build`

### Se Validação Não Funcionar
1. Verificar se o código foi alterado corretamente
2. Ver ANALISE_BUGS_CORRECOES.md para detalhes
3. Recompilar

### Se Login Não Funcionar
1. Verificar se banco de dados foi criado
2. Verificar se usuário foi salvo (criar conta primeiro)
3. Verificar logcat para erros de banco

---

## 📱 Emulador vs Dispositivo Real

### Emulador (Recomendado para Testes)
```bash
# Ver emuladores disponíveis
emulator -list-avds

# Iniciar emulador
emulator -avd <nome_do_emulador>

# Depois instalar o app
adb install app\build\outputs\apk\debug\app-debug.apk
```

### Dispositivo Real
1. Habilitar "Opções de desenvolvedor"
2. Habilitar "Depuração USB"
3. Conectar via USB
4. Executar: `adb install app\build\outputs\apk\debug\app-debug.apk`

---

## 🐛 Relatório de Bugs

Se encontrar algum problema durante o teste:

1. **Anotar:**
   - O que você estava fazendo
   - Qual era o comportamento esperado
   - Qual foi o comportamento real
   - Screenshot/video se possível

2. **Verificar:**
   - Consultar ANALISE_BUGS_CORRECOES.md
   - Procurar por bug similar
   - Ver seção "Issues Críticos Pendentes"

3. **Reportar:**
   - Documentar no projeto
   - Consultar PLANO_MELHORIA.md para soluções futuras

---

## ✨ Casos de Teste Principais

### Caso 1: Primeiro Acesso
```
Pré-condição: App instalado e aberto
Passos:
  1. Clicar "Create Account"
  2. Preencher nome
  3. Preencher email válido
  4. Preencher senha (min 6 chars)
  5. Clicar "Register Now"
Resultado Esperado:
  - Mensagem de sucesso
  - Retornar para login
```

### Caso 2: Login Bem-Sucedido
```
Pré-condição: Usuário criado
Passos:
  1. Preencher email correto
  2. Preencher senha correta
  3. Clicar "Sign In"
Resultado Esperado:
  - Entrar no DashboardActivity
  - Mensagem de boas-vindas
```

### Caso 3: Login com Erro
```
Pré-condição: Usuário criado
Passos:
  1. Preencher email correto
  2. Preencher senha incorreta
  3. Clicar "Sign In"
Resultado Esperado:
  - Mensagem "E-mail ou senha incorretos."
  - Permanecer na tela de login
```

### Caso 4: Validações
```
Pré-condição: Na tela de cadastro
Passos:
  1. Deixar campos vazios e clicar registar
  2. Preencher email inválido
  3. Preencher senha < 6 caracteres
Resultado Esperado:
  - Mensagens de validação apropriadas
  - Não permitir envio com dados inválidos
```

---

## 📊 Relatório de Teste

Após completar os testes, você deve ter:

- ✅ App abrindo sem crashes
- ✅ Telas de login e cadastro funcionando
- ✅ Validações ativas
- ✅ EditTexts com layout correto
- ✅ Navegação funcional
- ✅ Banco de dados salvando dados

---

## 🎯 Resultado Esperado

Todos os testes devem passar ✅

Se algum teste falhar, consulte:
1. FIX_APP_CRASH.md
2. ANALISE_BUGS_CORRECOES.md
3. RESUMO_CORRECOES.md

---

**Guia de Teste Criado:** 12 de Abril de 2026  
**Status:** ✅ PRONTO PARA TESTAR

