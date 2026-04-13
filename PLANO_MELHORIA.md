# 🚀 PLANO DE MELHORIA - ControleFinanceiro

## 1. IMPLEMENTAÇÃO DE SEGURANÇA - PASSWORD HASHING

### Passo 1: Adicionar Dependência
```gradle
dependencies {
    implementation("org.mindrot:jbcrypt:0.4")
}
```

### Passo 2: Criar Utility Class
```kotlin
// util/PasswordUtils.kt
object PasswordUtils {
    fun hashPassword(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt(12))
    }
    
    fun verifyPassword(password: String, hashedPassword: String): Boolean {
        return BCrypt.checkpw(password, hashedPassword)
    }
}
```

### Passo 3: Atualizar User Entity
```kotlin
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) var uid: Int = 0,
    @ColumnInfo(name = "nome") var nome: String,
    @ColumnInfo(name = "email") var email: String,
    @ColumnInfo(name = "senhaHash") var senhaHash: String,  // MUDA PARA HASH
    @ColumnInfo(name = "monthlyLimit") var monthlyLimit: Double = 0.0
)
```

### Passo 4: Atualizar CadastroActivity
```kotlin
val novoUtilizador = User(
    nome = nome,
    email = email,
    senhaHash = PasswordUtils.hashPassword(senha)  // Hash em vez de plain text
)
```

### Passo 5: Atualizar Login
```kotlin
// MainActivity.kt
val usuario = db.userDao().getUserByEmail(email)
if (usuario != null && PasswordUtils.verifyPassword(senha, usuario.senhaHash)) {
    // Login bem-sucedido
}
```

### Passo 6: Atualizar DAO
```kotlin
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?
}
```

---

## 2. CRIAR MIGRATIONS DE BANCO DE DADOS

### Passo 1: Adicionar Versionamento
```kotlin
@Database(
    entities = [User::class, Transaction::class],
    version = 4,  // Incrementar de 3 para 4
    exportSchema = true  // Exportar schema
)
```

### Passo 2: Criar Migration 1→2
```kotlin
val migration1to2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE users ADD COLUMN senhaHash TEXT DEFAULT ''")
    }
}
```

### Passo 3: Criar Migration 2→3
```kotlin
val migration2to3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE transactions ADD COLUMN userId INT DEFAULT 0")
        database.execSQL("""
            CREATE TABLE transactions_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId INTEGER NOT NULL,
                description TEXT NOT NULL,
                amount REAL NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                category TEXT NOT NULL,
                subcategory TEXT,
                FOREIGN KEY(userId) REFERENCES users(uid) ON DELETE CASCADE
            )
        """)
        database.execSQL("""
            INSERT INTO transactions_new (id, userId, description, amount, type, date, category, subcategory)
            SELECT id, 0, description, amount, type, date, category, subcategory FROM transactions
        """)
        database.execSQL("DROP TABLE transactions")
        database.execSQL("ALTER TABLE transactions_new RENAME TO transactions")
    }
}
```

### Passo 4: Aplicar Migrations no Database
```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "bd_controle_financeiro")
    .addMigrations(migration1to2, migration2to3)
    .build()
```

---

## 3. ADICIONAR TESTES UNITÁRIOS

### Passo 1: Adicionar Dependências
```gradle
testImplementation("junit:junit:4.13.2")
testImplementation("org.mockito:mockito-core:5.0.0")
testImplementation("org.mockito.kotlin:mockito-kotlin:5.0.0")
testImplementation("androidx.arch.core:core-testing:2.2.0")
testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.1")
```

### Passo 2: Criar Teste para PasswordUtils
```kotlin
// app/src/test/java/com/example/controlefinanceiro/PasswordUtilsTest.kt
class PasswordUtilsTest {
    @Test
    fun testHashPasswordAndVerification() {
        val password = "TestPassword123"
        val hash = PasswordUtils.hashPassword(password)
        
        assert(PasswordUtils.verifyPassword(password, hash))
        assert(!PasswordUtils.verifyPassword("WrongPassword", hash))
    }
}
```

### Passo 3: Criar Teste para Validação
```kotlin
class ValidationHelperTest {
    @Test
    fun testValidEmailFormat() {
        assert(ValidationHelper.isValidEmail("test@email.com"))
        assert(!ValidationHelper.isValidEmail("invalid.email"))
    }
    
    @Test
    fun testPasswordLength() {
        assert(ValidationHelper.isValidPassword("Pass123"))
        assert(!ValidationHelper.isValidPassword("Short1"))
    }
}
```

---

## 4. IMPLEMENTAR FIREBASE ANALYTICS

### Passo 1: Adicionar Firebase
```gradle
implementation(platform("com.google.firebase:firebase-bom:32.0.0"))
implementation("com.google.firebase:firebase-analytics-ktx")
```

### Passo 2: Criar Analytics Manager
```kotlin
// analytics/AnalyticsManager.kt
class AnalyticsManager(private val context: Context) {
    private val analytics = FirebaseAnalytics.getInstance(context)
    
    fun logLogin(method: String) {
        analytics.logEvent(FirebaseAnalytics.Event.LOGIN) {
            param(FirebaseAnalytics.Param.METHOD, method)
        }
    }
    
    fun logSignup() {
        analytics.logEvent(FirebaseAnalytics.Event.SIGN_UP) {
            param(FirebaseAnalytics.Param.METHOD, "email")
        }
    }
    
    fun logAddTransaction(type: String, category: String) {
        analytics.logEvent("add_transaction") {
            param("transaction_type", type)
            param("category", category)
        }
    }
}
```

### Passo 3: Usar no MainActivity
```kotlin
private val analytics = AnalyticsManager(this)

// No login bem-sucedido:
analytics.logLogin("email")
```

---

## 5. ADICIONAR VALIDAÇÃO HELPER CENTRALIZADA

### Criar Classe Centralizada
```kotlin
// util/ValidationHelper.kt
object ValidationHelper {
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && 
               android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }
    
    fun isValidTransaction(
        description: String,
        value: Double,
        category: String
    ): Boolean {
        return description.isNotBlank() &&
               value > 0 &&
               category.isNotBlank()
    }
    
    fun getValidationError(
        field: String,
        value: Any?
    ): String? {
        return when (field) {
            "email" -> {
                val email = value as? String ?: ""
                if (email.isBlank()) "Email é obrigatório"
                else if (!isValidEmail(email)) "Email inválido"
                else null
            }
            "password" -> {
                val password = value as? String ?: ""
                if (password.isBlank()) "Senha é obrigatória"
                else if (!isValidPassword(password)) "Senha deve ter pelo menos 6 caracteres"
                else null
            }
            else -> null
        }
    }
}
```

---

## 6. IMPLEMENTAR OFFLINE SUPPORT COM ROOM

### Passo 1: Adicionar Sync Status
```kotlin
@Entity(tableName = "transactions")
data class Transaction(
    // ... campos existentes ...
    @ColumnInfo(name = "syncStatus") val syncStatus: String = "pending",  // pending, synced, failed
    @ColumnInfo(name = "lastSyncTime") val lastSyncTime: Long? = null
)
```

### Passo 2: Criar SyncManager
```kotlin
class SyncManager(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    
    suspend fun syncTransactions() {
        val pendingTransactions = db.transactionDao().getPendingTransactions()
        for (transaction in pendingTransactions) {
            try {
                // Enviar para servidor
                db.transactionDao().update(transaction.copy(
                    syncStatus = "synced",
                    lastSyncTime = System.currentTimeMillis()
                ))
            } catch (e: Exception) {
                db.transactionDao().update(transaction.copy(syncStatus = "failed"))
            }
        }
    }
}
```

---

## 7. ADICIONAR BOTTOM NAVIGATION BADGES

```kotlin
// Para mostrar notificações
val badge = bottomNav.getOrCreateBadge(R.id.nav_home)
badge.number = 5  // Número de novidades
badge.isVisible = true
```

---

## 8. IMPLEMENTAR BIOMETRIC LOGIN

### Passo 1: Adicionar Dependência
```gradle
implementation("androidx.biometric:biometric:1.2.0-alpha05")
```

### Passo 2: Criar BiometricHelper
```kotlin
class BiometricHelper(private val context: Context) {
    fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }
    
    fun authenticate(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }
                
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }
            }
        )
    }
}
```

---

## 9. MELHORAR ERROR HANDLING GLOBAL

### Criar AppException
```kotlin
// util/AppException.kt
sealed class AppException(message: String) : Exception(message) {
    class DatabaseException(message: String) : AppException(message)
    class NetworkException(message: String) : AppException(message)
    class ValidationException(message: String) : AppException(message)
    class AuthException(message: String) : AppException(message)
}
```

### Criar Exception Handler
```kotlin
fun handleException(e: Exception): String {
    return when (e) {
        is AppException.ValidationException -> e.message ?: "Erro de validação"
        is AppException.DatabaseException -> "Erro ao acessar banco de dados"
        is AppException.NetworkException -> "Erro de conexão"
        else -> "Erro desconhecido"
    }
}
```

---

## 10. ROADMAP DE IMPLEMENTAÇÃO

### Sprint 1 (Próximas 2 semanas)
- [ ] Implementar Password Hashing com BCrypt
- [ ] Criar Database Migrations
- [ ] Adicionar ValidationHelper
- [ ] Setup Firebase Analytics

### Sprint 2 (Próximas 4 semanas)
- [ ] Adicionar Testes Unitários (mínimo 80% de cobertura)
- [ ] Implementar Offline Support
- [ ] Adicionar Biometric Login
- [ ] Melhorar Error Handling

### Sprint 3+
- [ ] Implementar OAuth2/Firebase Auth
- [ ] CI/CD Pipeline
- [ ] Observabilidade e Monitoring
- [ ] Performance Optimization

---

**Documento criado:** 12 de Abril de 2026  
**Versão:** 1.0  
**Status:** Pronto para implementação

