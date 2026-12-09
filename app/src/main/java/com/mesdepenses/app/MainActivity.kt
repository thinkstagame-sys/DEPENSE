package com.mesdepenses.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private enum class Page { HOME, TRANSACTIONS, DEBTS, GOALS, SHOPPING, REPORTS }
private enum class Language { EN, FR, AR }

private val words = mapOf(
    Language.EN to listOf("Dashboard","Transactions","Debts","Wishlist","Shopping","Reports","Available balance","Income","Expenses","Debt to repay","Add income","Add expense","Description","Amount (TND)","Category","Date","Save","Borrowed (I owe)","Lent (they owe me)","Person","Due date","Note","Save debt","Name","Target price","Already saved","Priority","Add goal","Estimated price","Add item","Monthly report","No data yet","Delete","Mark paid","Mark purchased","Saved","Still needed","Purchased","Recent activity","Spending by category","Recurring","No repeat","Weekly","Monthly","Yearly","English","French","Arabic","Add","Cancel","Paid","Unpaid","Debt reminders","Budget remaining","Month (YYYY-MM)","Net","Add item","Mark as paid","You borrowed","You lent","Created by Rahmonovic","Available balance includes loans","Payment received","Repayment made","Loans","Loan repayment","Loan received","Offline"),
    Language.FR to listOf("Tableau de bord","Opérations","Dettes","Envies","Courses","Rapports","Solde disponible","Revenus","Dépenses","Dette à rembourser","Ajouter un revenu","Ajouter une dépense","Description","Montant (TND)","Catégorie","Date","Enregistrer","Emprunté (je dois)","Prêté (on me doit)","Personne","Échéance","Note","Enregistrer la dette","Nom","Prix cible","Déjà économisé","Priorité","Ajouter un objectif","Prix estimé","Ajouter un article","Rapport mensuel","Aucune donnée","Supprimer","Marquer payé","Marquer acheté","Économisé","Reste à économiser","Acheté","Activité récente","Dépenses par catégorie","Récurrent","Aucune","Hebdomadaire","Mensuel","Annuel","Anglais","Français","Arabe","Ajouter","Annuler","Payé","Impayé","Rappels de dettes","Budget restant","Mois (AAAA-MM)","Net","Ajouter un article","Marquer comme payé","Vous avez emprunté","Vous avez prêté","Créé par Rahmonovic","Le solde tient compte des prêts","Remboursement reçu","Remboursement effectué","Prêts","Remboursement d’emprunt","Emprunt reçu","Hors ligne"),
    Language.AR to listOf("الرئيسية","المعاملات","الديون","الأمنيات","المشتريات","التقارير","الرصيد المتاح","الدخل","المصاريف","دين للسداد","إضافة دخل","إضافة مصروف","الوصف","المبلغ (د.ت)","الفئة","التاريخ","حفظ","اقترضت (عليّ)","أقرضت (لي)","الشخص","تاريخ الاستحقاق","ملاحظة","حفظ الدين","الاسم","السعر المستهدف","المدخر","الأولوية","إضافة هدف","السعر التقديري","إضافة عنصر","التقرير الشهري","لا توجد بيانات","حذف","تحديد كمدفوع","تحديد كمشترى","المدخر","المبلغ المتبقي","تم الشراء","النشاط الأخير","المصاريف حسب الفئة","متكرر","بدون تكرار","أسبوعي","شهري","سنوي","الإنجليزية","الفرنسية","العربية","إضافة","إلغاء","مدفوع","غير مدفوع","تذكير بالديون","الميزانية المتبقية","الشهر (سنة-شهر)","الصافي","إضافة عنصر","تحديد كمدفوع","اقترضت","أقرضت","إنشاء Rahmonovic","الرصيد يشمل القروض","تم استلام السداد","تم تسديد القرض","القروض","سداد قرض","قرض مستلم","بدون إنترنت")
)
@Composable private fun tr(index: Int): String {
    val lang = LocalLanguage.current
    return words[lang]?.getOrNull(index) ?: words[Language.EN]!![index]
}
private val LocalLanguage = compositionLocalOf { Language.EN }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = FinanceDatabase.get(this).dao()
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) { delay(1600); showSplash = false }
            if (showSplash) StartupSplash() else FinanceApp(dao)
        }
    }
}

@Composable private fun StartupSplash() {
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF242833), background = Color(0xFF171A22))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF171A22)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Image(painter = painterResource(id = R.drawable.mes_depenses_icon), contentDescription = "MES DÉPENSES icon", modifier = Modifier.size(180.dp))
                Spacer(Modifier.height(22.dp))
                Text("MES DÉPENSES", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Created by Rahmonovic", color = Color(0xFF7FE0AE), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(dao: FinanceDao) {
    val appContext = LocalContext.current
    val preferences = remember { appContext.getSharedPreferences("mes_depenses_settings", android.content.Context.MODE_PRIVATE) }
    var language by remember { mutableStateOf(runCatching { Language.valueOf(preferences.getString("language", "EN") ?: "EN") }.getOrDefault(Language.EN)) }
    val transactions by dao.transactions().collectAsStateWithLifecycle(emptyList())
    val debts by dao.debts().collectAsStateWithLifecycle(emptyList())
    val goals by dao.goals().collectAsStateWithLifecycle(emptyList())
    val shopping by dao.shopping().collectAsStateWithLifecycle(emptyList())
    var page by remember { mutableStateOf(Page.HOME) }
    val scope = rememberCoroutineScope()
    val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == "expense" }.sumOf { it.amount }
    val dueDebt = debts.filter { !it.paid && it.direction == "owe" }.sumOf { it.amount }
    val context = LocalLanguage provides language

    CompositionLocalProvider(context, LocalLayoutDirection provides if (language == Language.AR) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Color(0xFF242833),
                onPrimary = Color.White,
                secondary = Color(0xFF22B978),
                background = Color(0xFFF3F5F8),
                surface = Color.White,
                surfaceVariant = Color(0xFFE9EDF2)
            )
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("MES DÉPENSES", fontWeight = FontWeight.Bold)
                                Text("TND · ${tr(67)}", style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        actions = {
                            var expanded by remember { mutableStateOf(false) }
                            TextButton(onClick = { expanded = true }) {
                                Text(if (language == Language.EN) "EN" else if (language == Language.FR) "FR" else "AR")
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                Language.values().forEach { l ->
                                    DropdownMenuItem(
                                        text = { Text(when (l) { Language.EN -> "English"; Language.FR -> "Français"; Language.AR -> "العربية" }) },
                                        onClick = { language = l; preferences.edit().putString("language", l.name).apply(); expanded = false }
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        val pages = listOf(Page.HOME, Page.TRANSACTIONS, Page.DEBTS, Page.GOALS, Page.SHOPPING, Page.REPORTS)
                        val icons = listOf(Icons.Default.Home, Icons.Default.ReceiptLong, Icons.Default.AccountBalanceWallet, Icons.Default.Star, Icons.Default.ShoppingCart, Icons.Default.BarChart)
                        pages.forEachIndexed { i, p ->
                            NavigationBarItem(
                                selected = page == p,
                                onClick = { page = p },
                                icon = { Icon(icons[i], contentDescription = null) },
                                label = { Text(tr(i), maxLines = 1) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (page) {
                        Page.HOME -> {
                            Card(shape = MaterialTheme.shapes.extraLarge, elevation = CardDefaults.cardElevation(defaultElevation = 5.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                    Text(tr(6), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .75f))
                                    Text(money(income - expenses), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                    Text(tr(60), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .68f), style = MaterialTheme.typography.labelSmall)
                                    Spacer(Modifier.height(14.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Summary(tr(7), money(income), true)
                                        Summary(tr(8), money(expenses), false)
                                        Summary(tr(9), money(dueDebt), false)
                                    }
                                }
                            }
                            Card(shape = MaterialTheme.shapes.large, elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(tr(37), fontWeight = FontWeight.Bold)
                                    if (transactions.isEmpty()) Text(tr(31))
                                    transactions.take(5).forEach { TransactionRow(it) { scope.launch { dao.deleteTransaction(it) } } }
                                }
                            }
                            val overdue = debts.filter { !it.paid && it.direction == "owe" && it.dueDate.isNotBlank() && it.dueDate <= LocalDate.now().toString() }
                            if (overdue.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(tr(51), fontWeight = FontWeight.Bold)
                                        overdue.forEach { Text("${it.person}: ${money(it.amount)} · ${it.dueDate}") }
                                    }
                                }
                            }
                            Text(tr(38), fontWeight = FontWeight.Bold)
                            val byCategory = transactions.filter { it.type == "expense" }.groupBy { it.category }.mapValues { e -> e.value.sumOf { it.amount } }
                            if (byCategory.isEmpty()) Text(tr(31)) else byCategory.toList().sortedByDescending { it.second }.forEach { (name, value) ->
                                Column {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(name); Text(money(value), fontWeight = FontWeight.SemiBold) }
                                    LinearProgressIndicator(progress = { (value / (byCategory.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0)).toFloat() }, modifier = Modifier.fillMaxWidth())
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { page = Page.TRANSACTIONS }) { Text(tr(10)) }
                                OutlinedButton(onClick = { page = Page.TRANSACTIONS }) { Text(tr(11)) }
                            }
                        }
                        Page.TRANSACTIONS -> TransactionsPage(dao, transactions)
                        Page.DEBTS -> DebtsPage(dao, debts)
                        Page.GOALS -> GoalsPage(dao, goals)
                        Page.SHOPPING -> ShoppingPage(dao, shopping)
                        Page.REPORTS -> ReportsPage(transactions)
                    }
                }
            }
        }
    }
}

@Composable private fun Summary(label: String, value: String, positive: Boolean) {
    Column {
        Text(label, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .7f), style = MaterialTheme.typography.labelSmall)
        Text(value, color = if (positive) androidx.compose.ui.graphics.Color(0xFF8EF0C5) else MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
    }
}
private fun money(value: Double): String = NumberFormat.getNumberInstance(Locale("fr", "TN")).apply { minimumFractionDigits = 3; maximumFractionDigits = 3 }.format(value) + " TND"

@Composable private fun TransactionRow(item: MoneyTransaction, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(item.description, fontWeight = FontWeight.SemiBold)
            Text("${item.category} · ${item.date}" + if (item.repeat != "none") " · ${item.repeat}" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text((if (item.type == "income") "+" else "−") + money(item.amount), color = if (item.type == "income") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = tr(32)) }
    }
    HorizontalDivider()
}

@Composable private fun TransactionsPage(dao: FinanceDao, items: List<MoneyTransaction>) {
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf("expense") }
    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var repeat by remember { mutableStateOf("none") }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(tr(1), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Button(onClick = { show = true }) { Text("+ ${tr(47)}") }
    }
    if (items.isEmpty()) Text(tr(31))
    items.forEach { TransactionRow(it) { scope.launch { dao.deleteTransaction(it) } } }
    if (show) AlertDialog(
        onDismissRequest = { show = false },
        title = { Text(tr(1)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceRow(listOf("expense", "income"), type) { type = it }
                OutlinedTextField(desc, { desc = it }, label = { Text(tr(12)) }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text(tr(13)) }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text(tr(14)) }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text(tr(15) + " (YYYY-MM-DD)") }, singleLine = true)
                ChoiceRow(listOf("none", "weekly", "monthly", "yearly"), repeat) { repeat = it }
            }
        },
        confirmButton = { TextButton(onClick = {
            val v = amount.toDoubleOrNull()
            if (desc.isNotBlank() && v != null && v > 0) {
                scope.launch { dao.addTransaction(MoneyTransaction(type = type, amount = v, description = desc.trim(), category = category.trim().ifBlank { "Other" }, date = date, repeat = repeat)) }
                show = false; desc = ""; amount = ""
            }
        }) { Text(tr(16)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(tr(48)) } }
    )
}

@Composable private fun ChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    val lang = LocalLanguage.current
    fun label(value: String): String = when (value) {
        "expense" -> when (lang) { Language.EN -> "Expense"; Language.FR -> "Dépense"; Language.AR -> "مصروف" }
        "income" -> when (lang) { Language.EN -> "Income"; Language.FR -> "Revenu"; Language.AR -> "دخل" }
        "owe" -> when (lang) { Language.EN -> "I borrowed"; Language.FR -> "J'ai emprunté"; Language.AR -> "اقترضت" }
        "owed" -> when (lang) { Language.EN -> "I lent"; Language.FR -> "J'ai prêté"; Language.AR -> "أقرضت" }
        "none" -> when (lang) { Language.EN -> "No repeat"; Language.FR -> "Aucune"; Language.AR -> "بدون تكرار" }
        "weekly" -> when (lang) { Language.EN -> "Weekly"; Language.FR -> "Hebdomadaire"; Language.AR -> "أسبوعي" }
        "monthly" -> when (lang) { Language.EN -> "Monthly"; Language.FR -> "Mensuel"; Language.AR -> "شهري" }
        "yearly" -> when (lang) { Language.EN -> "Yearly"; Language.FR -> "Annuel"; Language.AR -> "سنوي" }
        else -> value.replaceFirstChar { it.uppercase() }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            FilterChip(selected == option, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}

@Composable private fun DebtsPage(dao: FinanceDao, items: List<Debt>) {
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }
    var person by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf("owe") }; var due by remember { mutableStateOf(LocalDate.now().toString()) }
    var note by remember { mutableStateOf("") }
    // Resolve localized strings during composition; coroutine callbacks are not composable.
    val borrowedLabel = tr(64)
    val lentLabel = tr(65)
    val borrowedDebtLabel = tr(57)
    val lentDebtLabel = tr(58)
    val debtCategory = tr(63)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(tr(2), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Button(onClick = { show = true }) { Text("+ ${tr(47)}") }
    }
    Text(tr(57) + " (+) · " + tr(58) + " (−)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (items.isEmpty()) Text(tr(31))
    items.forEach { d ->
        Card(shape = MaterialTheme.shapes.large, elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(d.person, fontWeight = FontWeight.Bold)
                        Text(if (d.direction == "owe") tr(17) else tr(18), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text((if (d.direction == "owe") "+" else "−") + money(d.amount), fontWeight = FontWeight.Bold,
                            color = if (d.direction == "owe") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                        if (d.paid) Icon(Icons.Default.CheckCircle, contentDescription = tr(49), tint = Color(0xFF22B978), modifier = Modifier.size(19.dp))
                    }
                }
                Text("${d.dueDate}" + if (d.note.isNotBlank()) " · ${d.note}" else "", style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (d.paid) {
                        Text(tr(49), color = Color(0xFF15945E), fontWeight = FontWeight.SemiBold)
                    } else {
                        TextButton(onClick = {
                            scope.launch {
                                val txType = if (d.direction == "owe") "expense" else "income"
                                dao.addTransaction(MoneyTransaction(type = txType, amount = d.amount,
                                    description = if (d.direction == "owe") "$borrowedLabel · ${d.person}" else "$lentLabel · ${d.person}",
                                    category = debtCategory, date = LocalDate.now().toString()))
                                dao.updateDebt(d.copy(paid = true))
                            }
                        }) { Text(tr(56)) }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { scope.launch { dao.deleteDebt(d) } }) { Text(tr(32), color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
    if (show) AlertDialog(
        onDismissRequest = { show = false }, title = { Text(tr(2)) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceRow(listOf("owe", "owed"), direction) { direction = it }
            Text(if (direction == "owe") tr(57) + " (+)" else tr(58) + " (−)", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(person, { person = it }, label = { Text(tr(19)) }, singleLine = true)
            OutlinedTextField(amount, { amount = it }, label = { Text(tr(13)) }, singleLine = true)
            OutlinedTextField(due, { due = it }, label = { Text(tr(20) + " (YYYY-MM-DD)") }, singleLine = true)
            OutlinedTextField(note, { note = it }, label = { Text(tr(21)) }, singleLine = true)
        } },
        confirmButton = { TextButton(onClick = {
            val v = amount.toDoubleOrNull()
            if (person.isNotBlank() && v != null && v > 0) {
                scope.launch {
                    dao.addDebt(Debt(person = person, amount = v, direction = direction, dueDate = due, note = note))
                    dao.addTransaction(MoneyTransaction(type = if (direction == "owe") "income" else "expense", amount = v,
                        description = if (direction == "owe") "$borrowedDebtLabel · $person" else "$lentDebtLabel · $person",
                        category = debtCategory, date = LocalDate.now().toString()))
                }
                show = false; person = ""; amount = ""; note = ""
            }
        }) { Text(tr(22)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(tr(48)) } }
    )
}

@Composable private fun GoalsPage(dao: FinanceDao, items: List<SavingsGoal>) {
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }; var target by remember { mutableStateOf("") }; var saved by remember { mutableStateOf("0") }; var priority by remember { mutableStateOf("Medium") }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(tr(3), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Button(onClick = { show = true }) { Text("+ ${tr(47)}") } }
    if (items.isEmpty()) Text(tr(31))
    items.forEach { g ->
        Card {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(g.name, fontWeight = FontWeight.Bold); Text(g.priority) }
                Text("${tr(35)}: ${money(g.saved)} / ${money(g.target)}")
                LinearProgressIndicator(progress = { (g.saved / g.target.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                Text("${tr(36)}: ${money((g.target - g.saved).coerceAtLeast(0.0))}")
                Row {
                    TextButton(onClick = {
                        val add = 25.0
                        scope.launch { dao.updateGoal(g.copy(saved = g.saved + add)) }
                    }) { Text("+ 25 TND") }
                    TextButton(onClick = { scope.launch { dao.deleteGoal(g) } }) { Text(tr(32)) }
                }
            }
        }
    }
    if (show) AlertDialog(onDismissRequest = { show = false }, title = { Text(tr(27)) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(tr(23)) })
            OutlinedTextField(target, { target = it }, label = { Text(tr(24)) })
            OutlinedTextField(saved, { saved = it }, label = { Text(tr(25)) })
            OutlinedTextField(priority, { priority = it }, label = { Text(tr(26)) })
        } },
        confirmButton = { TextButton(onClick = {
            val t = target.toDoubleOrNull(); val s = saved.toDoubleOrNull() ?: 0.0
            if (name.isNotBlank() && t != null && t > 0 && s >= 0) { scope.launch { dao.addGoal(SavingsGoal(name = name, target = t, saved = s, priority = priority)) }; show = false; name = ""; target = ""; saved = "0" }
        }) { Text(tr(16)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(tr(48)) } })
}

@Composable private fun ShoppingPage(dao: FinanceDao, items: List<ShoppingItem>) {
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }; var name by remember { mutableStateOf("") }; var price by remember { mutableStateOf("") }
    val shoppingCategory = tr(4)
    Text(tr(4), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Button(onClick = { show = true }) { Text("+ ${tr(55)}") }
    Text("${tr(52)}: ${money(items.filter { !it.bought }.sumOf { it.price })}")
    if (items.isEmpty()) Text(tr(31))
    items.forEach { item ->
        Card {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(item.name, fontWeight = FontWeight.Bold); Text(money(item.price), style = MaterialTheme.typography.bodySmall) }
                if (!item.bought) TextButton(onClick = { scope.launch { dao.updateShopping(item.copy(bought = true)); dao.addTransaction(MoneyTransaction(type = "expense", amount = item.price, description = item.name, category = shoppingCategory, date = LocalDate.now().toString())) } }) { Text(tr(34)) }
                TextButton(onClick = { scope.launch { dao.deleteShopping(item) } }) { Text(tr(32)) }
            }
        }
    }
    if (show) AlertDialog(onDismissRequest = { show = false }, title = { Text(tr(29)) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(name, { name = it }, label = { Text(tr(23)) }); OutlinedTextField(price, { price = it }, label = { Text(tr(28)) }) } },
        confirmButton = { TextButton(onClick = { val v = price.toDoubleOrNull(); if (name.isNotBlank() && v != null && v >= 0) { scope.launch { dao.addShopping(ShoppingItem(name = name, price = v)) }; show = false; name = ""; price = "" } }) { Text(tr(16)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(tr(48)) } })
}

@Composable private fun ReportsPage(items: List<MoneyTransaction>) {
    var month by remember { mutableStateOf(LocalDate.now().toString().take(7)) }
    val monthItems = items.filter { it.date.startsWith(month) }
    val inc = monthItems.filter { it.type == "income" }.sumOf { it.amount }
    val exp = monthItems.filter { it.type == "expense" }.sumOf { it.amount }
    Text(tr(30), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    OutlinedTextField(month, { month = it }, label = { Text(tr(53)) }, singleLine = true)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(Modifier.weight(1f)) { Column(Modifier.padding(14.dp)) { Text(tr(7)); Text(money(inc), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary) } }
        Card(Modifier.weight(1f)) { Column(Modifier.padding(14.dp)) { Text(tr(8)); Text(money(exp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) } }
    }
    Text("${tr(54)}: ${money(inc - exp)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(tr(38), fontWeight = FontWeight.Bold)
    val categories = monthItems.filter { it.type == "expense" }.groupBy { it.category }.mapValues { it.value.sumOf { tx -> tx.amount } }
    if (categories.isEmpty()) Text(tr(31)) else categories.toList().sortedByDescending { it.second }.forEach { (cat, amount) ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(cat); Text(money(amount)) }
        LinearProgressIndicator(progress = { (amount / (categories.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0)).toFloat() }, modifier = Modifier.fillMaxWidth())
    }
}
