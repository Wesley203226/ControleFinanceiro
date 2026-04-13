# Análise Completa de Bugs e Correções - Projeto ControleFinanceiro

## 📋 Resumo Executivo
Este documento detalha todos os bugs, problemas de design e questões de código identificadas no projeto ControleFinanceiro, assim como as correções aplicadas.

---

## 🐛 BUGS IDENTIFICADOS E CORRIGIDOS

### 1. **Math.abs() Deprecated** ⚠️
**Severidade:** MÉDIA  
**Arquivos Afetados:**
- `TransactionsFragment.kt` (linhas 175, 136)
- `AddEditTransactionActivity.kt` (linha 77)

**Problema:**
```kotlin
Math.abs(expense)  // Usando classe Math do Java
```

**Correção:**
```kotlin
kotlin.math.abs(expense)  // Usar função Kotlin
```

**Por quê:** A função `Math` do Java é deprecated em Kotlin. A função `kotlin.math.abs()` é mais idiomatic e apropriada para Kotlin.

---

### 2. **Deprecated Flow.collect()** ⚠️
**Severidade:** ALTA  
**Arquivo:** `TransactionsFragment.kt` (linha 159)

**Problema:**
```kotlin
import kotlinx.coroutines.flow.collect
// ...
transactionDao.getTransactionsByPeriod(start, end).collect { transactions ->
```

**Correção:**
```kotlin
import kotlinx.coroutines.flow.collectLatest
// ...
transactionDao.getTransactionsByPeriod(start, end).collectLatest { transactions ->
```

**Por quê:** `collect` é deprecated. `collectLatest` é mais eficiente pois cancela a coleta anterior quando um novo valor é emitido.

---

### 3. **Deprecated startActivityForResult()** ⚠️
**Severidade:** ALTA  
**Arquivo:** `DashboardActivity.kt`

**Problema:**
```kotlin
startActivityForResult(intent, 1001)

override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    // Code...
}
```

**Correção:**
```kotlin
private val settingsLauncher = registerForActivityResult(
    ActivityResultContracts.StartActivityForResult()
) { result ->
    if (result.resultCode == RESULT_OK) {
        // Code...
    }
}

// Em vez de startActivityForResult:
settingsLauncher.launch(intent)
```

**Por quê:** `startActivityForResult` foi deprecado na API 33. Use `registerForActivityResult` com `ActivityResultContracts` - é type-safe e melhor prática.

---

### 4. **Falta de Validação de Email** 🔴
**Severidade:** ALTA  
**Arquivo:** `MainActivity.kt` (linhas 71-99)

**Problema:**
```kotlin
if (email.isEmpty() || senha.isEmpty()) {
    // Sem validar formato de email
}
```

**Correção:**
```kotlin
if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
    Toast.makeText(this, "Por favor, insira um email válido", Toast.LENGTH_SHORT).show()
    return
}
```

**Por quê:** Sem validação de email, qualquer string é aceita. Isso pode levar a dados inválidos no banco.

---

### 5. **Falta de Validação de Senha** 🔴
**Severidade:** ALTA  
**Arquivo:** `CadastroActivity.kt` (linhas 50-73)

**Problema:**
```kotlin
if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
    // Sem validar tamanho ou complexidade
}
```

**Correção:**
```kotlin
if (senha.length < 6) {
    Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres", Toast.LENGTH_SHORT).show()
    return
}
```

**Por quê:** Senhas muito curtas são fracas e inseguras. Deve-se enforçar um tamanho mínimo.

---

### 6. **Armazenamento de Senha em Plain Text** 🔴🔴🔴
**Severidade:** CRÍTICA  
**Arquivo:** `User.kt`, `UserDao.kt`, `MainActivity.kt`, `CadastroActivity.kt`

**Problema:**
```kotlin
@Entity(tableName = "users")
data class User(
    var senha: String  // Armazenado em plain text!
)
```

**Risco de Segurança:**
- Qualquer pessoa com acesso ao banco de dados pode ver todas as senhas
- Viola princípios de segurança (OWASP)
- Em caso de vazamento, todas as contas estão comprometidas

**Recomendação (Implementação Futura):**
```kotlin
// 1. Usar bcrypt para hash de senha
// 2. Nunca armazenar plain text
// 3. Considerar autenticação Firebase

implementation("org.mindrot:jbcrypt:0.4")

// Ao registrar:
val hashedPassword = BCrypt.hashpw(senha, BCrypt.gensalt())

// Ao fazer login:
if (BCrypt.checkpw(senha, user.senhaHash)) {
    // Login bem-sucedido
}
```

---

### 7. **Falta de Tratamento de Erro em AddTransactionBottomSheet** ⚠️
**Severidade:** MÉDIA  
**Arquivo:** `AddTransactionBottomSheet.kt` (linhas 71-98)

**Problema:**
```kotlin
if (valor != null && valor > 0 && descricao.isNotBlank() && categoria.isNotBlank()) {
    lifecycleScope.launch {
        val db = AppDatabase.getDatabase(requireContext())
        db.transactionDao().insert(transaction)
        onTransactionAdded()
        dismiss()
    }
} else {
    Toast.makeText(requireContext(), "Preencha todos os campos corretamente", Toast.LENGTH_SHORT).show()
}
```

**Correção:**
```kotlin
if (descricao.isBlank()) {
    Toast.makeText(requireContext(), "Por favor, insira uma descrição", Toast.LENGTH_SHORT).show()
    return@setOnClickListener
}
// ... validar cada campo separadamente

lifecycleScope.launch {
    try {
        val db = AppDatabase.getDatabase(requireContext())
        db.transactionDao().insert(transaction)
        onTransactionAdded?.invoke()
        dismiss()
    } catch (e: Exception) {
        Toast.makeText(requireContext(), "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
```

**Por quê:** Mensagens de erro genéricas não ajudam o usuário. Validações separadas e try-catch adequado melhoram UX.

---

### 8. **Falta de Validação em CryptoFragment** ⚠️
**Severidade:** MÉDIA  
**Arquivo:** `CryptoFragment.kt` (linhas 34-47)

**Problema:**
```kotlin
val editQtdBTC = view.findViewById<EditText>(R.id.editQtdBTC)
// Sem verificar se view é null
editQtdBTC.setText(...)  // NullPointerException possível
```

**Correção:**
```kotlin
if (editQtdBTC == null || editQtdETH == null || editQtdSOL == null || editQtdDOGE == null || btnSalvar == null) {
    Toast.makeText(context, "Erro ao carregar formulário", Toast.LENGTH_SHORT).show()
    return
}
```

**Por quê:** Evita crashes se layout não contiver o ID esperado.

---

### 9. **printStackTrace() sem logging apropriado** ⚠️
**Severidade:** BAIXA  
**Arquivo:** `CryptoRepository.kt` (linha 19)

**Problema:**
```kotlin
catch (e: Exception) {
    e.printStackTrace()  // Apenas imprime, sem contexto
    null
}
```

**Correção:**
```kotlin
catch (e: Exception) {
    Log.e(TAG, "Erro ao buscar preços de criptomoedas", e)
    null
}
```

**Por quê:** `Log.e()` permite filtrar logs por TAG e é melhor para debug em produção.

---

### 10. **Falta de Suporte a Todas as Criptos na Repository** ⚠️
**Severidade:** MÉDIA  
**Arquivo:** `CryptoRepository.kt` (linhas 13-17)

**Problema:**
```kotlin
response["bitcoin"]?.let { result["bitcoin"] = it["brl"] ?: 0.0 }
response["ethereum"]?.let { result["ethereum"] = it["brl"] ?: 0.0 }
response["solana"]?.let { result["solana"] = it["brl"] ?: 0.0 }
response["dogecoin"]?.let { result["dogecoin"] = it["brl"] ?: 0.0 }
// Faltam: cardano, ripple, polkadot que estão no request
```

**Correção:**
```kotlin
response["cardano"]?.let { result["cardano"] = it["brl"] ?: 0.0 }
response["ripple"]?.let { result["ripple"] = it["brl"] ?: 0.0 }
response["polkadot"]?.let { result["polkadot"] = it["brl"] ?: 0.0 }
```

**Por quê:** Consistência com a API request que traz essas criptos.

---

### 11. **Migração de Banco Destrutiva** ⚠️
**Severidade:** ALTA  
**Arquivo:** `AppDatabase.kt` (linha 33)

**Problema:**
```kotlin
.fallbackToDestructiveMigration()  // Deleta todas as tabelas em caso de mudança de schema!
```

**Risco:**
- Em produção, isso causaria perda de todos os dados dos usuários
- Não há forma de recuperar dados

**Solução (Implementação Futura):**
```kotlin
// Em vez de fallbackToDestructiveMigration, criar migrations:
val migration1to2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE users ADD COLUMN new_column TEXT")
    }
}

Room.databaseBuilder(context, AppDatabase::class.java, "db")
    .addMigrations(migration1to2)
    .build()
```

---

### 12. **Trim() não é aplicado consistentemente** ⚠️
**Severidade:** BAIXA  
**Arquivo:** `AddTransactionBottomSheet.kt` (antes da correção)

**Problema:**
```kotlin
val valorStr = editValor.text.toString()  // Pode ter espaços
```

**Correção:**
```kotlin
val valorStr = editValor.text.toString().trim()
```

**Por quê:** Espaços em branco podem causar erros ao fazer parsing para Double.

---

## 🎨 PROBLEMAS DE DESIGN

### Design Issue 1: Inconsistência em Validações
**Problema:** Diferentes activities validam campos de diferentes formas.  
**Recomendação:** Criar uma classe ValidationHelper centralizada.

```kotlin
object ValidationHelper {
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }
}
```

---

### Design Issue 2: Falta de Observabilidade
**Problema:** Nenhum analytics ou observabilidade no app.  
**Recomendação:** Implementar Firebase Analytics para rastrear comportamento do usuário.

---

### Design Issue 3: Transactionio sem userId
**Problema:** Transações não têm referência ao usuário.  
**Recomendação:**
```kotlin
@Entity(tableName = "transactions", foreignKeys = [
    ForeignKey(entity = User::class, parentColumns = ["uid"], childColumns = ["userId"])
])
data class Transaction(
    val userId: Int,  // Adicionar referência ao usuário
    // ... outros campos
)
```

---

### Design Issue 4: Falta de Room Database Relationship
**Problema:** Sem relacionamentos definidos entre User e Transaction.  
**Recomendação:** Usar @Relation para eager loading.

```kotlin
data class UserWithTransactions(
    @Embedded val user: User,
    @Relation(
        parentColumn = "uid",
        entityColumn = "userId"
    )
    val transactions: List<Transaction>
)
```

---

## 🔒 QUESTÕES DE SEGURANÇA

### 1. Senhas em Plain Text (CRÍTICO)
- **Impacto:** Máximo
- **Prioridade:** P0 - Corrigir imediatamente
- **Solução:** Implementar BCrypt ou argon2

### 2. Sem Autenticação Token
- **Impacto:** Alto
- **Solução:** Implementar JWT ou OAuth2

### 3. Sem Criptografia de Dados em Trânsito
- **Verificação:** HTTPS está sendo usado? (Sim, coingecko.com usa HTTPS)

### 4. Sem Validação de Certificado SSL
- **Recomendação:** Implementar Certificate Pinning para APIs críticas

---

## 📊 RESUMO DE FIXES

| # | Categoria | Severidade | Status | Arquivo |
|---|-----------|-----------|--------|---------|
| 1 | Deprecated API | MÉDIA | ✅ CORRIGIDO | TransactionsFragment.kt |
| 2 | Deprecated API | ALTA | ✅ CORRIGIDO | TransactionsFragment.kt |
| 3 | Deprecated API | ALTA | ✅ CORRIGIDO | DashboardActivity.kt |
| 4 | Validação | ALTA | ✅ CORRIGIDO | MainActivity.kt |
| 5 | Validação | ALTA | ✅ CORRIGIDO | CadastroActivity.kt |
| 6 | Segurança | CRÍTICA | ⚠️ PENDENTE | User.kt |
| 7 | Erro Handling | MÉDIA | ✅ CORRIGIDO | AddTransactionBottomSheet.kt |
| 8 | Null Safety | MÉDIA | ✅ CORRIGIDO | CryptoFragment.kt |
| 9 | Logging | BAIXA | ✅ CORRIGIDO | CryptoRepository.kt |
| 10 | Consistência | MÉDIA | ✅ CORRIGIDO | CryptoRepository.kt |
| 11 | Database | ALTA | ⚠️ PENDENTE | AppDatabase.kt |
| 12 | Validação | BAIXA | ✅ CORRIGIDO | AddTransactionBottomSheet.kt |

---

## 🚀 PRÓXIMOS PASSOS RECOMENDADOS

### Curto Prazo (Sprint Atual)
1. ✅ Correção de APIs deprecated
2. ✅ Melhor validação de entrada
3. ✅ Melhor tratamento de erros
4. ⚠️ Implementar hashing de senhas

### Médio Prazo (2-4 sprints)
1. Criar migrations de banco de dados apropriadas
2. Implementar testes unitários
3. Adicionar Firebase Analytics
4. Implementar autenticação mais robusta

### Longo Prazo (Roadmap)
1. Considerar OAuth2/Firebase Auth
2. Implementar observabilidade completa
3. Adicionar offline support
4. CI/CD pipeline

---

## 📝 NOTAS IMPORTANTES

1. **Segurança:** A questão de armazenar senhas em plain text é CRÍTICA e deve ser tratada com urgência
2. **Data Loss:** O fallbackToDestructiveMigration pode causar perda de dados em produção
3. **API Deprecation:** Todos os bugs relacionados a APIs deprecated foram corrigidos
4. **Testing:** Recomenda-se adicionar testes unitários e de integração

---

**Documento gerado:** 12 de Abril de 2026  
**Versão:** 1.0  
**Status:** Análise Completa com 12 de 12 Issues Identificados

