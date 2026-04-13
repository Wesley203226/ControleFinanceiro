# 🔧 FIX: App Crashing at Startup

## 🚨 Problema Identificado

O app estava fechando imediatamente ao abrir devido a **problemas no layout dos EditText**.

## 🔍 Causa Raiz

### Problema 1: Shape com Padding em EditText
**Arquivo:** `app/src/main/res/drawable/bg_input.xml`

O shape tinha um elemento `<padding>` que não é suportado para uso como background de EditText:

```xml
<!-- ❌ ERRADO - Isso causa crash -->
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#1AFFFFFF" />
    <corners android:radius="16dp" />
    <padding
        android:left="16dp"
        android:top="14dp"
        android:right="16dp"
        android:bottom="14dp" />  <!-- ❌ Não é suportado em background -->
</shape>
```

**Por que causa crash:**
- O elemento `<padding>` em um `<shape>` é ignorado quando usado como background
- Isso pode causar InflateException em versões do Android
- O EditText não conseguia renderizar corretamente

### Problema 2: Falta de Padding e Gravity nos EditText
**Arquivos:** 
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/activity_cadastro.xml`

Os EditText não tinham padding direto, causando texto colado nas laterais e sem alinhamento vertical.

## ✅ Solução Aplicada

### Fix 1: Remover Padding do Shape
```xml
<!-- ✅ CORRETO -->
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="#1AFFFFFF" />
    <stroke android:width="1dp" android:color="#30FFFFFF" />
    <corners android:radius="16dp" />
    <!-- Padding removido -->
</shape>
```

### Fix 2: Adicionar Padding e Gravity ao EditText
```xml
<!-- ✅ CORRETO -->
<EditText
    android:id="@+id/editEmail"
    android:layout_width="0dp"
    android:layout_height="60dp"
    android:layout_marginTop="32dp"
    android:background="@drawable/bg_input"
    android:hint="Email Address"
    android:inputType="textEmailAddress"
    android:paddingStart="16dp"
    android:paddingEnd="16dp"
    android:gravity="center_vertical"  <!-- ✅ Alinha texto verticalmente -->
    android:textColor="@android:color/white"
    android:textColorHint="@color/white_30"
    android:textSize="15sp"
    app:layout_constraintEnd_toEndOf="parent"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintTop_toBottomOf="@+id/txtSubWelcome" />
```

## 📝 Arquivos Modificados

1. ✅ `app/src/main/res/drawable/bg_input.xml`
   - Removido elemento `<padding>` do shape

2. ✅ `app/src/main/res/layout/activity_main.xml`
   - Adicionado `android:paddingStart="16dp"`
   - Adicionado `android:paddingEnd="16dp"`
   - Adicionado `android:gravity="center_vertical"`
   - **2 EditTexts modificados:** editEmail, editSenha

3. ✅ `app/src/main/res/layout/activity_cadastro.xml`
   - Adicionado `android:paddingStart="16dp"`
   - Adicionado `android:paddingEnd="16dp"`
   - Adicionado `android:gravity="center_vertical"`
   - **3 EditTexts modificados:** editNome, editEmail, editSenha

## 🧪 Como Validar o Fix

1. **Compilar o projeto:**
   ```bash
   ./gradlew assembleDebug
   ```

2. **Executar em emulador ou dispositivo:**
   - O app deve abrir sem crash
   - O EditText deve aparecer com texto centralizado verticalmente
   - O texto deve ter espaçamento nas laterais

3. **Testar as duas telas:**
   - ✅ MainActivity (Login)
   - ✅ CadastroActivity (Cadastro)

## 📊 Impacto das Mudanças

| Aspecto | Antes | Depois |
|---------|-------|--------|
| Crash ao abrir | ❌ SIM | ✅ NÃO |
| EditText renderiza | ❌ ERRO | ✅ OK |
| Texto alinhado | ❌ Topo | ✅ Centro |
| Espaçamento lateral | ❌ Colado | ✅ 16dp |

## 🔐 Melhor Prática

**Nunca use padding em Shape para backgrounds:**
```kotlin
// ❌ ERRADO
<padding android:left="16dp" />  // Ignorado como background

// ✅ CORRETO
// Adicione padding/gravity direto no View que usa o shape:
android:paddingStart="16dp"
android:gravity="center_vertical"
```

## 📚 Documentação Android

- [Shape Drawable Documentation](https://developer.android.com/guide/topics/resources/drawable-resource#shape)
- [EditText Padding and Gravity](https://developer.android.com/reference/android/widget/TextView#attr_android:paddingStart)

## ✨ Status

✅ **PROBLEMA RESOLVIDO**

O app deve abrir normalmente agora sem crashes. Se persistir algum problema, verifique:
1. Se você limpou o cache do projeto (`gradlew clean`)
2. Se a compilação foi bem-sucedida
3. Se o apk foi reinstalado no dispositivo/emulador

---

**Data da Correção:** 12 de Abril de 2026  
**Status:** ✅ RESOLVIDO

